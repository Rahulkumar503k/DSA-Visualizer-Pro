package algorithms.sorting;

/**
 * Interface that all sorting algorithm implementations must fulfill.
 */
public interface SortAlgorithm {

    /**
     * Executes the sorting algorithm step-by-step on the target array.
     *
     * @param array      The array of integers to sort.
     * @param controller The visualization controller callback interface.
     * @throws InterruptedException if the animation thread is halted/interrupted.
     */
    void sort(int[] array, SortVisualizerController controller) throws InterruptedException;

    /**
     * Gets the human-readable name of the sorting algorithm.
     *
     * @return The algorithm name.
     */
    String getName();

    /**
     * Returns an HTML explanation of how the algorithm operates.
     * Used to populate the Code Explanation sidebar card.
     *
     * @return HTML string details.
     */
    String getExplanationHtml();

    /**
     * Returns an HTML summary of time/space complexity profiles.
     * Used to populate the Complexity sidebar card.
     *
     * @return HTML complexity details.
     */
    String getComplexityHtml();

    /**
     * Returns the read-only Java source code representing this algorithm.
     */
    String getJavaCode();

    /**
     * Returns the pseudo-code representing this algorithm.
     */
    String getPseudoCode();

    String getDifficulty();
    String getBestTime();
    String getAverageTime();
    String getWorstTime();
    String getSpaceComplexity();
    String getStability();
    String getInPlace();
}
