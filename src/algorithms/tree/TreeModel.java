package algorithms.tree;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a Binary Search Tree (BST) and AVL self-balancing tree.
 */
public class TreeModel {

    public static class Node {
        public int value;
        public int height;
        public Node left;
        public Node right;

        public Node(int value) {
            this.value = value;
            this.height = 1;
            this.left = null;
            this.right = null;
        }
    }

    private Node root = null;

    public synchronized Node getRoot() {
        return root;
    }

    public synchronized void setRoot(Node root) {
        this.root = root;
    }

    public synchronized void clear() {
        root = null;
    }

    // AVL Tree Helper Methods
    public int getHeight(Node n) {
        return n == null ? 0 : n.height;
    }

    public int getBalanceFactor(Node n) {
        return n == null ? 0 : getHeight(n.left) - getHeight(n.right);
    }

    public Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left = T2;

        // Update heights
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;

        return x; // New root
    }

    public Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        // Perform rotation
        y.left = x;
        x.right = T2;

        // Update heights
        x.height = Math.max(getHeight(x.left), getHeight(x.right)) + 1;
        y.height = Math.max(getHeight(y.left), getHeight(y.right)) + 1;

        return y; // New root
    }
}
