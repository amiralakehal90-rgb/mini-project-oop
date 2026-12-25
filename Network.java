package telecom.model;

import java.util.Arrays;

public class Network {
    private Antenna[] antennas = new Antenna[0];

    public boolean addAntenna(Antenna antenna) {
        if (antenna == null) {
            throw new IllegalArgumentException("Antenna is required");
        }
        if (antennas.length > 0 && !overlapsNetwork(antenna)) {
            return false;
        }
        antennas = Arrays.copyOf(antennas, antennas.length + 1);
        antennas[antennas.length - 1] = antenna;
        return true;
    }

    private boolean overlapsNetwork(Antenna candidate) {
        for (Antenna a : antennas) {
            if (a.overlaps(candidate)) return true;
        }
        return false;
    }

  
    public Antenna findAntenna(Position p) {
        Antenna best = null;
        for (Antenna a : antennas) {
            if (a.covers(p) && a.canAcceptNewCall()
                    && (best == null || a.getPosition().distanceTo(p)
                                        < best.getPosition().distanceTo(p))) {
                best = a;
            }
        }
        return best;
    }

    public boolean isCovered(Position p) {
        for (Antenna a : antennas) {
            if (a.covers(p)) return true;
        }
        return false;
    }

  
    public Antenna[] getAntennas() {
        return Arrays.copyOf(antennas, antennas.length);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Network:");
        for (Antenna a : antennas) {
            sb.append("\n  ").append(a);
        }
        return sb.toString();
    }
}
