package algorithms.stack;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing a Stack data structure (LIFO: Last-In-First-Out).
 * Encapsulates elements and provides safety checks for push, pop, and peek.
 */
public class StackModel {
    private final List<Integer> elements;
    private final int capacity;

    /**
     * Constructs a Stack model with a specified maximum size.
     *
     * @param capacity The maximum elements the stack can hold.
     */
    public StackModel(int capacity) {
        this.capacity = capacity;
        this.elements = new ArrayList<>();
    }

    /**
     * Pushes an item onto the top of the stack.
     *
     * @param value The value to push.
     * @return True if successful, false if stack overflow.
     */
    public synchronized boolean push(int value) {
        if (elements.size() >= capacity) {
            return false;
        }
        elements.add(value);
        return true;
    }

    /**
     * Removes and returns the top element of the stack.
     *
     * @return The popped value, or null if stack underflow.
     */
    public synchronized Integer pop() {
        if (elements.isEmpty()) {
            return null;
        }
        return elements.remove(elements.size() - 1);
    }

    /**
     * Returns the top element of the stack without removing it.
     *
     * @return The top value, or null if empty.
     */
    public synchronized Integer peek() {
        if (elements.isEmpty()) {
            return null;
        }
        return elements.get(elements.size() - 1);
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
     * Returns a copy of the elements currently in the stack (from bottom to top).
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
