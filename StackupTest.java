/**
 * Checks the math against answers worked out by hand.
 * Usage: java StackupTest
 */
public class StackupTest {

    private static int failures = 0;

    public static void main(String[] args) {
        // 10 +/-0.3 minus 6 +/-0.4: gap 4, worst case 0.7, RSS 0.5 (3-4-5 triangle)
        Stackup s = new Stackup(3.5, 4.5);
        Dimension slot = new Dimension("Slot", 1, 10, 0.3, 0.3);
        s.add(slot);
        s.add(new Dimension("Block", -1, 6, 0.4, 0.4));
        check("mean gap", 4.0, s.meanGap(), 1e-9);
        check("worst case", 0.7, s.worstCaseTolerance(), 1e-9);
        check("RSS", 0.5, s.rssTolerance(), 1e-9);
        check("contribution", 36.0, s.contribution(slot), 1e-9);

        // Limits sit exactly at 3 sigma, so about 0.27% should be rejected
        check("Monte Carlo reject %", 0.27, s.rejectPercent(s.simulate(1000000, 1)), 0.03);

        // 12 +0/-0.12 is the same as 11.94 +/-0.06
        Dimension bearing = new Dimension("Bearing", -1, 12, 0, 0.12);
        check("uneven tolerance mean", 11.94, bearing.getMean(), 1e-9);
        check("uneven half tolerance", 0.06, bearing.getHalfTolerance(), 1e-9);

        if (failures > 0) {
            System.out.println(failures + " test(s) failed");
            System.exit(1);
        }
        System.out.println("All tests passed");
    }

    private static void check(String name, double expected, double actual, double allowed) {
        if (Math.abs(expected - actual) <= allowed) {
            System.out.println("PASS  " + name);
        } else {
            System.out.println("FAIL  " + name + ": expected " + expected + ", got " + actual);
            failures++;
        }
    }
}
