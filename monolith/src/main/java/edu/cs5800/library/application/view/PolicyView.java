package edu.cs5800.library.application.view;

import edu.cs5800.library.domain.factory.MembershipPolicy;

public record PolicyView(
        String type,
        int maxOpenLoans,
        int loanDays,
        int maxRenewals,
        int fineBlockThresholdCents,
        String fineStrategy
) {
    public static PolicyView of(MembershipPolicy policy) {
        return new PolicyView(
                policy.type().name(),
                policy.maxOpenLoans(),
                policy.loanDays(),
                policy.maxRenewals(),
                policy.fineBlockThresholdCents(),
                policy.fineStrategy().name());
    }
}
