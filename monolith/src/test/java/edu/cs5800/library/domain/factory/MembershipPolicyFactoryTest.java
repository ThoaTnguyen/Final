package edu.cs5800.library.domain.factory;

import edu.cs5800.library.domain.MembershipType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MembershipPolicyFactoryTest {

    @Test
    void eachMembershipBuildsADifferentPolicyAndFineStrategy() {
        MembershipPolicy student = MembershipPolicyFactory.forType(MembershipType.STUDENT).create();
        MembershipPolicy faculty = MembershipPolicyFactory.forType(MembershipType.FACULTY).create();
        MembershipPolicy guest = MembershipPolicyFactory.forType(MembershipType.GUEST).create();

        assertThat(student.maxOpenLoans()).isEqualTo(3);
        assertThat(student.loanDays()).isEqualTo(14);
        assertThat(student.fineStrategy().name()).isEqualTo("standard-daily-25");

        assertThat(faculty.loanDays()).isEqualTo(28);
        assertThat(faculty.maxRenewals()).isEqualTo(2);
        assertThat(faculty.fineStrategy().assessCents(4)).isEqualTo(10);

        assertThat(guest.maxOpenLoans()).isEqualTo(1);
        assertThat(guest.maxRenewals()).isZero();
        assertThat(guest.fineStrategy().assessCents(1)).isEqualTo(200);
    }
}
