package smartlibrary.ds;

public class BSTNode<T> {
    private T item;
    private BSTNode<T> left;
    private BSTNode<T> right;

    public BSTNode(T item) {
        this.item = item;
    }

    public T getItem() { return item; }
    public BSTNode<T> getLeft() { return left; }
    public BSTNode<T> getRight() { return right; }
    public void setLeft(BSTNode<T> left) { this.left = left; }
    public void setRight(BSTNode<T> right) { this.right = right; }
}
