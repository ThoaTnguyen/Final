package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.strategy.FineStrategy;

public record MembershipPolicy(
        MembershipType type,
        int maxOpenLoans,
        int loanDays,
        int maxRenewals,
        int fineBlockThresholdCents,
        FineStrategy fineStrategy
) {
}
