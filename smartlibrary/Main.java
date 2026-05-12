package smartlibrary;

import smartlibrary.ds.ArrayList;
import smartlibrary.entity.Book;
import smartlibrary.entity.Member;
import smartlibrary.entity.Transaction;
import smartlibrary.service.LibraryADT;
import smartlibrary.service.SmartLibrary;

import com.formdev.flatlaf.FlatIntelliJLaf;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Main extends JFrame {
    private final LibraryADT library;
    private static final String BOOKS_FILE = "smartlibrary/books.txt";
    private static final String MEMBERS_FILE = "smartlibrary/members.txt";
    private static final String TRANSACTIONS_FILE = "smartlibrary/transactions.txt";

    private JTable bookTable;
    private DefaultTableModel bookTableModel;
    private JTable memberTable;
    private DefaultTableModel memberTableModel;
    private JTable transactionTable;
    private DefaultTableModel transactionTableModel;
    private JLabel booksCountLabel;
    private JLabel loansCountLabel;
    private JLabel overdueCountLabel;

    public Main() {
        super("Smart Library System");
        this.library = new SmartLibrary();
        library.loadFromFile(BOOKS_FILE, MEMBERS_FILE, TRANSACTIONS_FILE);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                library.saveToFile(BOOKS_FILE, MEMBERS_FILE, TRANSACTIONS_FILE);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", createBookPanel());
        tabs.addTab("Members", createMemberPanel());
        tabs.addTab("Lending", createLendingPanel());
        root.add(tabs, BorderLayout.CENTER);

        root.add(createStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        refreshAllTables();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(74, 111, 165));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Smart Library");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        stats.setOpaque(false);
        booksCountLabel = createStatLabel("Books: 0");
        loansCountLabel = createStatLabel("Active Loans: 0");
        overdueCountLabel = createStatLabel("Overdue: 0");
        stats.add(booksCountLabel);
        stats.add(loansCountLabel);
        stats.add(overdueCountLabel);
        header.add(stats, BorderLayout.EAST);

        return header;
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 13f));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        bar.setBackground(new Color(245, 245, 245));

        JLabel left = new JLabel("Smart Library Management System");
        left.setFont(left.getFont().deriveFont(11f));
        left.setForeground(new Color(120, 120, 120));

        JLabel right = new JLabel(java.time.LocalDate.now().toString());
        right.setFont(right.getFont().deriveFont(11f));
        right.setForeground(new Color(120, 120, 120));

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ==================== BOOKS TAB ====================

    private JPanel createBookPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        bookTableModel = new DefaultTableModel(
                new String[]{"ID", "ISBN", "Title", "Author", "Publisher", "Year", "Category", "Available"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(bookTableModel);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(bookTable, new int[]{50, 140, 200, 150, 120, 60, 120, 70});
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);
        panel.add(createBookButtonPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createBookButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = createPrimaryButton("Add Book");
        JButton update = new JButton("Update Book");
        JButton remove = new JButton("Remove Book");
        JButton search = new JButton("Search");
        JButton refresh = new JButton("Refresh");

        add.addActionListener(e -> showAddBookDialog());
        update.addActionListener(e -> showUpdateBookDialog());
        remove.addActionListener(e -> removeSelectedBook());
        search.addActionListener(e -> showSearchBookDialog());
        refresh.addActionListener(e -> refreshBookTable());

        buttons.add(add);
        buttons.add(update);
        buttons.add(remove);
        buttons.add(search);
        buttons.add(refresh);
        buttons.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return buttons;
    }

    private void showAddBookDialog() {
        JTextField idF = new JTextField(5), isbnF = new JTextField(10), titleF = new JTextField(10);
        JTextField authorF = new JTextField(10), pubF = new JTextField(10), yearF = new JTextField(5);
        JTextField catF = new JTextField(10);
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Book ID:")); p.add(idF);
        p.add(new JLabel("ISBN:")); p.add(isbnF);
        p.add(new JLabel("Title:")); p.add(titleF);
        p.add(new JLabel("Author:")); p.add(authorF);
        p.add(new JLabel("Publisher:")); p.add(pubF);
        p.add(new JLabel("Year:")); p.add(yearF);
        p.add(new JLabel("Category:")); p.add(catF);

        if (JOptionPane.showConfirmDialog(this, p, "Add Book",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Book book = new Book(
                        Integer.parseInt(idF.getText().trim()),
                        isbnF.getText().trim(), titleF.getText().trim(),
                        authorF.getText().trim(), pubF.getText().trim(),
                        Integer.parseInt(yearF.getText().trim()),
                        catF.getText().trim());
                if (library.addBook(book)) {
                    refreshBookTable();
                } else {
                    showError("A book with this ID already exists.");
                }
            } catch (NumberFormatException ex) {
                showError("Invalid number format.");
            }
        }
    }

    private void showUpdateBookDialog() {
        int row = bookTable.getSelectedRow();
        if (row < 0) { showError("Select a book to update."); return; }
        int bookId = (int) bookTableModel.getValueAt(row, 0);
        Book existing = library.searchBookById(bookId);
        if (existing == null) { showError("Book not found."); return; }

        JTextField titleF = new JTextField(existing.getTitle(), 10);
        JTextField authorF = new JTextField(existing.getAuthor(), 10);
        JTextField pubF = new JTextField(existing.getPublisher(), 10);
        JTextField yearF = new JTextField(String.valueOf(existing.getYear()), 5);
        JTextField catF = new JTextField(existing.getCategory(), 10);
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Title:")); p.add(titleF);
        p.add(new JLabel("Author:")); p.add(authorF);
        p.add(new JLabel("Publisher:")); p.add(pubF);
        p.add(new JLabel("Year:")); p.add(yearF);
        p.add(new JLabel("Category:")); p.add(catF);

        if (JOptionPane.showConfirmDialog(this, p, "Update Book",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Book updated = new Book(bookId, existing.getIsbn(),
                        titleF.getText().trim(), authorF.getText().trim(),
                        pubF.getText().trim(), Integer.parseInt(yearF.getText().trim()),
                        catF.getText().trim());
                if (library.updateBook(bookId, updated)) {
                    refreshBookTable();
                } else {
                    showError("Update failed.");
                }
            } catch (NumberFormatException ex) {
                showError("Invalid number format.");
            }
        }
    }

    private void removeSelectedBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) { showError("Select a book to remove."); return; }
        int bookId = (int) bookTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Remove book " + bookId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (library.removeBook(bookId)) {
                refreshBookTable();
            } else {
                showError("Cannot remove. Book not found or currently borrowed.");
            }
        }
    }

    private void showSearchBookDialog() {
        String[] options = {"By Title", "By Author", "By Category", "By ISBN"};
        int choice = JOptionPane.showOptionDialog(this, "Search books by:", "Search Book",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice < 0) return;

        String query = JOptionPane.showInputDialog(this, "Enter search term:");
        if (query == null || query.trim().isEmpty()) return;

        ArrayList<Book> results;
        switch (choice) {
            case 0: results = library.searchBooksByTitle(query.trim()); break;
            case 1: results = library.searchBooksByAuthor(query.trim()); break;
            case 2: results = library.searchBooksByCategory(query.trim()); break;
            case 3: results = library.searchBooksByISBN(query.trim()); break;
            default: return;
        }
        populateBookTable(results);
        if (results.isEmpty()) showError("No books found.");
    }

    // ==================== MEMBERS TAB ====================

    private JPanel createMemberPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        memberTableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone", "Email", "Type", "Active"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        memberTable = new JTable(memberTableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(memberTable, new int[]{60, 150, 120, 200, 80, 70});
        panel.add(new JScrollPane(memberTable), BorderLayout.CENTER);
        panel.add(createMemberButtonPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMemberButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = createPrimaryButton("Register Member");
        JButton update = new JButton("Update Member");
        JButton remove = new JButton("Remove Member");
        JButton search = new JButton("Search");
        JButton refresh = new JButton("Refresh");

        add.addActionListener(e -> showAddMemberDialog());
        update.addActionListener(e -> showUpdateMemberDialog());
        remove.addActionListener(e -> removeSelectedMember());
        search.addActionListener(e -> showSearchMemberDialog());
        refresh.addActionListener(e -> refreshMemberTable());

        buttons.add(add);
        buttons.add(update);
        buttons.add(remove);
        buttons.add(search);
        buttons.add(refresh);
        buttons.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return buttons;
    }

    private void showAddMemberDialog() {
        JTextField idF = new JTextField(5), nameF = new JTextField(10);
        JTextField phoneF = new JTextField(10), emailF = new JTextField(10);
        String[] types = {"Student", "Staff"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Member ID:")); p.add(idF);
        p.add(new JLabel("Name:")); p.add(nameF);
        p.add(new JLabel("Phone:")); p.add(phoneF);
        p.add(new JLabel("Email:")); p.add(emailF);
        p.add(new JLabel("Type:")); p.add(typeBox);

        if (JOptionPane.showConfirmDialog(this, p, "Register Member",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Member m = new Member(
                        Integer.parseInt(idF.getText().trim()),
                        nameF.getText().trim(), phoneF.getText().trim(),
                        emailF.getText().trim(), (String) typeBox.getSelectedItem());
                if (library.registerMember(m)) {
                    refreshMemberTable();
                } else {
                    showError("A member with this ID already exists.");
                }
            } catch (NumberFormatException ex) {
                showError("Invalid number format.");
            }
        }
    }

    private void showUpdateMemberDialog() {
        int row = memberTable.getSelectedRow();
        if (row < 0) { showError("Select a member to update."); return; }
        int memberId = (int) memberTableModel.getValueAt(row, 0);
        Member existing = library.searchMemberById(memberId);
        if (existing == null) { showError("Member not found."); return; }

        JTextField nameF = new JTextField(existing.getName(), 10);
        JTextField phoneF = new JTextField(existing.getPhone(), 10);
        JTextField emailF = new JTextField(existing.getEmail(), 10);
        String[] types = {"Student", "Staff"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setSelectedItem(existing.getMemberType());
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Name:")); p.add(nameF);
        p.add(new JLabel("Phone:")); p.add(phoneF);
        p.add(new JLabel("Email:")); p.add(emailF);
        p.add(new JLabel("Type:")); p.add(typeBox);

        if (JOptionPane.showConfirmDialog(this, p, "Update Member",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Member updated = new Member(memberId,
                    nameF.getText().trim(), phoneF.getText().trim(),
                    emailF.getText().trim(), (String) typeBox.getSelectedItem());
            if (library.updateMember(memberId, updated)) {
                refreshMemberTable();
            } else {
                showError("Update failed.");
            }
        }
    }

    private void removeSelectedMember() {
        int row = memberTable.getSelectedRow();
        if (row < 0) { showError("Select a member to remove."); return; }
        int memberId = (int) memberTableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Remove member " + memberId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (library.removeMember(memberId)) {
                refreshMemberTable();
            } else {
                showError("Cannot remove. Not found or has active borrows.");
            }
        }
    }

    private void showSearchMemberDialog() {
        String query = JOptionPane.showInputDialog(this, "Search members by name:");
        if (query == null || query.trim().isEmpty()) return;
        ArrayList<Member> results = library.searchMembersByName(query.trim());
        populateMemberTable(results);
        if (results.isEmpty()) showError("No members found.");
    }

    // ==================== LENDING TAB ====================

    private JPanel createLendingPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        transactionTableModel = new DefaultTableModel(
                new String[]{"TxID", "BookID", "MemberID", "Borrowed", "Due", "Returned", "Fine (RM)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        transactionTable = new JTable(transactionTableModel);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleTable(transactionTable, new int[]{50, 70, 80, 100, 100, 100, 80});
        panel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        panel.add(createLendingButtonPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createLendingButtonPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton borrow = createPrimaryButton("Borrow");
        JButton ret = new JButton("Return");
        JButton renew = new JButton("Renew");
        JButton undo = new JButton("Undo Last Borrow");
        JButton overdue = new JButton("Show Overdue");
        JButton history = new JButton("Member History");
        JButton refresh = new JButton("Refresh");

        borrow.addActionListener(e -> borrowBook());
        ret.addActionListener(e -> returnBook());
        renew.addActionListener(e -> renewBook());
        undo.addActionListener(e -> undoBorrow());
        overdue.addActionListener(e -> showOverdueBooks());
        history.addActionListener(e -> showMemberHistory());
        refresh.addActionListener(e -> refreshTransactionTable());

        buttons.add(borrow);
        buttons.add(ret);
        buttons.add(renew);
        buttons.add(undo);
        buttons.add(overdue);
        buttons.add(history);
        buttons.add(refresh);
        buttons.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return buttons;
    }

    private void borrowBook() {
        JTextField bookF = new JTextField(5), memberF = new JTextField(5);
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Book ID:")); p.add(bookF);
        p.add(new JLabel("Member ID:")); p.add(memberF);

        if (JOptionPane.showConfirmDialog(this, p, "Borrow Book",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int bookId = Integer.parseInt(bookF.getText().trim());
                int memberId = Integer.parseInt(memberF.getText().trim());
                if (library.borrowBook(bookId, memberId)) {
                    refreshAllTables();
                    showMessage("Book borrowed successfully. Due in 14 days.");
                } else {
                    showError("Borrow failed. Check availability and member status.");
                }
            } catch (NumberFormatException ex) {
                showError("Invalid number format.");
            }
        }
    }

    private void returnBook() {
        int row = transactionTable.getSelectedRow();
        if (row < 0) { showError("Select an active transaction to return."); return; }
        int bookId = (int) transactionTableModel.getValueAt(row, 1);
        double fine = library.calculateFine(bookId);
        if (library.returnBook(bookId)) {
            refreshAllTables();
            if (fine > 0) {
                showMessage(String.format("Book returned. Overdue fine: RM %.2f", fine));
            } else {
                showMessage("Book returned successfully.");
            }
        } else {
            showError("Return failed.");
        }
    }

    private void renewBook() {
        int row = transactionTable.getSelectedRow();
        if (row < 0) { showError("Select an active transaction to renew."); return; }
        int bookId = (int) transactionTableModel.getValueAt(row, 1);
        if (library.renewBook(bookId)) {
            refreshTransactionTable();
            showMessage("Book renewed. Due date extended by 14 days.");
        } else {
            showError("Renewal failed.");
        }
    }

    private void undoBorrow() {
        String input = JOptionPane.showInputDialog(this, "Enter Member ID:");
        if (input == null) return;
        try {
            int memberId = Integer.parseInt(input.trim());
            Transaction last = library.peekLastBorrow(memberId);
            if (last == null) {
                showError("No borrow to undo for this member.");
                return;
            }
            if (library.undoLastBorrow(memberId)) {
                refreshAllTables();
                showMessage("Last borrow undone for member " + memberId);
            } else {
                showError("Undo failed.");
            }
        } catch (NumberFormatException ex) {
            showError("Invalid number format.");
        }
    }

    private void showOverdueBooks() {
        ArrayList<Transaction> overdue = library.getOverdueBooks();
        populateTransactionTable(overdue);
        if (overdue.isEmpty()) showMessage("No overdue books.");
    }

    private void showMemberHistory() {
        String input = JOptionPane.showInputDialog(this, "Enter Member ID:");
        if (input == null) return;
        try {
            int memberId = Integer.parseInt(input.trim());
            ArrayList<Transaction> history = library.getMemberBorrowHistory(memberId);
            populateTransactionTable(history);
            if (history.isEmpty()) showMessage("No history for this member.");
        } catch (NumberFormatException ex) {
            showError("Invalid number format.");
        }
    }

    // ==================== TABLE REFRESH ====================

    private void refreshAllTables() {
        refreshBookTable();
        refreshMemberTable();
        refreshTransactionTable();
        updateStats();
    }

    private void refreshBookTable() {
        populateBookTable(library.getAllBooks());
    }

    private void refreshMemberTable() {
        populateMemberTable(library.getAllMembers());
    }

    private void refreshTransactionTable() {
        populateTransactionTable(library.getAllActiveTransactions());
    }

    private void populateBookTable(ArrayList<Book> books) {
        bookTableModel.setRowCount(0);
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            bookTableModel.addRow(new Object[]{
                    b.getBookId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getPublisher(), b.getYear(), b.getCategory(),
                    b.isAvailable() ? "Yes" : "No"
            });
        }
    }

    private void populateMemberTable(ArrayList<Member> members) {
        memberTableModel.setRowCount(0);
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            memberTableModel.addRow(new Object[]{
                    m.getMemberId(), m.getName(), m.getPhone(), m.getEmail(),
                    m.getMemberType(), m.isActive() ? "Yes" : "No"
            });
        }
    }

    private void populateTransactionTable(ArrayList<Transaction> transactions) {
        transactionTableModel.setRowCount(0);
        for (int i = 0; i < transactions.size(); i++) {
            Transaction tx = transactions.get(i);
            transactionTableModel.addRow(new Object[]{
                    tx.getTransactionId(), tx.getBookId(), tx.getMemberId(),
                    tx.getBorrowDate().toString(), tx.getDueDate().toString(),
                    tx.getReturnDate() != null ? tx.getReturnDate().toString() : "—",
                    String.format("%.2f", tx.getFine())
            });
        }
    }

    // ==================== HELPERS ====================

    private void updateStats() {
        if (booksCountLabel != null) {
            booksCountLabel.setText("Books: " + library.getTotalBookCount());
        }
        if (loansCountLabel != null) {
            int active = library.getAllActiveTransactions().size();
            loansCountLabel.setText("Active Loans: " + active);
        }
        if (overdueCountLabel != null) {
            int overdue = library.getOverdueBooks().size();
            overdueCountLabel.setText("Overdue: " + overdue);
            if (overdue > 0) {
                overdueCountLabel.setForeground(new Color(255, 200, 200));
            } else {
                overdueCountLabel.setForeground(Color.WHITE);
            }
        }
    }

    private void styleTable(JTable table, int[] widths) {
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFont(table.getFont().deriveFont(13f));
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD, 13f));
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(74, 111, 165));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        return btn;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        FlatIntelliJLaf.setup();
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
