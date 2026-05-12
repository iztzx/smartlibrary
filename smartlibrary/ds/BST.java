package smartlibrary.ds;

import java.util.function.ToIntFunction;

public class BST<T> {
    private BSTNode<T> root;
    private int size;
    private final ToIntFunction<T> keyExtractor;

    public BST(ToIntFunction<T> keyExtractor) {
        this.keyExtractor = keyExtractor;
    }

    private int keyOf(T item) {
        return keyExtractor.applyAsInt(item);
    }

    public boolean insert(T item) {
        if (root == null) {
            root = new BSTNode<>(item);
            size++;
            return true;
        }
        return insertRecursive(root, item);
    }

    private boolean insertRecursive(BSTNode<T> node, T item) {
        int nodeKey = keyOf(node.getItem());
        int itemKey = keyOf(item);
        if (itemKey == nodeKey) return false;
        if (itemKey < nodeKey) {
            if (node.getLeft() == null) {
                node.setLeft(new BSTNode<>(item));
                size++;
                return true;
            }
            return insertRecursive(node.getLeft(), item);
        }
        if (node.getRight() == null) {
            node.setRight(new BSTNode<>(item));
            size++;
            return true;
        }
        return insertRecursive(node.getRight(), item);
    }

    public T search(int key) {
        return searchRecursive(root, key);
    }

    private T searchRecursive(BSTNode<T> node, int key) {
        if (node == null) return null;
        int nodeKey = keyOf(node.getItem());
        if (key == nodeKey) return node.getItem();
        if (key < nodeKey) return searchRecursive(node.getLeft(), key);
        return searchRecursive(node.getRight(), key);
    }

    public T remove(int key) {
        T target = search(key);
        if (target == null) return null;
        root = removeRecursive(root, key);
        size--;
        return target;
    }

    private BSTNode<T> removeRecursive(BSTNode<T> node, int key) {
        if (node == null) return null;
        int nodeKey = keyOf(node.getItem());
        if (key < nodeKey) {
            node.setLeft(removeRecursive(node.getLeft(), key));
            return node;
        }
        if (key > nodeKey) {
            node.setRight(removeRecursive(node.getRight(), key));
            return node;
        }
        if (node.getLeft() == null) return node.getRight();
        if (node.getRight() == null) return node.getLeft();
        BSTNode<T> successor = findMin(node.getRight());
        BSTNode<T> merged = new BSTNode<>(successor.getItem());
        merged.setLeft(node.getLeft());
        merged.setRight(removeRecursive(node.getRight(), keyOf(successor.getItem())));
        return merged;
    }

    private BSTNode<T> findMin(BSTNode<T> node) {
        BSTNode<T> current = node;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }

    public ArrayList<T> inOrderTraversal() {
        ArrayList<T> result = new ArrayList<>();
        inOrderRecursive(root, result);
        return result;
    }

    private void inOrderRecursive(BSTNode<T> node, ArrayList<T> result) {
        if (node == null) return;
        inOrderRecursive(node.getLeft(), result);
        result.add(node.getItem());
        inOrderRecursive(node.getRight(), result);
    }

    public void filterToList(java.util.function.Predicate<T> predicate, ArrayList<T> results) {
        filterRecursive(root, predicate, results);
    }

    private void filterRecursive(BSTNode<T> node, java.util.function.Predicate<T> predicate,
                                  ArrayList<T> results) {
        if (node == null) return;
        filterRecursive(node.getLeft(), predicate, results);
        if (predicate.test(node.getItem())) {
            results.add(node.getItem());
        }
        filterRecursive(node.getRight(), predicate, results);
    }

    public int countIf(java.util.function.Predicate<T> predicate) {
        return countIfRecursive(root, predicate);
    }

    private int countIfRecursive(BSTNode<T> node, java.util.function.Predicate<T> predicate) {
        if (node == null) return 0;
        int count = countIfRecursive(node.getLeft(), predicate)
                  + countIfRecursive(node.getRight(), predicate);
        if (predicate.test(node.getItem())) count++;
        return count;
    }

    public boolean isEmpty() { return root == null; }
    public int size() { return size; }
}
