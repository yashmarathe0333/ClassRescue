package com.classrescue;

import com.classrescue.ai.RuleBasedDisruptionParser;
import com.classrescue.dto.ResolveResponse;
import com.classrescue.dto.UndoResponse;
import com.classrescue.dto.ValidationResult;
import com.classrescue.model.*;
import com.classrescue.repository.TimetableRepository;
import com.classrescue.scheduling.ConflictValidationService;
import com.classrescue.scheduling.ResourceAvailabilityService;
import com.classrescue.scheduling.SchedulingEngine;
import com.classrescue.service.DisruptionAnalysisService;
import com.classrescue.service.DisruptionHistoryService;
import com.classrescue.service.NoticeGenerationService;
import com.classrescue.service.TimetableService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SchedulingEngineTest {

    @Autowired
    private TimetableRepository repository;

    @Autowired
    private DisruptionAnalysisService analysisService;

    @Autowired
    private TimetableService timetableService;

    @Autowired
    private ConflictValidationService validationService;

    @Autowired
    private ResourceAvailabilityService availabilityService;

    @Autowired
    private NoticeGenerationService noticeGenerationService;

    @Autowired
    private RuleBasedDisruptionParser parser;

    @Autowired
    private DisruptionHistoryService historyService;

    @BeforeEach
    void setup() {
        repository.resetToOfficialDemo();
    }

    @Test
    void test01_officialScenario1_patilLeaveAfter11() {
        ResolveResponse response = analysisService.resolve("Patil sir is on leave after 11.");

        assertTrue(response.isApplied(), "Scenario 1 must apply atomically");
        assertEquals(DisruptionStatus.RESOLVED, response.getStatus());
        assertEquals(1, response.getAffectedSessions().size(), "Only SY-B DSA 11-12 should be affected");

        TimetableSession affected = response.getAffectedSessions().get(0);
        assertEquals("SY-B", affected.getClassGroup());
        assertEquals("DSA", affected.getSubject());
        assertEquals("11:00", affected.getTimeSlot().getStartTime());
        assertEquals("12:00", affected.getTimeSlot().getEndTime());

        ReplacementProposal proposal = response.getProposals().get(0);
        assertTrue(proposal.isResolvable());
        assertEquals("Deshmukh", proposal.getProposedFaculty());
        assertEquals("303", proposal.getProposedRoom());
        assertEquals("11:00", proposal.getProposedTimeSlot().getStartTime());
        assertEquals("12:00", proposal.getProposedTimeSlot().getEndTime());
        assertTrue(proposal.getExplanation().contains("Deshmukh"));
        assertTrue(proposal.getExplanation().contains("303"));
        assertTrue(response.getValidationResult().isValid());

        // Check exact updated timetable
        TimetableSession syADsa = findSession(response.getUpdatedTimetable(), "SY-A", "DSA");
        assertEquals("Patil", syADsa.getFaculty(), "SY-A DSA 10-11 must stay untouched with Patil");
        assertEquals("301", syADsa.getRoom());

        TimetableSession syBDsa = findSession(response.getUpdatedTimetable(), "SY-B", "DSA");
        assertEquals("Deshmukh", syBDsa.getFaculty());
        assertEquals("303", syBDsa.getRoom());
        assertTrue(syBDsa.isModified());

        // Verify notice generated from committed change
        assertEquals(1, response.getNotices().size());
        String notice = response.getNotices().get(0).getMessage();
        assertTrue(notice.contains("SY-B"));
        assertTrue(notice.contains("Deshmukh"));
        assertTrue(notice.contains("303"));
        assertTrue(notice.contains("Patil"));
        assertTrue(notice.contains("302"));
    }

    @Test
    void test02_naturalLanguageVariation_post11() {
        DisruptionRequest parsed = parser.parse(
                "Patil sir won't be available post 11.",
                repository.getAllResources(),
                repository.getCurrentSessions()
        );
        assertFalse(parsed.isAmbiguous());
        assertEquals(ResourceType.TEACHER, parsed.getResourceType());
        assertEquals("Patil", parsed.getResourceName());
        assertEquals("11:00", parsed.getStartTime());
        assertEquals(DisruptionScope.REMAINDER_OF_DAY, parsed.getScope());
        assertEquals(RuleBasedDisruptionParser.DEMO_MODE_LABEL, parsed.getAiModeLabel());
    }

    @Test
    void test03_officialScenario2_afterScenario1_lab2Down() {
        // Step 1: Run official scenario 1 first
        ResolveResponse first = analysisService.resolve("Patil sir is on leave after 11.");
        assertTrue(first.isApplied());
        assertEquals(DisruptionStatus.RESOLVED, first.getStatus());

        // Step 2: Run official scenario 2 against ALREADY UPDATED timetable
        ResolveResponse second = analysisService.resolve("Lab 2 PCs are down today.");
        assertTrue(second.isApplied(), "Scenario 2 must resolve and apply atomically");
        assertEquals(DisruptionStatus.RESOLVED, second.getStatus());
        assertEquals(1, second.getAffectedSessions().size());

        ReplacementProposal p2 = second.getProposals().get(0);
        assertEquals("SY-A", p2.getClassGroup());
        assertEquals("DBMS Lab", p2.getSubject());
        assertEquals("Kulkarni", p2.getProposedFaculty());
        assertEquals("Lab 1", p2.getProposedRoom());
        assertEquals("12:00", p2.getProposedTimeSlot().getStartTime());
        assertEquals("13:00", p2.getProposedTimeSlot().getEndTime());
        assertTrue(second.getValidationResult().isValid());

        // Step 3: Verify Scenario 1 change was PRESERVED intact!
        TimetableSession syBDsa = findSession(second.getUpdatedTimetable(), "SY-B", "DSA");
        assertEquals("Deshmukh", syBDsa.getFaculty(), "Earlier Deshmukh replacement MUST remain preserved");
        assertEquals("303", syBDsa.getRoom(), "Earlier Room 303 assignment MUST remain preserved");
        assertEquals("11:00", syBDsa.getTimeSlot().getStartTime());

        // Step 4: Verify Scenario 2 notice
        assertEquals(1, second.getNotices().size());
        String labNotice = second.getNotices().get(0).getMessage();
        assertTrue(labNotice.contains("SY-A"));
        assertTrue(labNotice.contains("DBMS Lab"));
        assertTrue(labNotice.contains("12 PM–1 PM"));
        assertTrue(labNotice.contains("Lab 1"));

        // Step 5: Verify full history contains both resolved disruptions
        assertEquals(2, historyService.getAll().size());
    }

    @Test
    void test04_classroomReplacement_room301UnavailableFrom10() {
        ResolveResponse response = analysisService.resolve("Room 301 is unavailable from 10.");
        assertTrue(response.isApplied());
        assertEquals(DisruptionStatus.RESOLVED, response.getStatus());

        ReplacementProposal p = response.getProposals().get(0);
        assertEquals("SY-A", p.getClassGroup());
        assertEquals("DSA", p.getSubject());
        assertEquals("Patil", p.getProposedFaculty(), "Original teacher should be preserved when only room is unavailable");
        assertEquals("303", p.getProposedRoom());
        assertEquals("10:00", p.getProposedTimeSlot().getStartTime());
    }

    @Test
    void test05_labCannotBeReplacedByOrdinaryClassroom() {
        // Attempt to assign Room 303 (CLASSROOM) to SY-A DBMS Lab (LAB)
        TimetableSession labSession = findSession(repository.getCurrentSessions(), "SY-A", "DBMS Lab");
        ValidationResult res = validationService.validateReplacementCandidate(
                labSession,
                "Kulkarni",
                "303",
                new TimeSlot("11:00", "12:00"),
                repository.getCurrentSessions(),
                repository.getAllResources(),
                List.of()
        );
        assertFalse(res.isValid());
        assertFalse(res.isLabCompatibilityPassed());
        assertTrue(res.getConflicts().stream().anyMatch(c -> "LAB_COMPATIBILITY".equals(c.getType())));
    }

    @Test
    void test06_teacherClashDetection() {
        List<TimetableSession> bad = new ArrayList<>(repository.getCurrentSessions());
        bad.add(new TimetableSession("ses-x", "TY-A", "AI", ResourceType.CLASSROOM, "Joshi", "303", new TimeSlot("12:00", "13:00")));
        ValidationResult res = validationService.validateTimetable(bad, repository.getAllResources(), List.of());
        assertFalse(res.isValid());
        assertFalse(res.isTeacherCheckPassed());
        assertTrue(res.getConflicts().stream().anyMatch(c -> "TEACHER_CLASH".equals(c.getType())));
    }

    @Test
    void test07_classClashDetection() {
        List<TimetableSession> bad = new ArrayList<>(repository.getCurrentSessions());
        bad.add(new TimetableSession("ses-y", "SY-A", "OS", ResourceType.CLASSROOM, "Deshmukh", "303", new TimeSlot("11:00", "12:00")));
        ValidationResult res = validationService.validateTimetable(bad, repository.getAllResources(), List.of());
        assertFalse(res.isValid());
        assertFalse(res.isClassCheckPassed());
        assertTrue(res.getConflicts().stream().anyMatch(c -> "CLASS_CLASH".equals(c.getType())));
    }

    @Test
    void test08_roomClashDetection() {
        List<TimetableSession> bad = new ArrayList<>(repository.getCurrentSessions());
        bad.add(new TimetableSession("ses-z", "TY-B", "CN", ResourceType.CLASSROOM, "Deshmukh", "302", new TimeSlot("12:00", "13:00")));
        ValidationResult res = validationService.validateTimetable(bad, repository.getAllResources(), List.of());
        assertFalse(res.isValid());
        assertFalse(res.isRoomCheckPassed());
        assertTrue(res.getConflicts().stream().anyMatch(c -> "ROOM_CLASH".equals(c.getType())));
    }

    @Test
    void test09_noAvailableReplacement_bothLabsDown() {
        // First mark Lab 1 unavailable (no sessions currently affected)
        ResolveResponse r1 = analysisService.resolve("Lab 1 is unavailable today.");
        assertEquals(DisruptionStatus.NO_IMPACT, r1.getStatus());

        // Manually simulate Lab 1 unavailability in active state to verify no-lab rejection
        repository.commitTimetableAtomically(
                "Lab 1 down",
                "dis-lab1",
                repository.getCurrentSessions(),
                List.of(new ResourceUnavailability("u1", "dis-lab1", ResourceType.LAB, "Lab 1",
                        new TimeSlot("10:00", "13:00"), DisruptionType.UNAVAILABLE, "Lab 1 under maintenance"))
        );

        // Now Lab 2 fails -> ZERO compatible labs available!
        ResolveResponse r2 = analysisService.resolve("Lab 2 PCs are down today.");
        assertFalse(r2.isApplied(), "Invalid/unresolved schedule must NOT be applied");
        assertEquals(DisruptionStatus.UNRESOLVED, r2.getStatus());
        assertTrue(r2.getNotices().isEmpty(), "No student notice should be generated for uncommitted changes");
        assertTrue(r2.getProposals().get(0).getUnresolvedReason().toLowerCase().contains("laboratory"));

        // Verify timetable was NOT altered
        TimetableSession dbms = findSession(repository.getCurrentSessions(), "SY-A", "DBMS Lab");
        assertEquals("Lab 2", dbms.getRoom());
    }

    @Test
    void test10_ambiguousDisruptionRequiresClarification() {
        ResolveResponse missingTime = analysisService.resolve("Patil sir is unavailable");
        assertFalse(missingTime.isApplied());
        assertEquals(DisruptionStatus.NEEDS_CLARIFICATION, missingTime.getStatus());
        assertNotNull(missingTime.getClarificationMessage());

        ResolveResponse unknownTeacher = analysisService.resolve("Sharma sir is on leave after 11");
        assertFalse(unknownTeacher.isApplied());
        assertEquals(DisruptionStatus.NEEDS_CLARIFICATION, unknownTeacher.getStatus());
        assertTrue(unknownTeacher.getClarificationMessage().contains("Sharma"));
    }

    @Test
    void test11_dbmsLabSubjectReferenceParsedToLab2() {
        DisruptionRequest parsed = parser.parse(
                "DBMS lab is unavailable today.",
                repository.getAllResources(),
                repository.getCurrentSessions()
        );
        assertFalse(parsed.isAmbiguous());
        assertEquals(ResourceType.LAB, parsed.getResourceType());
        assertEquals("Lab 2", parsed.getResourceName());
        assertEquals(DisruptionScope.FULL_DAY, parsed.getScope());
    }

    @Test
    void test12_noImpactWhenNoLectureAffected() {
        ResolveResponse r = analysisService.resolve("Kulkarni sir is absent between 12 and 1.");
        assertFalse(r.isApplied());
        assertEquals(DisruptionStatus.NO_IMPACT, r.getStatus());
        assertTrue(r.getAffectedSessions().isEmpty());
    }

    @Test
    void test13_undoRestoresPreviousValidState() {
        analysisService.resolve("Patil sir is on leave after 11.");
        assertTrue(repository.canUndo());

        UndoResponse undo = timetableService.undoLastChange();
        assertTrue(undo.isUndone());
        assertTrue(undo.getValidationResult().isValid());

        TimetableSession syBDsa = findSession(repository.getCurrentSessions(), "SY-B", "DSA");
        assertEquals("Patil", syBDsa.getFaculty());
        assertEquals("302", syBDsa.getRoom());
    }

    @Test
    void test14_unlistedAvailabilityIsNotInvented() {
        Resource room301 = repository.findResourceByName("301").orElseThrow();
        assertFalse(availabilityService.hasExplicitFreePeriod(room301, new TimeSlot("11:00", "12:00")),
                "Unlisted availability for Room 301 must NOT be assumed free");
    }

    @Test
    void test15_fuzzyTypoHandling() {
        DisruptionRequest typo1 = parser.parse(
                "Patl sir is on leav after 11",
                repository.getAllResources(),
                repository.getCurrentSessions()
        );
        assertFalse(typo1.isAmbiguous());
        assertEquals(ResourceType.TEACHER, typo1.getResourceType());
        assertEquals("Patil", typo1.getResourceName());
        assertEquals(DisruptionType.LEAVE, typo1.getDisruptionType());
        assertEquals("11:00", typo1.getStartTime());

        DisruptionRequest typo2 = parser.parse(
                "Lab 2 pcs down tday",
                repository.getAllResources(),
                repository.getCurrentSessions()
        );
        assertFalse(typo2.isAmbiguous());
        assertEquals(ResourceType.LAB, typo2.getResourceType());
        assertEquals("Lab 2", typo2.getResourceName());
        assertEquals(DisruptionScope.FULL_DAY, typo2.getScope());
    }

    private TimetableSession findSession(List<TimetableSession> sessions, String classGroup, String subject) {
        return sessions.stream()
                .filter(s -> s.getClassGroup().equalsIgnoreCase(classGroup) && s.getSubject().equalsIgnoreCase(subject))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Session not found: " + classGroup + " " + subject));
    }
}
