package algorithms.array;

import java.util.Arrays;

/**
 * Model encapsulating the state of a fixed-capacity array.
 */
public class ArrayModel {
    private final int[] elements;
    private int size;
    private final int capacity;

    public ArrayModel(int capacity) {
        this.capacity = capacity;
        this.elements = new int[capacity];
        this.size = 0;
    }

    public synchronized int getCapacity() {
        return capacity;
    }

    public synchronized int getSize() {
        return size;
    }

    public synchronized void setSize(int size) {
        if (size >= 0 && size <= capacity) {
            this.size = size;
        }
    }

    public synchronized int get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds.");
        }
        return elements[index];
    }

    public synchronized void set(int index, int value) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds.");
        }
        elements[index] = value;
    }

    public synchronized void rawSet(int index, int value) {
        if (index < 0 || index >= capacity) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds.");
        }
        elements[index] = value;
    }

    public synchronized int rawGet(int index) {
        if (index < 0 || index >= capacity) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds.");
        }
        return elements[index];
    }

    public synchronized int[] getElementsCopy() {
        return Arrays.copyOf(elements, size);
    }

    public synchronized int[] getRawElementsCopy() {
        return Arrays.copyOf(elements, capacity);
    }

    public synchronized void clear() {
        Arrays.fill(elements, 0);
        size = 0;
    }
}
