package io.github.k3n0su.wxanticheat.physics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationTest {

    private static PlayerState state(boolean onGround, boolean sprinting) {
        return new PlayerState(0, 0, 0, 0, 0, 0, onGround, sprinting, false, false, 0f);
    }

    @Test
    void sprintingAllowsMoreSpeedThanWalking() {
        assertTrue(Simulation.maxHorizontalSpeed(state(true, true))
                > Simulation.maxHorizontalSpeed(state(true, false)));
        assertTrue(Simulation.maxHorizontalSpeed(state(false, true))
                > Simulation.maxHorizontalSpeed(state(true, true)));
    }

    @Test
    void fallFollowsVanillaGravity() {
        double afterJump = Simulation.expectedFallMotion(Simulation.JUMP_MOTION);
        assertEquals((0.42 - 0.08) * 0.91, afterJump, 1e-12);
        assertTrue(Simulation.consistentWithGravity(0.42, afterJump + 0.001, 0.01));
        assertFalse(Simulation.consistentWithGravity(0.42, 0.42, 0.01));
    }
}
