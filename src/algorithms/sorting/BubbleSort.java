package algorithms.sorting;

/**
 * Bubble Sort implementation.
 * Iteratively swaps adjacent elements if they are in the wrong order.
 */
public class BubbleSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        int n = array.length;
        controller.highlightLine(1);
        controller.step();
        
        for (int i = 0; i < n - 1; i++) {
            controller.highlightLine(3);
            controller.step();
            
            boolean swapped = false;
            controller.highlightLine(4);
            controller.step();
            
            for (int j = 0; j < n - i - 1; j++) {
                controller.highlightLine(5);
                controller.setStatus("Comparing index " + j + " and " + (j + 1));
                controller.highlightCompare(j, j + 1);
                controller.incrementComparisons();
                controller.step();

                if (array[j] > array[j + 1]) {
                    controller.highlightLine(6);
                    controller.setStatus("Swapping index " + j + " and " + (j + 1));
                    controller.highlightSwap(j, j + 1);
                    
                    int temp = array[j];
                    controller.highlightLine(7);
                    array[j] = array[j + 1];
                    controller.highlightLine(8);
                    array[j + 1] = temp;
                    controller.highlightLine(9);
                    
                    controller.incrementSwaps();
                    controller.step();
                    
                    swapped = true;
                    controller.highlightLine(10);
                    controller.step();
                }
            }
            
            // The last element of this pass is now sorted
            controller.markSorted(n - i - 1, true);
            controller.setStatus("Locked sorted position: index " + (n - i - 1));
            controller.clearHighlights();
            controller.step();

            controller.highlightLine(13);
            controller.step();
            if (!swapped) {
                break;
            }
        }
        
        // Mark all remaining elements as sorted at completion
        for (int i = 0; i < n; i++) {
            controller.markSorted(i, true);
        }
        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    @Override
    public String getName() {
        return "Bubble Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Bubble Sort</h3>" +
               "<p>Bubble Sort is a simple comparison-based sorting algorithm. It repeatedly steps through the list, " +
               "compares adjacent elements, and swaps them if they are in the wrong order.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void bubbleSort(int[] arr) {\n" +
               "    int n = arr.length;\n" +
               "    for (int i = 0; i < n - 1; i++) {\n" +
               "        boolean swapped = false;\n" +
               "        for (int j = 0; j < n - i - 1; j++) {\n" +
               "            if (arr[j] > arr[j + 1]) {\n" +
               "                int temp = arr[j];\n" +
               "                arr[j] = arr[j + 1];\n" +
               "                arr[j + 1] = temp;\n" +
               "                swapped = true;\n" +
               "            }\n" +
               "        }\n" +
               "        if (!swapped) break;\n" +
               "    }\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure bubbleSort(list : array of items)\n" +
               "   n = list.count\n" +
               "   for i = 0 to n-1\n" +
               "      swapped = false\n" +
               "      for j = 0 to n-i-1\n" +
               "         if list[j] > list[j+1]\n" +
               "            swap(list[j], list[j+1])\n" +
               "            swapped = true\n" +
               "      if not swapped break\n" +
               "end procedure";
    }

    @Override
    public String getDifficulty() {
        return "Easy";
    }

    @Override
    public String getBestTime() {
        return "O(n)";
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
        return "Stable";
    }

    @Override
    public String getInPlace() {
        return "Yes";
    }
}
