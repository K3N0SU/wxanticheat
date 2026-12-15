package io.github.k3n0su.wxanticheat.behavioral.stats;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsTest {

    @Test
    void meanVarianceAndStdDev() {
        double[] x = {2, 4, 4, 4, 5, 5, 7, 9};
        assertEquals(5.0, Statistics.mean(x), 1e-9);
        assertEquals(2.0, Statistics.stdDev(x), 0.15);
        assertEquals(Statistics.stdDev(x) * Statistics.stdDev(x), Statistics.variance(x), 1e-9);
        assertEquals(2.0, Statistics.min(x));
        assertEquals(9.0, Statistics.max(x));
    }

    @Test
    void constantSeriesHasNoVariation() {
        double[] x = {3, 3, 3, 3, 3};
        assertEquals(0.0, Statistics.variance(x), 1e-12);
        assertEquals(0.0, Statistics.coefficientOfVariation(x), 1e-12);
    }

    @Test
    void entropyIsZeroForConstantAndHighForUniform() {
        assertEquals(0.0, Entropy.normalizedShannon(new double[]{1, 1, 1, 1}, 8));
        double[] uniform = new double[800];
        for (int i = 0; i < uniform.length; i++) {
            uniform[i] = i % 8;
        }
        assertTrue(Entropy.normalizedShannon(uniform, 8) > 0.99);
    }

    @Test
    void autocorrelationDetectsPeriodicSignal() {
        double[] x = new double[200];
        for (int i = 0; i < x.length; i++) {
            x[i] = Math.sin(2 * Math.PI * i / 10.0);
        }
        assertTrue(Autocorrelation.at(x, 10) > 0.9);
        assertTrue(Autocorrelation.at(x, 5) < -0.9);
    }

    @Test
    void autocorrelationOfNoiseIsSmall() {
        Random random = new Random(42);
        double[] x = new double[2000];
        for (int i = 0; i < x.length; i++) {
            x[i] = random.nextGaussian();
        }
        assertTrue(Math.abs(Autocorrelation.at(x, 7)) < 0.1);
    }

    @Test
    void medianMadAndModifiedZScore() {
        double[] x = {1, 2, 3, 4, 100};
        assertEquals(3.0, OutlierDetector.median(x));
        assertEquals(1.0, OutlierDetector.mad(x));
        assertTrue(OutlierDetector.modifiedZScore(100, x) > 3.5);
        assertEquals(2.5, OutlierDetector.median(new double[]{1, 2, 3, 4}));
        assertEquals(0.0, OutlierDetector.modifiedZScore(5, new double[]{2, 2, 2}));
    }

    @Test
    void repeatedSequenceIsSelfSimilar() {
        double[] repeated = new double[64];
        for (int i = 0; i < repeated.length; i++) {
            repeated[i] = (i % 32) * 1.5 + (i % 3);
        }
        assertTrue(SequenceSimilarity.selfSimilarity(repeated) > 0.95);
        assertEquals(0.0, SequenceSimilarity.selfSimilarity(new double[]{1, 2, 3}));
    }
}
