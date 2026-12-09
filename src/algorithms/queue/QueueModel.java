package algorithms.queue;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a Queue data structure (FIFO: First-In-First-Out).
 * Encapsulates elements and provides safety checks for enqueue, dequeue, and peek.
 */
public class QueueModel {
    private final List<Integer> elements;
    private final int capacity;

    /**
     * Constructs a Queue model with a specified maximum size.
     *
     * @param capacity The maximum elements the queue can hold.
     */
    public QueueModel(int capacity) {
        this.capacity = capacity;
        this.elements = new ArrayList<>();
    }

    /**
     * Inserts an item at the rear of the queue (Enqueue).
     *
     * @param value The value to enqueue.
     * @return True if successful, false if queue is full.
     */
    public synchronized boolean enqueue(int value) {
        if (elements.size() >= capacity) {
            return false;
        }
        elements.add(value);
        return true;
    }

    /**
     * Removes and returns the item at the front of the queue (Dequeue).
     *
     * @return The dequeued value, or null if queue is empty.
     */
    public synchronized Integer dequeue() {
        if (elements.isEmpty()) {
            return null;
        }
        return elements.remove(0);
    }

    /**
     * Returns the front element without removing it.
     *
     * @return The front value, or null if empty.
     */
    public synchronized Integer peek() {
        if (elements.isEmpty()) {
            return null;
        }
        return elements.get(0);
    }

    public synchronized void clear() {
        elements.clear();
    }

    public synchronized int size() {
        return elements.size();
    }

    public synchronized boolean isEmpty() {
        return elements.isEmpty();
    }

    public synchronized boolean isFull() {
        return elements.size() >= capacity;
    }

    /**
     * Returns a copy of the elements currently in the queue (from front to rear).
     *
     * @return List of integers.
     */
    public synchronized List<Integer> getElements() {
        return new ArrayList<>(elements);
    }

    public int getCapacity() {
        return capacity;
    }
}
