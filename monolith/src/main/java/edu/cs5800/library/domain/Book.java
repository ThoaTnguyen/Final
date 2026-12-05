package edu.cs5800.library.domain;

/**
 * Builder: a book is assembled field by field and checked only inside {@link BookBuilder#build()}.
 */
public final class Book {

    private final String id;
    private final String isbn;
    private final String title;
    private final String author;

    private Book(String id, String isbn, String title, String author) {
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }

    public static BookBuilder builder() {
        return new BookBuilder();
    }

    public String id() {
        return id;
    }

    public String isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public static final class BookBuilder {
        private String id;
        private String isbn;
        private String title;
        private String author;

        public BookBuilder id(String id) {
            this.id = id;
            return this;
        }

        public BookBuilder isbn(String isbn) {
            this.isbn = isbn;
            return this;
        }

        public BookBuilder title(String title) {
            this.title = title;
            return this;
        }

        public BookBuilder author(String author) {
            this.author = author;
            return this;
        }

        public Book build() {
            if (isbn == null || isbn.isBlank()) {
                throw new CirculationException(400, "ISBN is required");
            }
            if (title == null || title.isBlank()) {
                throw new CirculationException(400, "Title is required");
            }
            if (author == null || author.isBlank()) {
                throw new CirculationException(400, "Author is required");
            }
            String resolvedId = (id == null || id.isBlank()) ? IdGenerator.INSTANCE.next("book") : id;
            return new Book(resolvedId, isbn.trim(), title.trim(), author.trim());
        }
    }
}
