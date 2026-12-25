package telecom.model;

public class Antenna implements Locatable {
    private final String id;
    private final Position position;
    private final double radius;
    private final int capacity;
    private int activeCalls;

    public Antenna(String id, Position position, double radius, int capacity) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Antenna id is required");
        }
        if (position == null) {
            throw new IllegalArgumentException("Position is required");
        }
        if (radius <= 0) {
            throw new IllegalArgumentException("Radius must be positive");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.id = id;
        this.position = position;
        this.radius = radius;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    @Override
    public Position getPosition() { return position; }
    public double getRadius() { return radius; }
    public int getCapacity() { return capacity; }
    public int getActiveCalls() { return activeCalls; }


    public boolean covers(Position p) {
        return position.distanceTo(p) <= radius;
    }


    public boolean overlaps(Antenna other) {
        return distanceTo(other) <= radius + other.radius;
    }

    public boolean canAcceptNewCall() {
        return activeCalls < capacity;
    }

    public boolean incrementActiveCalls() {
        if (!canAcceptNewCall()) return false;
        activeCalls++;
        return true;
    }

    public void decrementActiveCalls() {
        if (activeCalls > 0) activeCalls--;
    }

    @Override
    public String toString() {
        return "Antenna " + id + " at " + position + ", radius " + radius
                + " km, load " + activeCalls + "/" + capacity;
    }
}
