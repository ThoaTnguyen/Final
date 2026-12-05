package edu.cs5800.library.domain.chain;

import edu.cs5800.library.domain.Copy;
import edu.cs5800.library.domain.CopyStatus;

public final class CopyEligibleHandler extends CheckoutHandler {

    @Override
    protected void check(CheckoutContext context) {
        Copy copy = context.copy();
        if (copy.status() == CopyStatus.AVAILABLE) {
            return;
        }
        if (copy.status() == CopyStatus.ON_HOLD && context.patron().id().equals(copy.holdPatronId())) {
            return;
        }
        if (copy.status() == CopyStatus.ON_HOLD) {
            throw reject(409, "Copy " + copy.id() + " is on hold for another patron");
        }
        throw reject(409, "Copy " + copy.id() + " is already checked out");
    }
}
