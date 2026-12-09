package algorithms.linkedlist;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a Singly Linked List node and operations.
 */
public class LinkedListModel {

    public static class Node {
        public int value;
        public Node next;
        
        public Node(int value) {
            this.value = value;
            this.next = null;
        }
    }

    private Node head = null;

    public synchronized Node getHead() {
        return head;
    }

    public synchronized void setHead(Node head) {
        this.head = head;
    }

    public synchronized void clear() {
        head = null;
    }

    /**
     * Helper to return all values in sequence.
     */
    public synchronized List<Integer> getValues() {
        List<Integer> values = new ArrayList<>();
        Node curr = head;
        while (curr != null) {
            values.add(curr.value);
            curr = curr.next;
        }
        return values;
    }

    public synchronized int size() {
        int count = 0;
        Node curr = head;
        while (curr != null) {
            count++;
            curr = curr.next;
        }
        return count;
    }
}
