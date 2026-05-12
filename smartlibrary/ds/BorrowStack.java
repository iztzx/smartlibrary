package smartlibrary.ds;

import smartlibrary.entity.Transaction;

public class BorrowStack {
    private Node<Transaction> top;
    private int size;

    public void push(Transaction tx) {
        Node<Transaction> node = new Node<>(tx);
        node.setNext(top);
        top = node;
        size++;
    }

    public Transaction pop() {
        if (isEmpty()) return null;
        Transaction data = top.getData();
        top = top.getNext();
        size--;
        return data;
    }

    public Transaction peek() {
        return isEmpty() ? null : top.getData();
    }

    public boolean isEmpty() { return top == null; }
    public int size() { return size; }
}
