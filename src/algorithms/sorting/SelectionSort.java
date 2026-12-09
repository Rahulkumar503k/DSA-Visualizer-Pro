package algorithms.sorting;

/**
 * Selection Sort implementation.
 * Divides the array into sorted and unsorted regions, repeatedly finding
 * the minimum element from the unsorted part and placing it at the front.
 */
public class SelectionSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        int n = array.length;
        controller.highlightLine(1);
        controller.step();
        
        for (int i = 0; i < n - 1; i++) {
            controller.highlightLine(2);
            controller.step();
            
            int minIdx = i;
            controller.highlightLine(3);
            controller.setStatus("New pass: Assumed minimum at index " + i);
            controller.highlightPivot(minIdx);
            controller.step();

            for (int j = i + 1; j < n; j++) {
                controller.highlightLine(4);
                controller.setStatus("Comparing index " + j + " with minimum at index " + minIdx);
                controller.highlightCompare(j, minIdx);
                controller.incrementComparisons();
                controller.step();

                if (array[j] < array[minIdx]) {
                    controller.highlightLine(5);
                    minIdx = j;
                    controller.highlightLine(6);
                    controller.setStatus("Updated minimum to index " + minIdx + " (Value: " + array[minIdx] + ")");
                    controller.clearHighlights();
                    controller.highlightPivot(minIdx);
                    controller.step();
                }
            }

            controller.highlightLine(9);
            controller.step();
            if (minIdx != i) {
                controller.setStatus("Swapping index " + i + " and minimum index " + minIdx);
                controller.highlightSwap(i, minIdx);
                
                int temp = array[i];
                controller.highlightLine(10);
                array[i] = array[minIdx];
                controller.highlightLine(11);
                array[minIdx] = temp;
                controller.highlightLine(12);
                
                controller.incrementSwaps();
                controller.step();
            }

            controller.markSorted(i, true);
            controller.setStatus("Locked sorted position: index " + i);
            controller.clearHighlights();
            controller.step();
        }

        // The final element is sorted by default
        controller.markSorted(n - 1, true);
        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    @Override
    public String getName() {
        return "Selection Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Selection Sort</h3>" +
               "<p>Selection Sort works by repeatedly finding the minimum element from the unsorted portion of the " +
               "array and swapping it with the first element of the unsorted portion.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void selectionSort(int[] arr) {\n" +
               "    int n = arr.length;\n" +
               "    for (int i = 0; i < n - 1; i++) {\n" +
               "        int minIdx = i;\n" +
               "        for (int j = i + 1; j < n; j++) {\n" +
               "            if (arr[j] < arr[minIdx]) {\n" +
               "                minIdx = j;\n" +
               "            }\n" +
               "        }\n" +
               "        if (minIdx != i) {\n" +
               "            int temp = arr[i];\n" +
               "            arr[i] = arr[minIdx];\n" +
               "            arr[minIdx] = temp;\n" +
               "        }\n" +
               "    }\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure selectionSort(list : array of items)\n" +
               "   n = list.count\n" +
               "   for i = 0 to n-1\n" +
               "      minIdx = i\n" +
               "      for j = i+1 to n\n" +
               "         if list[j] < list[minIdx]\n" +
               "            minIdx = j\n" +
               "      if minIdx != i\n" +
               "         swap(list[i], list[minIdx])\n" +
               "end procedure";
    }

    @Override
    public String getDifficulty() {
        return "Easy";
    }

    @Override
    public String getBestTime() {
        return "O(n²)";
    }

    @Override
    public String getAverageTime() {
        return "O(n²)";
    }

    @Override
    public String getWorstTime() {
        return "O(n²)";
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
