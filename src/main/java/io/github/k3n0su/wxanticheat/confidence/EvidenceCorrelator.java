package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.check.Category;
import io.github.k3n0su.wxanticheat.check.CheckType;

import java.util.Map;

public final class EvidenceCorrelator {

    private final int minDistinctSystems;
    private final int minDistinctCategories;
    private final long minSustainMillis;

    public EvidenceCorrelator(int minDistinctSystems, int minDistinctCategories, long minSustainMillis) {
        this.minDistinctSystems = minDistinctSystems;
        this.minDistinctCategories = minDistinctCategories;
        this.minSustainMillis = minSustainMillis;
    }

    public boolean allowsEnforcement(ConfidenceState state, long now) {
        Map<CheckType, long[]> systems = state.contributingSystems();
        if (systems.size() < minDistinctSystems) return false;

        boolean combat = false, movement = false, behavioral = false;
        long earliest = Long.MAX_VALUE, latest = Long.MIN_VALUE;
        for (Map.Entry<CheckType, long[]> e : systems.entrySet()) {
            Category c = e.getKey().category();
            if (c == Category.COMBAT) combat = true;
            else if (c == Category.MOVEMENT) movement = true;
            else behavioral = true;
            earliest = Math.min(earliest, e.getValue()[0]);
            latest = Math.max(latest, e.getValue()[1]);
        }
        int categories = (combat ? 1 : 0) + (movement ? 1 : 0) + (behavioral ? 1 : 0);
        if (categories < minDistinctCategories) return false;

        return (latest - earliest) >= minSustainMillis;
    }

    public int distinctSystems(ConfidenceState state) {
        return state.contributingSystems().size();
    }
}
