package edu.cs5800.library.application.view;

import edu.cs5800.library.domain.Copy;

public record CopyView(String id, String bookId, String status, String borrowerId, String holdPatronId) {
    public static CopyView of(Copy copy) {
        return new CopyView(copy.id(), copy.bookId(), copy.status().name(), copy.borrowerId(), copy.holdPatronId());
    }
}
