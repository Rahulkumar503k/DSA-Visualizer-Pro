package algorithms.sorting;

/**
 * Controller interface allowing sorting algorithms to notify the UI
 * of events like comparisons, swaps, pivot selections, and sorted marks.
 */
public interface SortVisualizerController {

    /**
     * Highlights two indices being compared.
     *
     * @param i First index.
     * @param j Second index.
     */
    void highlightCompare(int i, int j);

    /**
     * Highlights two indices being swapped.
     *
     * @param i First index.
     * @param j Second index.
     */
    void highlightSwap(int i, int j);

    /**
     * Highlights an index acting as the current pivot.
     *
     * @param pivot Index of the pivot.
     */
    void highlightPivot(int pivot);

    /**
     * Marks a specific array index as final/sorted.
     *
     * @param index    The array index.
     * @param isSorted True to mark as sorted, false to clear.
     */
    void markSorted(int index, boolean isSorted);

    /**
     * Resets all highlighted indices (comparing, swapping, pivots).
     */
    void clearHighlights();

    /**
     * Triggers pause checks and speed delay on the animator thread.
     *
     * @throws InterruptedException if the animation thread is stopped/interrupted.
     */
    void step() throws InterruptedException;

    /**
     * Increments the comparison count in the metrics.
     */
    void incrementComparisons();

    /**
     * Increments the swap count in the metrics.
     */
    void incrementSwaps();

    /**
     * Sets the status explanation message.
     *
     * @param message Text status message.
     */
    void setStatus(String message);

    /**
     * Highlights the current executing line of code.
     *
     * @param line 1-indexed line number in the source file.
     */
    void highlightLine(int line);
}
