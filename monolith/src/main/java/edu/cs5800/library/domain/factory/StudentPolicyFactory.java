package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.strategy.StandardDailyFine;

public final class StudentPolicyFactory extends MembershipPolicyFactory {

    @Override
    public MembershipPolicy create() {
        return new MembershipPolicy(MembershipType.STUDENT, 3, 14, 1, 1000, new StandardDailyFine(25));
    }
}
