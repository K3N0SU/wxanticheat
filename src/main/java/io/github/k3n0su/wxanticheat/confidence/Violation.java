package io.github.k3n0su.wxanticheat.confidence;

import io.github.k3n0su.wxanticheat.check.CheckType;

public record Violation(
        CheckType check,
        double severity,
        double contribution,
        String detail,
        long time) {
}
