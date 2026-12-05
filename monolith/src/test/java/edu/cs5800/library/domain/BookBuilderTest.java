package edu.cs5800.library.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookBuilderTest {

    @Test
    void builderAssignsAnIdWhenTheCallerDoesNot() {
        Book book = Book.builder().isbn("111").title("Dune").author("Frank Herbert").build();
        assertThat(book.id()).startsWith("book-");
        assertThat(book.title()).isEqualTo("Dune");
    }

    @Test
    void builderRejectsABlankTitle() {
        assertThatThrownBy(() -> Book.builder().isbn("111").title("  ").author("Author").build())
                .isInstanceOf(CirculationException.class)
                .hasMessageContaining("Title");
    }
}
