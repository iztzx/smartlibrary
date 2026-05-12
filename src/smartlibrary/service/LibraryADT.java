package smartlibrary.service;

import smartlibrary.ds.ArrayList;
import smartlibrary.entity.Book;
import smartlibrary.entity.Member;
import smartlibrary.entity.Transaction;

public interface LibraryADT {
    // Book Management
    boolean addBook(Book book);
    boolean removeBook(int bookId);
    boolean updateBook(int bookId, Book updated);
    Book searchBookById(int bookId);
    ArrayList<Book> searchBooksByISBN(String isbn);
    ArrayList<Book> searchBooksByTitle(String title);
    ArrayList<Book> searchBooksByAuthor(String author);
    ArrayList<Book> searchBooksByCategory(String category);
    ArrayList<Book> getAllBooks();
    int getAvailableBookCount();
    int getTotalBookCount();

    // Member Management
    boolean registerMember(Member member);
    boolean removeMember(int memberId);
    boolean updateMember(int memberId, Member updated);
    Member searchMemberById(int memberId);
    ArrayList<Member> searchMembersByName(String name);
    ArrayList<Member> getAllMembers();

    // Lending Operations
    boolean borrowBook(int bookId, int memberId);
    boolean returnBook(int bookId);
    boolean renewBook(int bookId);
    double calculateFine(int bookId);
    ArrayList<Transaction> getOverdueBooks();
    ArrayList<Transaction> getMemberBorrowHistory(int memberId);
    ArrayList<Transaction> getAllActiveTransactions();

    // Borrow Stack (Undo)
    boolean undoLastBorrow(int memberId);
    Transaction peekLastBorrow(int memberId);

    // Utility
    boolean isBookAvailable(int bookId);
    boolean canMemberBorrow(int memberId);
    void displayAllBooks();
    void displayAllMembers();
    void displayOverdueBooks();

    // Persistence
    void loadFromFile(String booksFile, String membersFile, String transactionsFile);
    void saveToFile(String booksFile, String membersFile, String transactionsFile);
}
