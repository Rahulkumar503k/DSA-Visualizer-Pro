package algorithms.searching;

/**
 * Interface that all searching algorithm implementations must fulfill.
 */
public interface SearchAlgorithm {

    /**
     * Executes the search algorithm step-by-step to find the target.
     *
     * @param array      The array of integers (potentially sorted or unsorted).
     * @param target     The integer value to search for.
     * @param controller The visualization controller callback interface.
     * @return The index where the target was found, or -1 if not found.
     * @throws InterruptedException if the animation thread is halted/interrupted.
     */
    int search(int[] array, int target, SearchVisualizerController controller) throws InterruptedException;

    /**
     * Gets the human-readable name of the searching algorithm.
     *
     * @return The algorithm name.
     */
    String getName();

    /**
     * Returns an HTML explanation of how the algorithm operates.
     *
     * @return HTML string details.
     */
    String getExplanationHtml();

    /**
     * Returns an HTML summary of time/space complexity profiles.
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
