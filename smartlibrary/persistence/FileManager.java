package smartlibrary.persistence;

import smartlibrary.ds.ArrayList;
import smartlibrary.ds.BST;
import smartlibrary.ds.LendingQueue;
import smartlibrary.entity.Book;
import smartlibrary.entity.Member;
import smartlibrary.entity.Transaction;

import java.io.*;
import java.time.LocalDate;

public class FileManager {

    private static ArrayList<String[]> readLines(String filename) {
        ArrayList<String[]> rows = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return rows;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                line = line.trim();
                if (line.isEmpty()) continue;
                rows.add(line.split("\\|"));
            }
        } catch (IOException e) {
            System.out.println("Error reading " + filename + ": " + e.getMessage());
        }
        return rows;
    }

    public static void loadBooks(BST<Book> catalogue, String filename) {
        ArrayList<String[]> rows = readLines(filename);
        for (int i = 0; i < rows.size(); i++) {
            String[] p = rows.get(i);
            if (p.length < 8) continue;
            catalogue.insert(new Book(
                    Integer.parseInt(p[0].trim()), p[1].trim(), p[2].trim(),
                    p[3].trim(), p[4].trim(), Integer.parseInt(p[5].trim()),
                    p[6].trim(), Boolean.parseBoolean(p[7].trim())));
        }
    }

    public static void loadMembers(BST<Member> members, String filename) {
        ArrayList<String[]> rows = readLines(filename);
        for (int i = 0; i < rows.size(); i++) {
            String[] p = rows.get(i);
            if (p.length < 6) continue;
            members.insert(new Member(
                    Integer.parseInt(p[0].trim()), p[1].trim(), p[2].trim(),
                    p[3].trim(), p[4].trim(), Boolean.parseBoolean(p[5].trim())));
        }
    }

    public static void loadTransactions(LendingQueue queue, String filename) {
        ArrayList<String[]> rows = readLines(filename);
        for (int i = 0; i < rows.size(); i++) {
            String[] p = rows.get(i);
            if (p.length < 7) continue;
            LocalDate borrow = LocalDate.parse(p[3].trim());
            LocalDate due = LocalDate.parse(p[4].trim());
            LocalDate returned = p[5].trim().equals("null") ? null : LocalDate.parse(p[5].trim());
            double fine = Double.parseDouble(p[6].trim());
            queue.enqueue(new Transaction(
                    Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()),
                    Integer.parseInt(p[2].trim()), borrow, due, returned, fine));
        }
    }

    public static void saveBooks(BST<Book> catalogue, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("bookId|isbn|title|author|publisher|year|category|available");
            ArrayList<Book> books = catalogue.inOrderTraversal();
            for (int i = 0; i < books.size(); i++) {
                Book b = books.get(i);
                pw.println(b.getBookId() + "|" + b.getIsbn() + "|" + b.getTitle()
                        + "|" + b.getAuthor() + "|" + b.getPublisher()
                        + "|" + b.getYear() + "|" + b.getCategory()
                        + "|" + b.isAvailable());
            }
        } catch (IOException e) {
            System.out.println("Error saving books: " + e.getMessage());
        }
    }

    public static void saveMembers(BST<Member> members, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("memberId|name|phone|email|memberType|active");
            ArrayList<Member> list = members.inOrderTraversal();
            for (int i = 0; i < list.size(); i++) {
                Member m = list.get(i);
                pw.println(m.getMemberId() + "|" + m.getName() + "|" + m.getPhone()
                        + "|" + m.getEmail() + "|" + m.getMemberType()
                        + "|" + m.isActive());
            }
        } catch (IOException e) {
            System.out.println("Error saving members: " + e.getMessage());
        }
    }

    public static void saveTransactions(LendingQueue queue, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("transactionId|bookId|memberId|borrowDate|dueDate|returnDate|fine");
            ArrayList<Transaction> list = queue.getAll();
            for (int i = 0; i < list.size(); i++) {
                Transaction tx = list.get(i);
                pw.println(tx.getTransactionId() + "|" + tx.getBookId()
                        + "|" + tx.getMemberId() + "|" + tx.getBorrowDate()
                        + "|" + tx.getDueDate()
                        + "|" + (tx.getReturnDate() != null ? tx.getReturnDate() : "null")
                        + "|" + tx.getFine());
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }
}
