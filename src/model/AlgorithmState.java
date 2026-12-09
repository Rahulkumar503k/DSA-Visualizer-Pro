package model;

/**
 * Base Model representing the execution state and metrics of a running algorithm.
 * Encapsulates benchmarks like comparisons, swaps, time elapsed, and current execution text.
 */
public class AlgorithmState {
    
    private volatile int comparisons = 0;
    private volatile int swaps = 0;
    private volatile int operations = 0;
    
    private volatile long startTime = 0;
    private volatile long totalPausedTime = 0;
    private volatile long pauseStart = 0;
    private volatile long elapsedTimeMs = 0;
    
    private volatile String statusMessage = "Ready";

    /**
     * Resets all performance metrics and logs to their default state.
     */
    public synchronized void reset() {
        comparisons = 0;
        swaps = 0;
        operations = 0;
        startTime = 0;
        totalPausedTime = 0;
        pauseStart = 0;
        elapsedTimeMs = 0;
        statusMessage = "Ready";
    }

    /**
     * Starts the runtime benchmark timer.
     */
    public synchronized void startTimer() {
        startTime = System.currentTimeMillis();
        totalPausedTime = 0;
        pauseStart = 0;
        elapsedTimeMs = 0;
    }

    /**
     * Temporarily halts the execution timer benchmark.
     */
    public synchronized void pauseTimer() {
        if (pauseStart == 0 && startTime > 0) {
            pauseStart = System.currentTimeMillis();
        }
    }

    /**
     * Resumes the execution timer benchmark.
     */
    public synchronized void resumeTimer() {
        if (pauseStart > 0) {
            totalPausedTime += (System.currentTimeMillis() - pauseStart);
            pauseStart = 0;
        }
    }

    /**
     * Recalculates and updates the elapsed time metric.
     */
    public synchronized void updateTime() {
        if (startTime > 0) {
            long current = System.currentTimeMillis();
            long activePause = (pauseStart > 0) ? (current - pauseStart) : 0;
            elapsedTimeMs = (current - startTime) - (totalPausedTime + activePause);
        }
    }

    // Incrementation Utilities
    public synchronized void incrementComparisons() { comparisons++; }
    public synchronized void incrementSwaps() { swaps++; }
    public synchronized void incrementOperations() { operations++; }

    // Getters and Setters
    public int getComparisons() { return comparisons; }
    public void setComparisons(int comparisons) { this.comparisons = comparisons; }

    public int getSwaps() { return swaps; }
    public void setSwaps(int swaps) { this.swaps = swaps; }

    public int getOperations() { return operations; }
    public void setOperations(int operations) { this.operations = operations; }

    public long getElapsedTimeMs() {
        updateTime();
        return elapsedTimeMs;
    }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
}
