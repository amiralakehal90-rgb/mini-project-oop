package telecom.model;

public class Position {
    private final double x;
    private final double y;

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public double getY() { return y; }

    /** Distance in kilometres between this position and another one. */
    public double distanceTo(Position other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return Double.compare(x, p.x) == 0 && Double.compare(y, p.y) == 0;
    }


    @Override
    public String toString() { return "(" + x + ", " + y + ")"; }
}