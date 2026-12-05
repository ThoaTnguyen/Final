package edu.cs5800.courier.dispatch.domain;

public final class Courier {

    private final String id;
    private final String name;
    private final VehicleType vehicle;
    private boolean onShift;
    private int load;

    public Courier(String id, String name, VehicleType vehicle) {
        this.id = id;
        this.name = name;
        this.vehicle = vehicle;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public VehicleType vehicle() {
        return vehicle;
    }

    public boolean onShift() {
        return onShift;
    }

    public int load() {
        return load;
    }

    public void markOnShift() {
        this.onShift = true;
    }

    public void incrementLoad() {
        this.load++;
    }
}
