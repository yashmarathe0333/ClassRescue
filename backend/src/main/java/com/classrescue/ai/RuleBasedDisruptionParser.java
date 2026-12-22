package com.classrescue.ai;

import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RuleBasedDisruptionParser {

    public static final String DEMO_MODE_LABEL = "Demo AI Mode – Rule-based language understanding";

    private static final Pattern BETWEEN_PATTERN = Pattern.compile(
            "(?:between|from)\\s+(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm)?)\\s*(?:and|to|-)\\s*(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern AFTER_PATTERN = Pattern.compile(
            "(?:after|post|from|starting\\s+(?:at|from)|onwards\\s+from|since)\\s+(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern BEFORE_PATTERN = Pattern.compile(
            "(?:before|until|till|upto|up\\s+to)\\s+(\\d{1,2}(?::\\d{2})?\\s*(?:am|pm)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern AT_SLOT_PATTERN = Pattern.compile(
            "\\b(\\d{1,2})\\s*(?:-|–|to)\\s*(\\d{1,2})\\b",
            Pattern.CASE_INSENSITIVE
    );

    public DisruptionRequest parse(String rawMessage,
                                   List<Resource> knownResources,
                                   List<TimetableSession> currentSessions) {
        DisruptionRequest req = new DisruptionRequest();
        req.setRawMessage(rawMessage);
        req.setAiSource("DEMO_RULE_BASED");
        req.setAiModeLabel(DEMO_MODE_LABEL);

        String text = rawMessage == null ? "" : rawMessage.trim();
        String lower = text.toLowerCase(Locale.ROOT);

        // 1. Detect disruption type
        req.setDisruptionType(detectDisruptionType(lower));

        // 2. Match known resources against dataset (exact/canonical matching first, then strict fuzzy typo match)
        List<Resource> matchedResources = findMatchingResources(lower, knownResources);

        // 3. Support subject-referenced lab/room disruptions (e.g., "DBMS lab is unavailable today")
        if (matchedResources.isEmpty()) {
            matchedResources = findResourcesBySubjectReference(lower, knownResources, currentSessions);
        }

        // 3b. Conservative typo fallback for known teacher names (e.g., "Patl", "Deshmuk", "Kulkarn")
        if (matchedResources.isEmpty()) {
            matchedResources = findFuzzyTeacherMatches(lower, knownResources);
        }

        // Check if message mentions an unknown teacher/room explicitly
        String unknownMention = detectUnknownResourceMention(text);

        if (matchedResources.isEmpty()) {
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.LOW);
            if (unknownMention != null) {
                req.setClarificationQuestion(
                        "I could not find \"" + unknownMention + "\" in the current ClassRescue dataset. "
                                + "Available faculty: " + listNames(knownResources, ResourceType.TEACHER)
                                + ". Rooms/Labs: " + listRoomsAndLabs(knownResources) + "."
                );
            } else {
                req.setClarificationQuestion(
                        "Which teacher, classroom, or laboratory is affected? For example: "
                                + "\"Patil sir is on leave after 11\" or \"Lab 2 PCs are down today\"."
                );
            }
            return req;
        }

        if (matchedResources.size() > 1) {
            // Check if a lab & classroom both matched accidentally; otherwise ask clarification
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.LOW);
            String names = String.join(", ", matchedResources.stream().map(Resource::getDisplayName).toList());
            req.setClarificationQuestion(
                    "Multiple resources were mentioned (" + names + "). Please specify one disruption at a time so ClassRescue can recover it accurately."
            );
            return req;
        }

        Resource resource = matchedResources.get(0);
        req.setResourceType(resource.getType());
        req.setResourceName(resource.getName());

        // 4. Parse time / scope (handles common typos like "tday", "tody")
        boolean fullDay = lower.matches(".*\\b(today|tday|tody|all day|full day|entire day|whole day|for the day)\\b.*");

        Matcher betweenMatcher = BETWEEN_PATTERN.matcher(lower);
        Matcher afterMatcher = AFTER_PATTERN.matcher(lower);
        Matcher beforeMatcher = BEFORE_PATTERN.matcher(lower);
        Matcher slotMatcher = AT_SLOT_PATTERN.matcher(lower);

        if (betweenMatcher.find()) {
            req.setStartTime(to24Hour(betweenMatcher.group(1)));
            req.setEndTime(to24Hour(betweenMatcher.group(2)));
            req.setScope(DisruptionScope.TIME_RANGE);
            req.setConfidence(ConfidenceLevel.HIGH);
        } else if (slotMatcher.find() && !isRoomNumberRange(slotMatcher.group(0))) {
            req.setStartTime(to24Hour(slotMatcher.group(1)));
            req.setEndTime(to24Hour(slotMatcher.group(2)));
            req.setScope(DisruptionScope.TIME_RANGE);
            req.setConfidence(ConfidenceLevel.HIGH);
        } else if (afterMatcher.find()) {
            req.setStartTime(to24Hour(afterMatcher.group(1)));
            req.setEndTime(null);
            req.setScope(DisruptionScope.REMAINDER_OF_DAY);
            req.setConfidence(ConfidenceLevel.HIGH);
        } else if (beforeMatcher.find()) {
            req.setStartTime(TimetableRepository.DAY_START);
            req.setEndTime(to24Hour(beforeMatcher.group(1)));
            req.setScope(DisruptionScope.TIME_RANGE);
            req.setConfidence(ConfidenceLevel.HIGH);
        } else if (fullDay) {
            req.setStartTime(TimetableRepository.DAY_START);
            req.setEndTime(TimetableRepository.DAY_END);
            req.setScope(DisruptionScope.FULL_DAY);
            req.setConfidence(ConfidenceLevel.HIGH);
        } else {
            // Time was NOT specified — do NOT guess! Ask for clarification.
            req.setAmbiguous(true);
            req.setConfidence(ConfidenceLevel.MEDIUM);
            req.setClarificationQuestion(
                    "Got it — " + resource.getDisplayName() + " is affected. During which time period is "
                            + resource.getDisplayName() + " unavailable? (e.g., \"after 11\", \"between 12 and 1\", or \"today\" for the full day)"
            );
            return req;
        }

        // Validate logical time range if both start and end are specified
        if (req.getStartTime() != null && req.getEndTime() != null) {
            if (TimeSlot.toMinutes(req.getEndTime()) <= TimeSlot.toMinutes(req.getStartTime())) {
                req.setAmbiguous(true);
                req.setConfidence(ConfidenceLevel.LOW);
                req.setClarificationQuestion(
                        "The time range (" + TimeSlot.format12Hour(req.getStartTime()) + " to "
                                + TimeSlot.format12Hour(req.getEndTime()) + ") appears invalid. Please specify a valid start and end time."
                );
            }
        }

        return req;
    }

    private DisruptionType detectDisruptionType(String lower) {
        if (lower.matches(".*\\b(pc|pcs|computer|computers|projector|network|wifi|internet|system|power|ac|broken|brokn|down|crash|not working|not wrking|technical|issue|fault)\\b.*")) {
            return DisruptionType.TECHNICAL_ISSUE;
        }
        if (lower.matches(".*\\b(maintenance|maintanance|maintenace|repair|cleaning|renovation|inspection)\\b.*")) {
            return DisruptionType.MAINTENANCE;
        }
        if (lower.matches(".*\\b(leave|leav|absent|absnt|sick|medical|emergency|off|won't be available|wont be available|will not be available|not coming|not available|out of station)\\b.*")) {
            return DisruptionType.LEAVE;
        }
        if (lower.matches(".*\\b(unavailable|unavailble|unavaible|closed|occupied|blocked|booked|cancelled|canceled)\\b.*")) {
            return DisruptionType.UNAVAILABLE;
        }
        return DisruptionType.UNKNOWN;
    }

    private List<Resource> findMatchingResources(String lower, List<Resource> knownResources) {
        List<Resource> matches = new ArrayList<>();
        // Sort longest name first so "Lab 2" beats "2", etc.
        List<Resource> sorted = new ArrayList<>(knownResources);
        sorted.sort((a, b) -> Integer.compare(b.getName().length(), a.getName().length()));

        for (Resource r : sorted) {
            String nameLower = r.getName().toLowerCase(Locale.ROOT);
            String displayLower = r.getDisplayName().toLowerCase(Locale.ROOT);

            boolean matched = false;
            if (r.getType() == ResourceType.LAB) {
                // Match "lab 2", "lab2", "lab-2" (build pattern outside Pattern.quote so regex tokens work!)
                String[] tokens = nameLower.trim().split("\\s+");
                StringBuilder labPat = new StringBuilder("\\b");
                for (int i = 0; i < tokens.length; i++) {
                    if (i > 0) labPat.append("\\s*-?\\s*");
                    labPat.append(Pattern.quote(tokens[i]));
                }
                labPat.append("\\b");
                if (Pattern.compile(labPat.toString(), Pattern.CASE_INSENSITIVE).matcher(lower).find()) {
                    matched = true;
                } else {
                    String compact = nameLower.replaceAll("\\s+", "");
                    if (Pattern.compile("\\b" + Pattern.quote(compact) + "\\b", Pattern.CASE_INSENSITIVE).matcher(lower).find()) {
                        matched = true;
                    }
                }
            } else if (r.getType() == ResourceType.CLASSROOM) {
                // Match "room 301", "class 301", "301"
                String roomRegex = "\\b(?:room\\s*|cr\\s*|classroom\\s*)?" + Pattern.quote(nameLower) + "\\b";
                if (Pattern.compile(roomRegex, Pattern.CASE_INSENSITIVE).matcher(lower).find()) {
                    matched = true;
                }
            } else {
                // Teacher name word-boundary match
                if (Pattern.compile("\\b" + Pattern.quote(nameLower) + "\\b", Pattern.CASE_INSENSITIVE).matcher(lower).find()
                        || Pattern.compile("\\b" + Pattern.quote(displayLower) + "\\b", Pattern.CASE_INSENSITIVE).matcher(lower).find()) {
                    matched = true;
                }
            }

            if (matched) {
                matches.add(r);
            }
        }
        return matches;
    }

    private List<Resource> findResourcesBySubjectReference(String lower,
                                                           List<Resource> knownResources,
                                                           List<TimetableSession> currentSessions) {
        List<Resource> matches = new ArrayList<>();
        // E.g. "DBMS lab is unavailable today" -> find session whose subject matches "dbms lab"
        for (TimetableSession s : currentSessions) {
            if (s.getSubject() == null) continue;
            String subjLower = s.getSubject().toLowerCase(Locale.ROOT);
            if (lower.contains(subjLower) && (lower.contains("lab") || s.getRequiredRoomType() == ResourceType.LAB)) {
                knownResources.stream()
                        .filter(r -> TimetableRepository.normalizeResourceLookup(r.getName())
                                .equals(TimetableRepository.normalizeResourceLookup(s.getRoom())))
                        .findFirst()
                        .ifPresent(r -> {
                            if (matches.stream().noneMatch(m -> m.getId().equals(r.getId()))) {
                                matches.add(r);
                            }
                        });
            }
        }
        return matches;
    }

    private List<Resource> findFuzzyTeacherMatches(String lower, List<Resource> knownResources) {
        List<Resource> matches = new ArrayList<>();
        String[] words = lower.replaceAll("[^a-z0-9\\s]", " ").trim().split("\\s+");
        Set<String> stopWords = Set.of("sir", "prof", "dr", "mr", "ms", "mrs", "is", "are", "on", "in",
                "at", "to", "for", "the", "after", "post", "from", "between", "and", "today", "tday",
                "tody", "leave", "leav", "absent", "absnt", "down", "room", "lab", "not", "available",
                "unavailable", "class", "lecture", "maths", "math", "dsa", "dbms", "pcs", "pc", "will");

        for (Resource r : knownResources) {
            if (r.getType() != ResourceType.TEACHER) continue;
            String target = r.getName().toLowerCase(Locale.ROOT);
            int maxDist = target.length() >= 7 ? 2 : 1;
            for (String w : words) {
                if (w.length() < 4 || stopWords.contains(w)) continue;
                int dist = levenshtein(w, target);
                if (dist <= maxDist) {
                    if (matches.stream().noneMatch(m -> m.getId().equals(r.getId()))) {
                        matches.add(r);
                    }
                    break;
                }
            }
        }
        return matches;
    }

    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return dp[a.length()][b.length()];
    }

    private String detectUnknownResourceMention(String text) {
        // Check for "Room 999", "Lab 5", "Sharma sir", "Prof. Mehta"
        Pattern roomPat = Pattern.compile("\\b((?:room|lab|laboratory)\\s*[0-9a-zA-Z-]+)\\b", Pattern.CASE_INSENSITIVE);
        Matcher rm = roomPat.matcher(text);
        if (rm.find()) {
            return rm.group(1);
        }
        Pattern teacherPat = Pattern.compile("\\b(?:prof\\.?|dr\\.?|mr\\.?|ms\\.?|mrs\\.?)\\s+([A-Z][a-z]+)", Pattern.CASE_INSENSITIVE);
        Matcher tm = teacherPat.matcher(text);
        if (tm.find()) {
            return tm.group(1);
        }
        Pattern sirPat = Pattern.compile("\\b([A-Z][a-z]+)\\s+(?:sir|ma'am|madam)\\b");
        Matcher sm = sirPat.matcher(text);
        if (sm.find()) {
            return sm.group(1);
        }
        return null;
    }

    private boolean isRoomNumberRange(String match) {
        // Avoid misreading numbers >= 100 as time slots
        String[] parts = match.split("[-–toTO\\s]+");
        if (parts.length < 2) return true;
        try {
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());
            return a > 23 || b > 23;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    /**
     * Converts spoken college time ("11", "1", "12:30", "1 pm") into 24-hour HH:mm.
     * Hours 1..7 without AM/PM are interpreted as afternoon PM (13:00..19:00) for college schedules.
     */
    public String to24Hour(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT);
        boolean isPm = s.contains("pm");
        boolean isAm = s.contains("am");
        s = s.replaceAll("(am|pm)", "").trim();
        String[] parts = s.split(":");
        int h = Integer.parseInt(parts[0].trim());
        int m = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;

        if (isPm && h < 12) {
            h += 12;
        } else if (isAm && h == 12) {
            h = 0;
        } else if (!isAm && !isPm && h >= 1 && h <= 7) {
            h += 12;
        }
        return String.format("%02d:%02d", h, m);
    }

    private String listNames(List<Resource> resources, ResourceType type) {
        return String.join(", ", resources.stream()
                .filter(r -> r.getType() == type)
                .map(Resource::getName)
                .toList());
    }

    private String listRoomsAndLabs(List<Resource> resources) {
        return String.join(", ", resources.stream()
                .filter(r -> r.getType() != ResourceType.TEACHER)
                .map(Resource::getDisplayName)
                .toList());
    }
}
