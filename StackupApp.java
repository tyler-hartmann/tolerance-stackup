import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Reads a stack-up from a CSV file and prints a report.
 * Usage: java StackupApp examples/bearing_housing.csv
 */
public class StackupApp {

    private static final int BUILDS = 1000000;
    private static final long SEED = 42;   // fixed so results are repeatable

    public static void main(String[] args) throws FileNotFoundException {
        if (args.length != 1) {
            System.out.println("Usage: java StackupApp <file.csv>");
            return;
        }
        Stackup stackup = readFile(args[0]);
        double[] gaps = stackup.simulate(BUILDS, SEED);
        printReport(stackup, gaps);
        printHistogram(stackup, gaps);
    }

    /** First data line is "limits,min,max". The rest are dimensions. */
    public static Stackup readFile(String fileName) throws FileNotFoundException {
        Stackup stackup = null;
        try (Scanner in = new Scanner(new File(fileName))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split("\\s*,\\s*");
                if (stackup == null) {
                    if (p.length != 3 || !p[0].equals("limits")) {
                        throw new IllegalArgumentException("First line must be: limits,min,max");
                    }
                    stackup = new Stackup(Double.parseDouble(p[1]), Double.parseDouble(p[2]));
                } else {
                    if (p.length != 5) {
                        throw new IllegalArgumentException("Expected 5 values: " + line);
                    }
                    stackup.add(new Dimension(p[0], Integer.parseInt(p[1]),
                            Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                            Double.parseDouble(p[4])));
                }
            }
        }
        if (stackup == null || stackup.getDimensions().isEmpty()) {
            throw new IllegalArgumentException("No dimensions found in " + fileName);
        }
        return stackup;
    }

    public static void printReport(Stackup s, double[] gaps) {
        System.out.printf("Required gap: %.3f to %.3f mm%n", s.getMinGap(), s.getMaxGap());
        System.out.printf("Mean gap:     %.3f mm%n%n", s.meanGap());
        printMethod("Worst case", s, s.worstCaseTolerance());
        printMethod("RSS", s, s.rssTolerance());
        System.out.printf("Monte Carlo:  %.2f%% rejected (%,d builds)%n%n",
                s.rejectPercent(gaps), gaps.length);

        System.out.println("Share of variation by dimension:");
        for (Dimension d : s.getDimensions()) {
            System.out.printf("  %-18s %5.1f%%%n", d.getName(), s.contribution(d));
        }
    }

    private static void printMethod(String name, Stackup s, double tolerance) {
        double low = s.meanGap() - tolerance;
        double high = s.meanGap() + tolerance;
        String result = "FAIL";
        if (low >= s.getMinGap() && high <= s.getMaxGap()) {
            result = "PASS";
        }
        System.out.printf("%-13s %.3f to %.3f mm  %s%n", name + ":", low, high, result);
    }

    /** Text histogram of the simulated gaps, covering the worst-case range. */
    public static void printHistogram(Stackup s, double[] gaps) {
        int bins = 20;
        double low = s.meanGap() - s.worstCaseTolerance();
        double width = 2 * s.worstCaseTolerance() / bins;
        if (width == 0) {
            return;   // no tolerance means no variation to plot
        }
        int[] counts = new int[bins];
        int tallest = 1;
        for (double gap : gaps) {
            int bin = (int) Math.floor((gap - low) / width);
            if (bin >= 0 && bin < bins) {
                counts[bin]++;
                tallest = Math.max(tallest, counts[bin]);
            }
        }
        System.out.println("\nSimulated gap (mm), bin centers:");
        for (int i = 0; i < bins; i++) {
            String bar = "";
            for (int j = 0; j < 50 * counts[i] / tallest; j++) {
                bar += "#";
            }
            System.out.printf("%7.3f | %s%n", low + (i + 0.5) * width, bar);
        }
    }
}
