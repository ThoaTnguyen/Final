package edu.cs5800.library.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IdGeneratorTest {

    @Test
    void singletonIssuesUniquePrefixedIds() {
        String first = IdGenerator.INSTANCE.next("loan");
        String second = IdGenerator.INSTANCE.next("loan");
        assertThat(IdGenerator.INSTANCE).isSameAs(IdGenerator.INSTANCE);
        assertThat(first).startsWith("loan-");
        assertThat(first).isNotEqualTo(second);
    }
}
