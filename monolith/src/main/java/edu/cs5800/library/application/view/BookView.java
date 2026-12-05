package edu.cs5800.library.application.view;

import java.util.List;

public record BookView(String id, String isbn, String title, String author, List<CopyView> copies) {
}
