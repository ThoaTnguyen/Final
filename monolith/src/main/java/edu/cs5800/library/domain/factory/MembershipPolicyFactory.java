package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;

/**
 * Factory Method: {@link #create()} is implemented by a subclass that knows which policy to build.
 * Checkout code never switches on membership.
 */
public abstract class MembershipPolicyFactory {

    public abstract MembershipPolicy create();

    public static MembershipPolicyFactory forType(MembershipType type) {
        return switch (type) {
            case STUDENT -> new StudentPolicyFactory();
            case FACULTY -> new FacultyPolicyFactory();
            case GUEST -> new GuestPolicyFactory();
        };
    }
}
