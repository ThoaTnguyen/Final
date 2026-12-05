package edu.cs5800.library.config;

import edu.cs5800.library.application.CirculationDeps;
import edu.cs5800.library.domain.chain.CheckoutHandler;
import edu.cs5800.library.domain.chain.CopyEligibleHandler;
import edu.cs5800.library.domain.chain.FineBlockHandler;
import edu.cs5800.library.domain.chain.LoanLimitHandler;
import edu.cs5800.library.domain.chain.PatronActiveHandler;
import edu.cs5800.library.domain.observer.AuditLogObserver;
import edu.cs5800.library.domain.observer.CirculationEventBus;
import edu.cs5800.library.domain.observer.PatronNoticeObserver;
import edu.cs5800.library.infrastructure.AdjustableClock;
import edu.cs5800.library.infrastructure.BookRepository;
import edu.cs5800.library.infrastructure.CopyRepository;
import edu.cs5800.library.infrastructure.HoldRepository;
import edu.cs5800.library.infrastructure.LoanRepository;
import edu.cs5800.library.infrastructure.PatronRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class LibraryConfig {

    @Bean
    AuditLogObserver auditLogObserver() {
        return new AuditLogObserver();
    }

    @Bean
    PatronNoticeObserver patronNoticeObserver() {
        return new PatronNoticeObserver();
    }

    @Bean
    CirculationEventBus circulationEventBus(AuditLogObserver audit, PatronNoticeObserver notices) {
        return new CirculationEventBus(List.of(audit, notices));
    }

    @Bean
    public CheckoutHandler checkoutChain() {
        CheckoutHandler head = new PatronActiveHandler();
        head.link(new CopyEligibleHandler())
                .link(new LoanLimitHandler())
                .link(new FineBlockHandler());
        return head;
    }

    @Bean
    CirculationDeps circulationDeps(
            PatronRepository patrons,
            BookRepository books,
            CopyRepository copies,
            LoanRepository loans,
            HoldRepository holds,
            AdjustableClock clock,
            CirculationEventBus events,
            CheckoutHandler checkoutChain
    ) {
        return new CirculationDeps(patrons, books, copies, loans, holds, clock, events, checkoutChain);
    }
}
