package io.github.k3n0su.wxanticheat.behavioral.model;

import io.github.k3n0su.wxanticheat.behavioral.feature.FeatureVector;

public interface BehaviorModel {

    double score(FeatureVector features);

    String name();
}
