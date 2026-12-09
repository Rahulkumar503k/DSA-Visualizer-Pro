package algorithms.sorting;

/**
 * Heap Sort implementation.
 * Visualizes the array as a binary tree heap, builds a max heap, and extracts
 * the root (largest element) repeatedly to place it in its sorted position.
 */
public class HeapSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        int n = array.length;
        controller.highlightLine(1);
        controller.step();

        // Build Max Heap
        controller.setStatus("Phase 1: Building Max Heap from the array");
        for (int i = n / 2 - 1; i >= 0; i--) {
            controller.highlightLine(3);
            controller.step();
            heapify(array, n, i, controller);
        }

        // Extract elements from heap one by one
        controller.setStatus("Phase 2: Extracting root (maximum value) and restoring Max Heap");
        for (int i = n - 1; i > 0; i--) {
            controller.highlightLine(5);
            controller.setStatus("Swapping max root index 0 with boundary index " + i);
            controller.highlightSwap(0, i);
            
            // Move current root to end
            int temp = array[0];
            controller.highlightLine(6);
            array[0] = array[i];
            controller.highlightLine(7);
            array[i] = temp;
            controller.highlightLine(8);
            
            controller.incrementSwaps();
            controller.step();

            // The element moved to the end is now sorted
            controller.markSorted(i, true);
            controller.clearHighlights();
            controller.step();

            // Heapify root element
            controller.highlightLine(9);
            controller.step();
            heapify(array, i, 0, controller);
        }

        // Index 0 is sorted at the end
        controller.markSorted(0, true);
        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    private void heapify(int[] array, int n, int i, SortVisualizerController controller) throws InterruptedException {
        controller.highlightLine(13);
        controller.step();
        
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        controller.highlightPivot(i);

        // Compare left child
        if (l < n) {
            controller.highlightLine(15);
            controller.setStatus("Comparing root index " + largest + " with left child index " + l);
            controller.highlightCompare(largest, l);
            controller.incrementComparisons();
            controller.step();
            if (array[l] > array[largest]) {
                controller.highlightLine(16);
                largest = l;
                controller.step();
            }
        }

        // Compare right child
        if (r < n) {
            controller.highlightLine(18);
            controller.setStatus("Comparing current max index " + largest + " with right child index " + r);
            controller.highlightCompare(largest, r);
            controller.incrementComparisons();
            controller.step();
            if (array[r] > array[largest]) {
                controller.highlightLine(19);
                largest = r;
                controller.step();
            }
        }

        // If largest is not root
        if (largest != i) {
            controller.highlightLine(21);
            controller.setStatus("Max found at index " + largest + ". Swapping with index " + i);
            controller.highlightSwap(i, largest);
            
            int swap = array[i];
            controller.highlightLine(22);
            array[i] = array[largest];
            controller.highlightLine(23);
            array[largest] = swap;
            controller.highlightLine(24);
            
            controller.incrementSwaps();
            controller.step();

            controller.clearHighlights();

            // Recursively heapify the affected sub-tree
            controller.highlightLine(25);
            controller.step();
            heapify(array, n, largest, controller);
        }
    }

    @Override
    public String getName() {
        return "Heap Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Heap Sort</h3>" +
               "<p>Heap Sort is a comparison-based sorting algorithm that uses a binary heap data structure to " +
               "sort elements.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void heapSort(int[] arr) {\n" +
               "    int n = arr.length;\n" +
               "    for (int i = n / 2 - 1; i >= 0; i--) {\n" +
               "        heapify(arr, n, i);\n" +
               "    }\n" +
               "    for (int i = n - 1; i > 0; i--) {\n" +
               "        int temp = arr[0];\n" +
               "        arr[0] = arr[i];\n" +
               "        arr[i] = temp;\n" +
               "        heapify(arr, i, 0);\n" +
               "    }\n" +
               "}\n" +
               "\n" +
               "void heapify(int[] arr, int n, int i) {\n" +
               "    int largest = i;\n" +
               "    int l = 2 * i + 1, r = 2 * i + 2;\n" +
               "    if (l < n && arr[l] > arr[largest]) largest = l;\n" +
               "    if (r < n && arr[r] > arr[largest]) largest = r;\n" +
               "    if (largest != i) {\n" +
               "        int swap = arr[i];\n" +
               "        arr[i] = arr[largest];\n" +
               "        arr[largest] = swap;\n" +
               "        heapify(arr, n, largest);\n" +
               "    }\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure heapSort(A : list)\n" +
               "   buildMaxHeap(A)\n" +
               "   for i = A.length-1 down to 1\n" +
               "      swap(A[0], A[i])\n" +
               "      heapify(A, i, 0)\n" +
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
        return "O(1)";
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
