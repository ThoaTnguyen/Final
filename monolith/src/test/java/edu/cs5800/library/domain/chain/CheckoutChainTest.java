package edu.cs5800.library.domain.chain;

import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.CirculationException;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.factory.MembershipPolicyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CheckoutChainTest {

    private CheckoutHandler chain;

    @BeforeEach
    void setUp() {
        chain = new PatronActiveHandler();
        chain.link(new CopyEligibleHandler())
                .link(new LoanLimitHandler())
                .link(new FineBlockHandler());
    }

    @Test
    void inactivePatronIsRejectedBeforeLaterRules() {
        Patron patron = new Patron("p", "Pat", "pat@test.edu", MembershipType.STUDENT);
        patron.deactivate();
        CheckoutContext context = context(patron, new Copy("c", "b"), 0);

        assertThatThrownBy(() -> chain.handle(context))
                .isInstanceOf(CirculationException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void guestAtTheLoanLimitIsRejected() {
        Patron patron = new Patron("p", "Pat", "pat@test.edu", MembershipType.GUEST);
        CheckoutContext context = context(patron, new Copy("c", "b"), 1);

        assertThatThrownBy(() -> chain.handle(context)).hasMessageContaining("at most 1");
    }

    @Test
    void anyGuestBalanceBlocksTheNextCheckout() {
        Patron patron = new Patron("p", "Pat", "pat@test.edu", MembershipType.GUEST);
        patron.charge(200);
        CheckoutContext context = context(patron, new Copy("c", "b"), 0);

        assertThatThrownBy(() -> chain.handle(context)).hasMessageContaining("Outstanding balance");
    }

    private CheckoutContext context(Patron patron, Copy copy, int openLoans) {
        Book book = Book.builder().id("b").isbn("123").title("Title").author("Author").build();
        return new CheckoutContext(
                patron,
                copy,
                book,
                openLoans,
                MembershipPolicyFactory.forType(patron.membership()).create());
    }
}
