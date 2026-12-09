package algorithms.searching;

/**
 * Controller interface allowing searching algorithms to notify the UI
 * of events like element comparisons, search window reductions, and successful matches.
 */
public interface SearchVisualizerController {

    /**
     * Highlights an index currently being compared against the target key.
     *
     * @param index The array index.
     */
    void highlightCompare(int index);

    /**
     * Highlights the active search window/range.
     * Elements outside this range will be visually dimmed.
     *
     * @param low  Lower bound of search window.
     * @param high Upper bound of search window.
     */
    void highlightSearchRange(int low, int high);

    /**
     * Highlights the index where a successful target match is found.
     *
     * @param index Found element index.
     */
    void highlightSuccess(int index);

    /**
     * Resets all visual highlights.
     */
    void clearHighlights();

    /**
     * Triggers pause checks and speed delay on the animator thread.
     *
     * @throws InterruptedException if the animation thread is stopped/interrupted.
     */
    void step() throws InterruptedException;

    /**
     * Increments the comparison count.
     */
    void incrementComparisons();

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
