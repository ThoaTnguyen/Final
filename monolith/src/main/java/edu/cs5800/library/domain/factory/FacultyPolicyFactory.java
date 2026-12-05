package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.strategy.GracePeriodFine;

public final class FacultyPolicyFactory extends MembershipPolicyFactory {

    @Override
    public MembershipPolicy create() {
        return new MembershipPolicy(MembershipType.FACULTY, 10, 28, 2, 2500, new GracePeriodFine(3, 10));
    }
}
