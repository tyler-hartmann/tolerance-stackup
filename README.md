# Tolerance Stack-Up Calculator

A Java command-line tool that predicts whether an assembly gap will stay within its limits, and which part tolerance to tighten if it won't.

## Example

Two bearings, a spacer and a retaining ring sit in a housing. The gap left over must be 0.05 to 0.35 mm. The dimensions are made up for this example.

| | Original | Revised |
|---|---|---|
| Housing depth tolerance | ±0.10 mm | ±0.07 mm |
| Worst-case gap | -0.080 to 0.520 mm | -0.050 to 0.490 mm |
| RSS gap | 0.076 to 0.364 mm (fail) | 0.096 to 0.344 mm (pass) |
| Simulated rejects | 0.35% | 0.09% |

The tool showed the housing depth causing 48.5% of the variation, so that was the tolerance to tighten. The revised design still fails worst case, so a small number of rejects is expected.

## Methods

- **Worst case:** adds every tolerance. Safe, but often expensive to meet.
- **Root sum square (RSS):** `sqrt(t1² + t2² + ...)`. Assumes the parts vary independently.
- **Monte Carlo:** simulates one million random assemblies and counts those outside the limits.

Uneven tolerances such as `12 +0/-0.12` are converted to an even one, `11.94 ±0.06`.

## Run it

Requires Java 8 or newer.

```
javac *.java
java StackupApp examples/bearing_housing.csv
java StackupTest
```

To analyze your own assembly, copy an example CSV. The first line sets the gap limits. Each line after that is `name, direction, nominal, plus, minus`, where direction is `1` if the dimension makes the gap bigger and `-1` if it makes it smaller.

## Limitations

- One-dimensional stacks only, with no angles or geometric tolerances such as position or flatness.
- Assumes each part is normally distributed, centered in its tolerance zone, with the tolerance equal to 3 sigma. Real processes drift, so actual reject rates can be higher.
