package io.github.k3n0su.wxanticheat.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilTest {

    @Test
    void wrapAndAngleDelta() {
        assertEquals(-170f, MathUtil.wrapDegrees(190f), 1e-4);
        assertEquals(10f, MathUtil.wrapDegrees(370f), 1e-4);
        assertEquals(20f, Math.abs(MathUtil.angleDelta(350f, 10f)), 1e-4);
    }

    @Test
    void clampGcdAndRound() {
        assertEquals(1.0, MathUtil.clamp(5, 0, 1));
        assertEquals(0.0, MathUtil.clamp(-5, 0, 1));
        assertEquals(6, MathUtil.gcd(54, 24));
        assertEquals(3.14, MathUtil.round(3.14159, 2), 1e-12);
        assertEquals(5.0, MathUtil.hypot2d(3, 4), 1e-12);
    }

    @Test
    void rotationGcdFindsCommonStep() {
        float[] deltas = {0.15f, 0.30f, 0.45f, 0.0f, 0.60f};
        assertEquals(150_000L, MathUtil.rotationGcd(deltas, deltas.length));
    }

    @Test
    void ringBufferKeepsNewestValues() {
        RingBuffer<Integer> ring = new RingBuffer<>(3);
        for (int i = 1; i <= 5; i++) {
            ring.add(i);
        }
        assertTrue(ring.isFull());
        assertEquals(3, ring.size());
        assertEquals(5, ring.newest());
        assertEquals(List.of(3, 4, 5), ring.toListOldestFirst());
        ring.clear();
        assertEquals(0, ring.size());
    }

    @Test
    void doubleRingOrdersOldestFirst() {
        DoubleRing ring = new DoubleRing(4);
        for (int i = 1; i <= 6; i++) {
            ring.add(i);
        }
        assertArrayEquals(new double[]{3, 4, 5, 6}, ring.toArrayOldestFirst());
        assertEquals(6.0, ring.recent(0));
    }

    @Test
    void timedRingFiltersByWindow() {
        TimedRing ring = new TimedRing(10);
        ring.add(1, 1_000);
        ring.add(2, 1_500);
        ring.add(3, 1_900);
        assertEquals(2, ring.countWithin(2_000, 600));
        assertArrayEquals(new double[]{2, 3}, ring.within(2_000, 600));
        assertFalse(ring.size() > 3);
    }
}
