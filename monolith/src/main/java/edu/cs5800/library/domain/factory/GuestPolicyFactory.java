package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.strategy.GuestPenaltyFine;

public final class GuestPolicyFactory extends MembershipPolicyFactory {

    @Override
    public MembershipPolicy create() {
        return new MembershipPolicy(MembershipType.GUEST, 1, 7, 0, 1, new GuestPenaltyFine(200, 100));
    }
}
