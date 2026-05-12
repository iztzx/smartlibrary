package smartlibrary.service;

import smartlibrary.ds.*;
import smartlibrary.ds.ArrayList;
import smartlibrary.entity.Book;
import smartlibrary.entity.Member;
import smartlibrary.entity.Transaction;
import smartlibrary.persistence.FileManager;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SmartLibrary implements LibraryADT {
    private final BST<Book> catalogue = new BST<>(Book::getBookId);
    private final BST<Member> members = new BST<>(Member::getMemberId);
    private final LendingQueue lendingQueue = new LendingQueue();
    private final HashMap<Integer, BorrowStack> borrowStacks = new HashMap<>();
    private int nextTransactionId = 1;

    private static final int MAX_BORROW = 5;
    private static final int LOAN_DAYS = 14;
    private static final double FINE_PER_DAY = 1.00;

    private double computeOverdueFine(Transaction tx) {
        LocalDate due = tx.getDueDate();
        LocalDate checkDate = tx.getReturnDate() != null ? tx.getReturnDate() : LocalDate.now();
        long days = ChronoUnit.DAYS.between(due, checkDate);
        return days > 0 ? days * FINE_PER_DAY : 0.0;
    }

    private BorrowStack getOrCreateStack(int memberId) {
        BorrowStack stack = borrowStacks.get(memberId);
        if (stack == null) {
            stack = new BorrowStack();
            borrowStacks.put(memberId, stack);
        }
        return stack;
    }

    @Override
    public boolean addBook(Book book) { return catalogue.insert(book); }

    @Override
    public boolean removeBook(int bookId) {
        Book book = catalogue.search(bookId);
        if (book == null || !book.isAvailable()) return false;
        catalogue.remove(bookId);
        return true;
    }

    @Override
    public boolean updateBook(int bookId, Book updated) {
        Book existing = catalogue.search(bookId);
        if (existing == null) return false;
        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setPublisher(updated.getPublisher());
        existing.setYear(updated.getYear());
        existing.setCategory(updated.getCategory());
        return true;
    }

    @Override
    public Book searchBookById(int bookId) { return catalogue.search(bookId); }

    @Override
    public ArrayList<Book> searchBooksByISBN(String isbn) {
        ArrayList<Book> results = new ArrayList<>();
        catalogue.filterToList(b -> b.getIsbn().equals(isbn), results);
        return results;
    }

    @Override
    public ArrayList<Book> searchBooksByTitle(String title) {
        String q = title.toLowerCase();
        ArrayList<Book> results = new ArrayList<>();
        catalogue.filterToList(b -> b.getTitle().toLowerCase().contains(q), results);
        return results;
    }

    @Override
    public ArrayList<Book> searchBooksByAuthor(String author) {
        String q = author.toLowerCase();
        ArrayList<Book> results = new ArrayList<>();
        catalogue.filterToList(b -> b.getAuthor().toLowerCase().contains(q), results);
        return results;
    }

    @Override
    public ArrayList<Book> searchBooksByCategory(String category) {
        ArrayList<Book> results = new ArrayList<>();
        catalogue.filterToList(b -> b.getCategory().equalsIgnoreCase(category), results);
        return results;
    }

    @Override
    public ArrayList<Book> getAllBooks() { return catalogue.inOrderTraversal(); }

    @Override
    public int getAvailableBookCount() {
        return catalogue.countIf(Book::isAvailable);
    }

    @Override
    public int getTotalBookCount() { return catalogue.size(); }

    @Override
    public boolean registerMember(Member member) { return members.insert(member); }

    @Override
    public boolean removeMember(int memberId) {
        if (members.search(memberId) == null) return false;
        ArrayList<Transaction> active = lendingQueue.findByMemberId(memberId);
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).isActive()) return false;
        }
        members.remove(memberId);
        borrowStacks.remove(memberId);
        return true;
    }

    @Override
    public boolean updateMember(int memberId, Member updated) {
        Member existing = members.search(memberId);
        if (existing == null) return false;
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setMemberType(updated.getMemberType());
        return true;
    }

    @Override
    public Member searchMemberById(int memberId) { return members.search(memberId); }

    @Override
    public ArrayList<Member> searchMembersByName(String name) {
        String q = name.toLowerCase();
        ArrayList<Member> results = new ArrayList<>();
        members.filterToList(m -> m.getName().toLowerCase().contains(q), results);
        return results;
    }

    @Override
    public ArrayList<Member> getAllMembers() { return members.inOrderTraversal(); }

    @Override
    public boolean borrowBook(int bookId, int memberId) {
        Book book = catalogue.search(bookId);
        if (book == null || !book.isAvailable()) return false;
        Member member = members.search(memberId);
        if (member == null || !member.isActive()) return false;
        if (!canMemberBorrow(memberId)) return false;

        book.setAvailable(false);
        Transaction tx = new Transaction(nextTransactionId++, bookId, memberId,
                LocalDate.now(), LocalDate.now().plusDays(LOAN_DAYS));
        lendingQueue.enqueue(tx);
        getOrCreateStack(memberId).push(tx);
        return true;
    }

    @Override
    public boolean returnBook(int bookId) {
        Transaction tx = lendingQueue.findByBookId(bookId);
        if (tx == null || !tx.isActive()) return false;
        Book book = catalogue.search(bookId);
        if (book != null) book.setAvailable(true);
        tx.setReturnDate(LocalDate.now());
        tx.setFine(computeOverdueFine(tx));
        return true;
    }

    @Override
    public boolean renewBook(int bookId) {
        Transaction tx = lendingQueue.findByBookId(bookId);
        if (tx == null || !tx.isActive()) return false;
        tx.setDueDate(tx.getDueDate().plusDays(LOAN_DAYS));
        return true;
    }

    @Override
    public double calculateFine(int bookId) {
        Transaction tx = lendingQueue.findByBookId(bookId);
        if (tx == null) return 0.0;
        return computeOverdueFine(tx);
    }

    @Override
    public ArrayList<Transaction> getOverdueBooks() {
        ArrayList<Transaction> results = new ArrayList<>();
        ArrayList<Transaction> active = lendingQueue.getActiveTransactions();
        LocalDate today = LocalDate.now();
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).getDueDate().isBefore(today)) {
                results.add(active.get(i));
            }
        }
        return results;
    }

    @Override
    public ArrayList<Transaction> getMemberBorrowHistory(int memberId) {
        return lendingQueue.findByMemberId(memberId);
    }

    @Override
    public ArrayList<Transaction> getAllActiveTransactions() {
        return lendingQueue.getActiveTransactions();
    }

    @Override
    public boolean undoLastBorrow(int memberId) {
        BorrowStack stack = borrowStacks.get(memberId);
        if (stack == null || stack.isEmpty()) return false;
        Transaction tx = stack.pop();
        if (!tx.isActive()) return false;
        Book book = catalogue.search(tx.getBookId());
        if (book != null) book.setAvailable(true);
        lendingQueue.removeByBookId(tx.getBookId());
        return true;
    }

    @Override
    public Transaction peekLastBorrow(int memberId) {
        BorrowStack stack = borrowStacks.get(memberId);
        return stack == null ? null : stack.peek();
    }

    @Override
    public boolean isBookAvailable(int bookId) {
        Book book = catalogue.search(bookId);
        return book != null && book.isAvailable();
    }

    @Override
    public boolean canMemberBorrow(int memberId) {
        ArrayList<Transaction> history = lendingQueue.findByMemberId(memberId);
        int activeCount = 0;
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).isActive()) activeCount++;
        }
        return activeCount < MAX_BORROW;
    }

    @Override
    public void displayAllBooks() {
        ArrayList<Book> all = catalogue.inOrderTraversal();
        if (all.isEmpty()) { System.out.println("No books in catalogue."); return; }
        System.out.printf("%-6s %-18s %-25s %-15s %-15s %-6s %-15s %-10s%n",
                "ID", "ISBN", "Title", "Author", "Publisher", "Year", "Category", "Available");
        System.out.println("-".repeat(120));
        for (int i = 0; i < all.size(); i++) {
            Book b = all.get(i);
            System.out.printf("%-6d %-18s %-25s %-15s %-15s %-6d %-15s %-10s%n",
                    b.getBookId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getPublisher(), b.getYear(), b.getCategory(),
                    b.isAvailable() ? "Yes" : "No");
        }
    }

    @Override
    public void displayAllMembers() {
        ArrayList<Member> all = members.inOrderTraversal();
        if (all.isEmpty()) { System.out.println("No members registered."); return; }
        System.out.printf("%-8s %-20s %-15s %-25s %-10s %-8s%n",
                "ID", "Name", "Phone", "Email", "Type", "Active");
        System.out.println("-".repeat(90));
        for (int i = 0; i < all.size(); i++) {
            Member m = all.get(i);
            System.out.printf("%-8d %-20s %-15s %-25s %-10s %-8s%n",
                    m.getMemberId(), m.getName(), m.getPhone(), m.getEmail(),
                    m.getMemberType(), m.isActive() ? "Yes" : "No");
        }
    }

    @Override
    public void displayOverdueBooks() {
        ArrayList<Transaction> overdue = getOverdueBooks();
        if (overdue.isEmpty()) { System.out.println("No overdue books."); return; }
        System.out.printf("%-6s %-8s %-8s %-12s %-12s %-10s%n",
                "TxID", "BookID", "MemID", "Borrowed", "Due", "Fine (RM)");
        System.out.println("-".repeat(65));
        for (int i = 0; i < overdue.size(); i++) {
            Transaction tx = overdue.get(i);
            System.out.printf("%-6d %-8d %-8d %-12s %-12s RM %.2f%n",
                    tx.getTransactionId(), tx.getBookId(), tx.getMemberId(),
                    tx.getBorrowDate(), tx.getDueDate(), computeOverdueFine(tx));
        }
    }

    @Override
    public void loadFromFile(String booksFile, String membersFile, String transactionsFile) {
        FileManager.loadBooks(catalogue, booksFile);
        FileManager.loadMembers(members, membersFile);
        FileManager.loadTransactions(lendingQueue, transactionsFile);

        ArrayList<Transaction> all = lendingQueue.getAll();
        for (int i = 0; i < all.size(); i++) {
            Transaction tx = all.get(i);
            if (tx.getTransactionId() >= nextTransactionId) {
                nextTransactionId = tx.getTransactionId() + 1;
            }
            if (tx.isActive()) {
                getOrCreateStack(tx.getMemberId()).push(tx);
            }
        }
    }

    @Override
    public void saveToFile(String booksFile, String membersFile, String transactionsFile) {
        FileManager.saveBooks(catalogue, booksFile);
        FileManager.saveMembers(members, membersFile);
        FileManager.saveTransactions(lendingQueue, transactionsFile);
    }
}
