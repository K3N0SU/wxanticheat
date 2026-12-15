package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.CheckType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfidenceTest {

    private static CheckType firstOf(Category category) {
        return Arrays.stream(CheckType.values()).filter(t -> t.category() == category).findFirst().orElseThrow();
    }

    private static CheckType secondOf(Category category) {
        return Arrays.stream(CheckType.values()).filter(t -> t.category() == category).skip(1).findFirst().orElseThrow();
    }

    @Test
    void scoreDecaysOverTimeAndIsClamped() {
        ConfidenceScore score = new ConfidenceScore(2.0);
        assertEquals(30.0, score.add(30, 1_000), 1e-9);
        assertEquals(20.0, score.get(6_000), 1e-9);
        assertEquals(0.0, score.get(60_000), 1e-9);
        assertEquals(100.0, score.add(500, 60_000), 1e-9);
    }

    @Test
    void overallIsLeaderPlusCorroboration() {
        ConfidenceState state = new ConfidenceState(0, 0, 0);
        state.addToCategory(Category.COMBAT, 40, 1_000);
        state.addToCategory(Category.MOVEMENT, 20, 1_000);
        assertEquals(40 + 20 * 0.35, state.overall(1_000), 1e-9);
    }

    @Test
    void correlatorNeedsDistinctSystemsCategoriesAndTime() {
        EvidenceCorrelator correlator = new EvidenceCorrelator(3, 2, 120_000);
        ConfidenceState state = new ConfidenceState(0, 0, 0);

        state.recordViolation(new Violation(firstOf(Category.COMBAT), 1, 5, "a", 0));
        state.recordViolation(new Violation(secondOf(Category.COMBAT), 1, 5, "b", 10_000));
        assertFalse(correlator.allowsEnforcement(state, 10_000));

        state.recordViolation(new Violation(firstOf(Category.MOVEMENT), 1, 5, "c", 20_000));
        assertFalse(correlator.allowsEnforcement(state, 20_000));

        state.recordViolation(new Violation(firstOf(Category.MOVEMENT), 1, 5, "c", 130_000));
        assertTrue(correlator.allowsEnforcement(state, 130_000));
        assertEquals(3, correlator.distinctSystems(state));
    }

    @Test
    void singleCategoryNeverPassesTwoCategoryGate() {
        EvidenceCorrelator correlator = new EvidenceCorrelator(2, 2, 0);
        ConfidenceState state = new ConfidenceState(0, 0, 0);
        state.recordViolation(new Violation(firstOf(Category.MOVEMENT), 1, 5, "a", 0));
        state.recordViolation(new Violation(secondOf(Category.MOVEMENT), 1, 5, "b", 500_000));
        assertFalse(correlator.allowsEnforcement(state, 500_000));
    }

    @Test
    void historyIsBounded() {
        ConfidenceState state = new ConfidenceState(0, 0, 0);
        for (int i = 0; i < 250; i++) {
            state.recordViolation(new Violation(firstOf(Category.COMBAT), 1, 1, "x", i));
        }
        assertEquals(100, state.history().size());
        assertEquals(249, state.history().peekLast().time());
    }

    @Test
    void tiersAreOrdered() {
        assertEquals(EnforcementTier.MONITORING, EnforcementTier.fromScore(10));
        assertEquals(EnforcementTier.ALERT, EnforcementTier.fromScore(55));
        assertEquals(EnforcementTier.EXTREME, EnforcementTier.fromScore(99.5));
        assertTrue(EnforcementTier.HIGH.atLeast(EnforcementTier.STRONG));
        assertFalse(EnforcementTier.ALERT.atLeast(EnforcementTier.HIGH));
    }
}
