package com.classrescue.ai;

import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class AIParsingService {

    private static final Logger log = LoggerFactory.getLogger(AIParsingService.class);
    public static final String LIVE_GEMINI_LABEL = "Live AI Mode – Gemini API";

    private final RuleBasedDisruptionParser fallbackParser;
    private final ObjectMapper objectMapper;
    private volatile HttpClient httpClient;

    @Value("${classrescue.ai.gemini-api-key:}")
    private String geminiApiKey;

    @Value("${classrescue.ai.gemini-model:gemini-2.0-flash}")
    private String geminiModel;

    @Value("${classrescue.ai.timeout-seconds:15}")
    private int timeoutSeconds;

    public AIParsingService(RuleBasedDisruptionParser fallbackParser, ObjectMapper objectMapper) {
        this.fallbackParser = fallbackParser;
        this.objectMapper = objectMapper;
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                client = this.httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(8))
                            .build();
                    this.httpClient = client;
                }
            }
        }
        return client;
    }

    public boolean isLiveAiConfigured() {
        return geminiApiKey != null && !geminiApiKey.isBlank();
    }

    public String getActiveModeLabel() {
        return isLiveAiConfigured() ? LIVE_GEMINI_LABEL : RuleBasedDisruptionParser.DEMO_MODE_LABEL;
    }

    public DisruptionRequest parseDisruption(String message,
                                             List<Resource> knownResources,
                                             List<TimetableSession> currentSessions) {
        if (isLiveAiConfigured()) {
            try {
                DisruptionRequest geminiResult = callGeminiApi(message, knownResources, currentSessions);
                if (geminiResult != null) {
                    return validateAgainstDataset(geminiResult, knownResources);
                }
            } catch (Exception ex) {
                log.warn("Gemini API parsing unavailable ({}). Falling back to clearly labelled demo NLP parser.", ex.getMessage());
            }
        }
        return fallbackParser.parse(message, knownResources, currentSessions);
    }

    private DisruptionRequest callGeminiApi(String message,
                                            List<Resource> knownResources,
                                            List<TimetableSession> currentSessions) throws Exception {
        String resourceList = String.join(", ", knownResources.stream()
                .map(r -> r.getName() + " (" + r.getType() + ")")
                .toList());

        String sessionList = String.join("; ", currentSessions.stream()
                .map(s -> s.getTimeSlot().getShortLabel() + " " + s.getClassGroup() + " "
                        + s.getSubject() + " by " + s.getFaculty() + " in " + s.getRoom())
                .toList());

        String prompt = """
                You are an AI disruption extraction module for ClassRescue (a college timetable recovery system).
                College timetable operates from 10:00 to 13:00 (24-hour format). Interpret "1" as "13:00", "after 11" as startTime="11:00", endTime=null, scope="REMAINDER_OF_DAY".
                Known resources (DO NOT invent any other resources): %s
                Current timetable sessions: %s
                If a user mentions a lab subject (like "DBMS lab"), resolve it to the exact room currently hosting that session.
                If the resource is unknown, missing, or the time/period is missing/ambiguous, set ambiguous=true and provide a concise clarificationQuestion.

                Return STRICT JSON ONLY (no markdown fences) with these keys:
                {
                  "resourceType": "TEACHER" | "CLASSROOM" | "LAB" | null,
                  "resourceName": string or null,
                  "disruptionType": "LEAVE" | "UNAVAILABLE" | "MAINTENANCE" | "TECHNICAL_ISSUE" | "UNKNOWN",
                  "startTime": "HH:mm" or null,
                  "endTime": "HH:mm" or null,
                  "scope": "FULL_DAY" | "REMAINDER_OF_DAY" | "TIME_RANGE",
                  "confidence": "HIGH" | "MEDIUM" | "LOW",
                  "ambiguous": boolean,
                  "clarificationQuestion": string or null
                }

                Coordinator message: "%s"
                """.formatted(resourceList, sessionList, message.replace("\"", "\\\""));

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + geminiModel + ":generateContent?key=" + geminiApiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> response = getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Gemini API returned HTTP " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        String jsonText = root.path("candidates").get(0)
                .path("content").path("parts").get(0).path("text").asText();

        jsonText = jsonText.replaceAll("```json", "").replaceAll("```", "").trim();
        JsonNode parsed = objectMapper.readTree(jsonText);

        DisruptionRequest req = new DisruptionRequest();
        req.setRawMessage(message);
        req.setAiSource("GEMINI_API");
        req.setAiModeLabel(LIVE_GEMINI_LABEL);

        if (!parsed.path("resourceType").isNull() && !parsed.path("resourceType").isMissingNode()) {
            String rt = parsed.path("resourceType").asText().toUpperCase(Locale.ROOT);
            if ("ROOM".equals(rt)) rt = "CLASSROOM";
            if ("LABORATORY".equals(rt)) rt = "LAB";
            req.setResourceType(ResourceType.valueOf(rt));
        }
        if (!parsed.path("resourceName").isNull() && !parsed.path("resourceName").isMissingNode()) {
            req.setResourceName(parsed.path("resourceName").asText());
        }
        String dt = parsed.path("disruptionType").asText("UNKNOWN").toUpperCase(Locale.ROOT);
        try {
            req.setDisruptionType(DisruptionType.valueOf(dt));
        } catch (IllegalArgumentException e) {
            req.setDisruptionType(DisruptionType.UNKNOWN);
        }
        if (!parsed.path("startTime").isNull() && !parsed.path("startTime").asText().isBlank()) {
            req.setStartTime(TimeSlot.normalize(parsed.path("startTime").asText()));
        }
        if (!parsed.path("endTime").isNull() && !parsed.path("endTime").asText().isBlank()) {
            req.setEndTime(TimeSlot.normalize(parsed.path("endTime").asText()));
        }
        try {
            req.setScope(DisruptionScope.valueOf(parsed.path("scope").asText("FULL_DAY").toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            req.setScope(DisruptionScope.FULL_DAY);
        }
        try {
            req.setConfidence(ConfidenceLevel.valueOf(parsed.path("confidence").asText("MEDIUM").toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            req.setConfidence(ConfidenceLevel.MEDIUM);
        }
        req.setAmbiguous(parsed.path("ambiguous").asBoolean(false));
        if (!parsed.path("clarificationQuestion").isNull() && !parsed.path("clarificationQuestion").asText().isBlank()) {
            req.setClarificationQuestion(parsed.path("clarificationQuestion").asText());
        }
        return req;
    }

    /**
     * Strictly validate AI-extracted resource names against the actual dataset.
     * Never allow the AI to hallucinate or invent teachers, rooms, or labs.
     */
    private DisruptionRequest validateAgainstDataset(DisruptionRequest req, List<Resource> knownResources) {
        if (req.isAmbiguous()) {
            return req;
        }
        if (req.getResourceName() == null || req.getResourceName().isBlank()) {
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.LOW);
            req.setClarificationQuestion("Please clarify which teacher, classroom, or laboratory is unavailable.");
            return req;
        }

        String norm = TimetableRepository.normalizeResourceLookup(req.getResourceName());
        Optional<Resource> matched = knownResources.stream()
                .filter(r -> TimetableRepository.normalizeResourceLookup(r.getName()).equals(norm)
                        || TimetableRepository.normalizeResourceLookup(r.getDisplayName()).equals(norm))
                .findFirst();

        if (matched.isEmpty()) {
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.LOW);
            req.setClarificationQuestion("The resource \"" + req.getResourceName()
                    + "\" does not exist in the current timetable dataset. Please select a valid teacher, classroom, or lab.");
            return req;
        }

        req.setResourceName(matched.get().getName());
        req.setResourceType(matched.get().getType());

        if (req.getScope() != DisruptionScope.FULL_DAY && (req.getStartTime() == null || req.getStartTime().isBlank())) {
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.MEDIUM);
            req.setClarificationQuestion("Please specify the affected time period for " + matched.get().getDisplayName() + ".");
        }
        return req;
    }
}
