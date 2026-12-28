/**
 * One dimension in a tolerance stack-up, such as a bearing width.
 * All lengths are in millimeters.
 */
public class Dimension {

    private String name;
    private int direction;   // +1 makes the gap bigger, -1 makes it smaller
    private double nominal;
    private double plus;     // upper tolerance, entered as a positive number
    private double minus;    // lower tolerance, entered as a positive number

    public Dimension(String name, int direction, double nominal, double plus, double minus) {
        if (direction != 1 && direction != -1) {
            throw new IllegalArgumentException(name + ": direction must be 1 or -1");
        }
        if (plus < 0 || minus < 0) {
            throw new IllegalArgumentException(name + ": tolerances must be positive numbers");
        }
        this.name = name;
        this.direction = direction;
        this.nominal = nominal;
        this.plus = plus;
        this.minus = minus;
    }

    public String getName() {
        return name;
    }

    public int getDirection() {
        return direction;
    }

    /** Middle of the tolerance zone. Differs from nominal when plus and minus differ. */
    public double getMean() {
        return nominal + (plus - minus) / 2;
    }

    /** Half the width of the tolerance zone. */
    public double getHalfTolerance() {
        return (plus + minus) / 2;
    }
}
