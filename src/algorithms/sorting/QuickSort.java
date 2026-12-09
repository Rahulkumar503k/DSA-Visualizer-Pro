package algorithms.sorting;

/**
 * Quick Sort implementation.
 * Divides the array into smaller partitions, choosing a pivot to reorder
 * smaller values to its left and larger values to its right, recursively sorting partitions.
 */
public class QuickSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        quickSort(array, 0, array.length - 1, controller);
        
        // Mark remaining elements as sorted at the end
        for (int i = 0; i < array.length; i++) {
            controller.markSorted(i, true);
        }
        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    private void quickSort(int[] array, int low, int high, SortVisualizerController controller) throws InterruptedException {
        controller.highlightLine(1);
        controller.step();
        
        if (low < high) {
            int pi = partition(array, low, high, controller);
            controller.highlightLine(3);
            controller.step();

            // Recurse left
            controller.highlightLine(4);
            controller.step();
            quickSort(array, low, pi - 1, controller);
            
            // Recurse right
            controller.highlightLine(5);
            controller.step();
            quickSort(array, pi + 1, high, controller);
        } else if (low >= 0 && low < array.length) {
            // A single element is sorted by default
            controller.markSorted(low, true);
        }
    }

    private int partition(int[] array, int low, int high, SortVisualizerController controller) throws InterruptedException {
        controller.highlightLine(9);
        controller.step();
        
        int pivot = array[high];
        controller.highlightLine(10);
        controller.setStatus("Selected pivot: " + pivot + " at index " + high);
        controller.highlightPivot(high);
        controller.step();

        int i = (low - 1);
        controller.highlightLine(11);
        controller.step();
        
        for (int j = low; j < high; j++) {
            controller.highlightLine(12);
            controller.setStatus("Comparing index " + j + " (Value: " + array[j] + ") with pivot " + pivot);
            controller.highlightCompare(j, high);
            controller.incrementComparisons();
            controller.step();

            if (array[j] < pivot) {
                controller.highlightLine(13);
                i++;
                controller.highlightLine(14);
                controller.setStatus("Value " + array[j] + " < pivot " + pivot + ". Swapping into left partition.");
                controller.highlightSwap(i, j);
                
                int temp = array[i];
                controller.highlightLine(15);
                array[i] = array[j];
                controller.highlightLine(16);
                array[j] = temp;
                controller.highlightLine(17);
                
                controller.incrementSwaps();
                controller.step();
            }
        }

        // Swap the pivot element to its correct location
        controller.setStatus("Swapping pivot at index " + high + " to its final sorted offset " + (i + 1));
        controller.highlightSwap(i + 1, high);
        
        int temp = array[i + 1];
        controller.highlightLine(20);
        array[i + 1] = array[high];
        controller.highlightLine(21);
        array[high] = temp;
        controller.highlightLine(22);
        
        controller.incrementSwaps();
        controller.step();

        // The pivot element is now locked in its final sorted position
        controller.markSorted(i + 1, true);
        controller.clearHighlights();
        controller.step();

        controller.highlightLine(24);
        controller.step();
        return i + 1;
    }

    @Override
    public String getName() {
        return "Quick Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Quick Sort</h3>" +
               "<p>Quick Sort is an efficient, comparison-based, in-place divide-and-conquer algorithm. " +
               "It works by selecting a 'pivot' element and partitioning the other elements into two sub-arrays.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void quickSort(int[] arr, int low, int high) {\n" +
               "    if (low < high) {\n" +
               "        int pi = partition(arr, low, high);\n" +
               "        quickSort(arr, low, pi - 1);\n" +
               "        quickSort(arr, pi + 1, high);\n" +
               "    }\n" +
               "}\n" +
               "\n" +
               "int partition(int[] arr, int low, int high) {\n" +
               "    int pivot = arr[high];\n" +
               "    int i = (low - 1);\n" +
               "    for (int j = low; j < high; j++) {\n" +
               "        if (arr[j] < pivot) {\n" +
               "            i++;\n" +
               "            int temp = arr[i];\n" +
               "            arr[i] = arr[j];\n" +
               "            arr[j] = temp;\n" +
               "        }\n" +
               "    }\n" +
               "    int temp = arr[i + 1];\n" +
               "    arr[i + 1] = arr[high];\n" +
               "    arr[high] = temp;\n" +
               "    return i + 1;\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure quickSort(A : list, low : index, high : index)\n" +
               "   if low < high\n" +
               "      pi = partition(A, low, high)\n" +
               "      quickSort(A, low, pi - 1)\n" +
               "      quickSort(A, pi + 1, high)\n" +
               "end procedure";
    }

    @Override
    public String getDifficulty() {
        return "Medium";
    }

    @Override
    public String getBestTime() {
        return "O(n log n)";
    }

    @Override
    public String getAverageTime() {
        return "O(n log n)";
    }

    @Override
    public String getWorstTime() {
        return "O(n²)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(log n)";
    }

    @Override
    public String getStability() {
        return "Unstable";
    }

    @Override
    public String getInPlace() {
        return "Yes";
    }
}
