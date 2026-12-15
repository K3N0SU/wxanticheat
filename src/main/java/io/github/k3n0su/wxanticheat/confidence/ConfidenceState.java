package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.CheckType;

import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class ConfidenceState {

    private static final int HISTORY = 100;

    private final Map<Category, ConfidenceScore> scores = new EnumMap<>(Category.class);
    private final Deque<Violation> history = new ConcurrentLinkedDeque<>();
    private final Map<CheckType, long[]> contributingSystems = new ConcurrentHashMap<>();
    private EnforcementTier tier = EnforcementTier.MONITORING;

    public ConfidenceState(double combatDecay, double movementDecay, double behavioralDecay) {
        scores.put(Category.COMBAT, new ConfidenceScore(combatDecay));
        scores.put(Category.MOVEMENT, new ConfidenceScore(movementDecay));
        scores.put(Category.BEHAVIORAL, new ConfidenceScore(behavioralDecay));
    }

    public double addToCategory(Category category, double amount, long now) {
        return scores.get(category).add(amount, now);
    }

    public double categoryScore(Category category, long now) {
        return scores.get(category).get(now);
    }

    public double overall(long now) {
        double combat = categoryScore(Category.COMBAT, now);
        double movement = categoryScore(Category.MOVEMENT, now);
        double behavioral = categoryScore(Category.BEHAVIORAL, now);

        double max = Math.max(combat, Math.max(movement, behavioral));
        double sum = combat + movement + behavioral;
        double corroboration = (sum - max) * 0.35;         return Math.min(100.0, max + corroboration);
    }

    public synchronized void recordViolation(Violation v) {
        if (history.size() >= HISTORY) history.pollFirst();
        history.addLast(v);

        long[] stats = contributingSystems.get(v.check());
        if (stats == null) {
            contributingSystems.put(v.check(), new long[]{v.time(), v.time(), 1});
        } else {
            stats[1] = v.time();
            stats[2]++;
        }
    }

    public Deque<Violation> history() {
        return history;
    }

    public Map<CheckType, long[]> contributingSystems() {
        return contributingSystems;
    }

    public EnforcementTier tier() {
        return tier;
    }

    public void setTier(EnforcementTier tier) {
        this.tier = tier;
    }
}
