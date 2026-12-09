package algorithms.sorting;

/**
 * Merge Sort implementation.
 * A divide-and-conquer algorithm that recursively splits the array into halves,
 * sorts them, and merges them back together.
 */
public class MergeSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        mergeSort(array, 0, array.length - 1, controller);
        
        // Mark all as sorted at the end
        for (int i = 0; i < array.length; i++) {
            controller.markSorted(i, true);
        }
        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    private void mergeSort(int[] array, int l, int r, SortVisualizerController controller) throws InterruptedException {
        controller.highlightLine(1);
        controller.step();
        
        if (l < r) {
            int m = l + (r - l) / 2;
            controller.highlightLine(3);
            controller.setStatus("Splitting subarray: indices " + l + " to " + r);
            controller.highlightPivot(m);
            controller.step();

            // Recurse left
            controller.highlightLine(4);
            controller.step();
            mergeSort(array, l, m, controller);
            
            // Recurse right
            controller.highlightLine(5);
            controller.step();
            mergeSort(array, m + 1, r, controller);

            // Merge
            controller.highlightLine(6);
            controller.step();
            merge(array, l, m, r, controller);
        }
    }

    private void merge(int[] array, int l, int m, int r, SortVisualizerController controller) throws InterruptedException {
        controller.highlightLine(10);
        controller.step();
        
        int n1 = m - l + 1;
        int n2 = r - m;

        int[] L = new int[n1];
        int[] R = new int[n2];

        // Copy data to temp arrays
        for (int i = 0; i < n1; ++i) L[i] = array[l + i];
        for (int j = 0; j < n2; ++j) R[j] = array[m + 1 + j];

        int i = 0, j = 0;
        int k = l;

        controller.setStatus("Merging subsegment from index " + l + " to " + r);
        controller.clearHighlights();

        while (i < n1 && j < n2) {
            controller.highlightLine(16);
            controller.highlightCompare(l + i, m + 1 + j);
            controller.incrementComparisons();
            controller.step();

            if (L[i] <= R[j]) {
                controller.highlightLine(17);
                array[k] = L[i];
                controller.highlightSwap(k, l + i);
                controller.incrementSwaps();
                controller.step();
                i++;
            } else {
                controller.highlightLine(19);
                array[k] = R[j];
                controller.highlightSwap(k, m + 1 + j);
                controller.incrementSwaps();
                controller.step();
                j++;
            }
            k++;
        }

        // Copy remaining elements of L[] if any
        while (i < n1) {
            controller.highlightLine(23);
            array[k] = L[i];
            controller.highlightSwap(k, l + i);
            controller.incrementSwaps();
            controller.step();
            i++;
            k++;
        }

        // Copy remaining elements of R[] if any
        while (j < n2) {
            controller.highlightLine(27);
            array[k] = R[j];
            controller.highlightSwap(k, m + 1 + j);
            controller.incrementSwaps();
            controller.step();
            j++;
            k++;
        }

        controller.clearHighlights();
    }

    @Override
    public String getName() {
        return "Merge Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Merge Sort</h3>" +
               "<p>Merge Sort is an O(n log n) comparison-based sorting algorithm. It is stable and follows the " +
               "divide-and-conquer paradigm.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void mergeSort(int[] arr, int l, int r) {\n" +
               "    if (l < r) {\n" +
               "        int m = l + (r - l) / 2;\n" +
               "        mergeSort(arr, l, m);\n" +
               "        mergeSort(arr, m + 1, r);\n" +
               "        merge(arr, l, m, r);\n" +
               "    }\n" +
               "}\n" +
               "\n" +
               "public void merge(int[] arr, int l, int m, int r) {\n" +
               "    int n1 = m - l + 1;\n" +
               "    int n2 = r - m;\n" +
               "    int[] L = new int[n1];\n" +
               "    int[] R = new int[n2];\n" +
               "    // copy subsegment...\n" +
               "    int i = 0, j = 0, k = l;\n" +
               "    while (i < n1 && j < n2) {\n" +
               "        if (L[i] <= R[j]) {\n" +
               "            arr[k] = L[i++];\n" +
               "        } else {\n" +
               "            arr[k] = R[j++];\n" +
               "        }\n" +
               "        k++;\n" +
               "    }\n" +
               "    while (i < n1) arr[k++] = L[i++];\n" +
               "    while (j < n2) arr[k++] = R[j++];\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure mergeSort(A : list, l : index, r : index)\n" +
               "   if l < r\n" +
               "      m = l + (r-l)/2\n" +
               "      mergeSort(A, l, m)\n" +
               "      mergeSort(A, m+1, r)\n" +
               "      merge(A, l, m, r)\n" +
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
        return "O(n log n)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(n)";
    }

    @Override
    public String getStability() {
        return "Stable";
    }

    @Override
    public String getInPlace() {
        return "No";
    }
}
