#!/usr/bin/env python3
import json
import sys

import pandas as pd
from sklearn.linear_model import LogisticRegression

FEATURES = [
    "aimEntropyLow", "aimConstantIncrement", "aimTooSmooth", "aimGcdAnomaly", "aimLinear",
    "timingTooRegular", "timingEntropyLow", "timingPeriodic", "sequenceRepeats", "timingTickAligned",
    "reactionTooFast", "reactionTooConsistent", "reactionSubHumanShare",
]


def main(csv_path: str) -> None:
    df = pd.read_csv(csv_path)
    df = df[df["label"].isin(["legit", "cheat"])].copy()
    if len(df) < 50:
        print(f"WARNING: only {len(df)} labelled rows. Collect more for a reliable model.")
    if df.empty:
        sys.exit("No labelled rows (fill the 'label' column with legit/cheat).")

    x = df[FEATURES].fillna(0.0).values
    y = (df["label"] == "cheat").astype(int).values

    clf = LogisticRegression(max_iter=1000, class_weight="balanced", C=1.0)
    clf.fit(x, y)

    weights = {f: round(float(w), 4) for f, w in zip(FEATURES, clf.coef_[0])}
    bias = round(float(clf.intercept_[0]), 4)
    model = {"bias": bias, "weights": weights}

    with open("model.json", "w") as fh:
        json.dump(model, fh, indent=2)

    acc = clf.score(x, y)
    print(json.dumps(model, indent=2))
    print(f"\nTraining accuracy: {acc:.3f} on {len(df)} rows "
          f"({int(y.sum())} cheat / {int((1 - y).sum())} legit)")
    print("Wrote model.json — copy it to plugins/WXAnticheat/ and restart the server.")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("usage: python train_model.py <features.csv>")
    main(sys.argv[1])
