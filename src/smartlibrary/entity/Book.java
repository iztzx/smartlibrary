package smartlibrary.entity;

public class Book {
    private int bookId;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private int year;
    private String category;
    private boolean available;

    public Book(int bookId, String isbn, String title, String author,
                String publisher, int year, String category) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.year = year;
        this.category = category;
        this.available = true;
    }

    public Book(int bookId, String isbn, String title, String author,
                String publisher, int year, String category, boolean available) {
        this(bookId, isbn, title, author, publisher, year, category);
        this.available = available;
    }

    public int getBookId() { return bookId; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
    public int getYear() { return year; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public void setYear(int year) { this.year = year; }
    public void setCategory(String category) { this.category = category; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "BookID: " + bookId + " | ISBN: " + isbn + " | Title: " + title
                + " | Author: " + author + " | Publisher: " + publisher
                + " | Year: " + year + " | Category: " + category
                + " | Available: " + (available ? "Yes" : "No");
    }
}
