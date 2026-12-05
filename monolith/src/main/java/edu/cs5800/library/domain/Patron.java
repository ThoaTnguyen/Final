package edu.cs5800.library.domain;

public final class Patron {

    private final String id;
    private final String name;
    private final String email;
    private final MembershipType membership;
    private boolean active;
    private int balanceCents;

    public Patron(String id, String name, String email, MembershipType membership) {
        if (id == null || id.isBlank()) {
            throw new CirculationException(400, "Patron id is required");
        }
        if (name == null || name.isBlank()) {
            throw new CirculationException(400, "Patron name is required");
        }
        if (email == null || !email.contains("@")) {
            throw new CirculationException(400, "Patron email is required");
        }
        if (membership == null) {
            throw new CirculationException(400, "Membership is required");
        }
        this.id = id;
        this.name = name;
        this.email = email;
        this.membership = membership;
        this.active = true;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public MembershipType membership() {
        return membership;
    }

    public boolean active() {
        return active;
    }

    public int balanceCents() {
        return balanceCents;
    }

    public void deactivate() {
        this.active = false;
    }

    public void charge(int cents) {
        if (cents < 0) {
            throw new CirculationException(400, "Fine cannot be negative");
        }
        this.balanceCents += cents;
    }

    public void pay(int cents) {
        if (cents <= 0) {
            throw new CirculationException(400, "Payment must be positive");
        }
        if (cents > balanceCents) {
            throw new CirculationException(400, "Payment exceeds the balance of " + balanceCents + " cents");
        }
        this.balanceCents -= cents;
    }
}
