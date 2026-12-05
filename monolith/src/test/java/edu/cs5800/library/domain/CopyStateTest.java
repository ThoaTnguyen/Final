package edu.cs5800.library.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CopyStateTest {

    @Test
    void availableCopyCanBeCheckedOutAndReturned() {
        Copy copy = new Copy("c1", "b1");
        copy.checkout("p1");
        assertThat(copy.status()).isEqualTo(CopyStatus.CHECKED_OUT);
        assertThat(copy.borrowerId()).isEqualTo("p1");

        copy.returnCopy();
        assertThat(copy.status()).isEqualTo(CopyStatus.AVAILABLE);
        assertThat(copy.borrowerId()).isNull();
    }

    @Test
    void checkedOutCopyRejectsASecondCheckout() {
        Copy copy = new Copy("c1", "b1");
        copy.checkout("p1");
        assertThatThrownBy(() -> copy.checkout("p2"))
                .isInstanceOf(CirculationException.class)
                .hasMessageContaining("already checked out");
    }

    @Test
    void holdCanBeClaimedOnlyByThePatronItIsReservedFor() {
        Copy copy = new Copy("c1", "b1");
        copy.reserveFor("p2");
        assertThat(copy.status()).isEqualTo(CopyStatus.ON_HOLD);
        assertThatThrownBy(() -> copy.checkout("p1")).hasMessageContaining("on hold");

        copy.checkout("p2");
        assertThat(copy.status()).isEqualTo(CopyStatus.CHECKED_OUT);
        assertThat(copy.borrowerId()).isEqualTo("p2");
    }
}
