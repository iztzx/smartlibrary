package smartlibrary.ds;

import smartlibrary.entity.Transaction;
import java.util.function.Predicate;

public class LendingQueue {
    private Node<Transaction> front;
    private Node<Transaction> rear;
    private int size;

    public void enqueue(Transaction tx) {
        Node<Transaction> node = new Node<>(tx);
        if (isEmpty()) {
            front = node;
            rear = node;
        } else {
            rear.setNext(node);
            rear = node;
        }
        size++;
    }

    public Transaction dequeue() {
        if (isEmpty()) return null;
        Transaction data = front.getData();
        front = front.getNext();
        if (front == null) rear = null;
        size--;
        return data;
    }

    public Transaction peek() {
        return isEmpty() ? null : front.getData();
    }

    public boolean isEmpty() { return front == null; }
    public int size() { return size; }

    public boolean removeByBookId(int bookId) {
        if (isEmpty()) return false;
        if (front.getData().getBookId() == bookId) {
            dequeue();
            return true;
        }
        Node<Transaction> current = front;
        while (current.getNext() != null) {
            if (current.getNext().getData().getBookId() == bookId) {
                if (current.getNext() == rear) rear = current;
                current.setNext(current.getNext().getNext());
                size--;
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    public Transaction findByBookId(int bookId) {
        Node<Transaction> current = front;
        while (current != null) {
            Transaction tx = current.getData();
            if (tx.getBookId() == bookId && tx.isActive()) return tx;
            current = current.getNext();
        }
        return null;
    }

    private ArrayList<Transaction> filterToList(Predicate<Transaction> predicate) {
        ArrayList<Transaction> results = new ArrayList<>();
        Node<Transaction> current = front;
        while (current != null) {
            if (predicate.test(current.getData())) {
                results.add(current.getData());
            }
            current = current.getNext();
        }
        return results;
    }

    public ArrayList<Transaction> findByMemberId(int memberId) {
        return filterToList(tx -> tx.getMemberId() == memberId);
    }

    public ArrayList<Transaction> getActiveTransactions() {
        return filterToList(Transaction::isActive);
    }

    public ArrayList<Transaction> getAll() {
        return filterToList(tx -> true);
    }
}
