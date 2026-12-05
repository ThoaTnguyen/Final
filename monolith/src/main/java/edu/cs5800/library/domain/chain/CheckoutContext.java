package edu.cs5800.library.domain.chain;

import edu.cs5800.library.domain.Book;
import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.Patron;
import edu.cs5800.library.domain.factory.MembershipPolicy;

public record CheckoutContext(Patron patron, Copy copy, Book book, int openLoanCount, MembershipPolicy policy) {
}
