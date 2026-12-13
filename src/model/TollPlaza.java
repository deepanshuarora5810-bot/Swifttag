package model;

import java.io.Serializable;

/**
 * Represents a Toll Plaza location managing multiple lanes.
 * Direct public attribute access is used without encapsulation.
 */
public class TollPlaza implements Serializable {
    private static final long serialVersionUID = 1L;

    public String plazaId;
    public String plazaName;
    public String location;
    public String highwayNumber;
    public int totalLanes;
    public int activeLanes;

    public TollPlaza() {
        this("TP-001", "National Highway Plaza", "Delhi-Jaipur Highway (NH-48)", "NH-48", 8, 8);
    }

    public TollPlaza(String plazaId, String plazaName, String location) {
        this(plazaId, plazaName, location, "NH-48", 6, 6);
    }

    public TollPlaza(String plazaId, String plazaName, String location, String highwayNumber, int totalLanes, int activeLanes) {
        this.plazaId = plazaId;
        this.plazaName = plazaName;
        this.location = location;
        this.highwayNumber = highwayNumber;
        this.totalLanes = totalLanes;
        this.activeLanes = activeLanes;
    }

    // Simple check to match plaza by ID
    public boolean isSamePlaza(String id) {
        if (this.plazaId == null || id == null) {
            return false;
        }
        return this.plazaId.equalsIgnoreCase(id.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof TollPlaza) {
            TollPlaza tollPlaza = (TollPlaza) o;
            if (this.plazaId != null) {
                return this.plazaId.equalsIgnoreCase(tollPlaza.plazaId);
            }
        }
        return false;
    }

    @Override
    public int hashCode() {
        return this.plazaId != null ? this.plazaId.toUpperCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Lanes: %d/%d", plazaId, plazaName, location, activeLanes, totalLanes);
    }
}
