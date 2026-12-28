import java.util.ArrayList;
import java.util.Random;

/**
 * A chain of dimensions that adds up to one gap, with three ways to
 * predict how much that gap will vary.
 */
public class Stackup {

    private ArrayList<Dimension> dimensions = new ArrayList<>();
    private double minGap;
    private double maxGap;

    public Stackup(double minGap, double maxGap) {
        if (minGap >= maxGap) {
            throw new IllegalArgumentException("Minimum gap must be less than maximum gap");
        }
        this.minGap = minGap;
        this.maxGap = maxGap;
    }

    public void add(Dimension d) {
        dimensions.add(d);
    }

    public ArrayList<Dimension> getDimensions() {
        return dimensions;
    }

    public double getMinGap() {
        return minGap;
    }

    public double getMaxGap() {
        return maxGap;
    }

    /** Gap when every part is at the middle of its tolerance zone. */
    public double meanGap() {
        double total = 0;
        for (Dimension d : dimensions) {
            total += d.getDirection() * d.getMean();
        }
        return total;
    }

    /** Worst case: every part is at its limit in the bad direction at once. */
    public double worstCaseTolerance() {
        double total = 0;
        for (Dimension d : dimensions) {
            total += d.getHalfTolerance();
        }
        return total;
    }

    /** Root sum square: assumes independent parts, so extremes rarely line up. */
    public double rssTolerance() {
        double sumOfSquares = 0;
        for (Dimension d : dimensions) {
            sumOfSquares += d.getHalfTolerance() * d.getHalfTolerance();
        }
        return Math.sqrt(sumOfSquares);
    }

    /** Percent of the total variation (RSS) that comes from one dimension. */
    public double contribution(Dimension d) {
        double rss = rssTolerance();
        if (rss == 0) {
            return 0;
        }
        return 100 * d.getHalfTolerance() * d.getHalfTolerance() / (rss * rss);
    }

    /**
     * Monte Carlo: "builds" many random assemblies and returns each gap.
     * Each part is normally distributed with 3 sigma equal to its tolerance.
     */
    public double[] simulate(int builds, long seed) {
        Random random = new Random(seed);
        double[] gaps = new double[builds];
        for (int i = 0; i < builds; i++) {
            double gap = 0;
            for (Dimension d : dimensions) {
                double sigma = d.getHalfTolerance() / 3;
                double size = d.getMean() + sigma * random.nextGaussian();
                gap += d.getDirection() * size;
            }
            gaps[i] = gap;
        }
        return gaps;
    }

    /** Percent of simulated assemblies whose gap is outside the limits. */
    public double rejectPercent(double[] gaps) {
        int rejects = 0;
        for (double gap : gaps) {
            if (gap < minGap || gap > maxGap) {
                rejects++;
            }
        }
        return 100.0 * rejects / gaps.length;
    }
}
