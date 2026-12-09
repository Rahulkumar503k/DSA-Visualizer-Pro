package algorithms.sorting;

/**
 * Insertion Sort implementation.
 * Builds the final sorted array one item at a time by consuming one input element
 * per iteration and inserting it into its correct position within the sorted subarray.
 */
public class InsertionSort implements SortAlgorithm {

    @Override
    public void sort(int[] array, SortVisualizerController controller) throws InterruptedException {
        int n = array.length;
        
        // Mark first element as sorted initially
        controller.markSorted(0, true);
        controller.highlightLine(1);
        controller.step();
        
        for (int i = 1; i < n; i++) {
            controller.highlightLine(3);
            controller.step();
            
            int key = array[i];
            controller.highlightLine(4);
            controller.step();
            
            int j = i - 1;
            controller.highlightLine(5);
            controller.setStatus("Selected key: " + key + " at index " + i + ". Inserting into sorted part.");
            controller.highlightPivot(i);
            controller.step();

            while (j >= 0) {
                controller.highlightLine(6);
                controller.setStatus("Comparing index " + j + " (Value: " + array[j] + ") with key (Value: " + key + ")");
                controller.highlightCompare(j, j + 1);
                controller.incrementComparisons();
                controller.step();

                if (array[j] > key) {
                    controller.highlightLine(7);
                    controller.setStatus("Value " + array[j] + " > " + key + ". Shifting index " + j + " right.");
                    controller.highlightSwap(j, j + 1);
                    
                    array[j + 1] = array[j];
                    controller.highlightLine(8);
                    
                    controller.incrementSwaps();
                    controller.step();
                    
                    j--;
                    controller.highlightLine(9);
                    controller.step();
                } else {
                    controller.highlightLine(11);
                    controller.step();
                    break;
                }
            }
            
            array[j + 1] = key;
            controller.highlightLine(13);
            controller.setStatus("Inserted key " + key + " at index " + (j + 1));
            controller.clearHighlights();
            
            // Mark elements up to index i as sorted
            for (int k = 0; k <= i; k++) {
                controller.markSorted(k, true);
            }
            controller.step();
        }

        controller.setStatus("Array fully sorted!");
        controller.clearHighlights();
        controller.step();
    }

    @Override
    public String getName() {
        return "Insertion Sort";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Insertion Sort</h3>" +
               "<p>Insertion Sort builds a sorted array one element at a time by comparing each new element " +
               "with the already sorted elements on its left and inserting it into the correct position.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public void insertionSort(int[] arr) {\n" +
               "    int n = arr.length;\n" +
               "    for (int i = 1; i < n; i++) {\n" +
               "        int key = arr[i];\n" +
               "        int j = i - 1;\n" +
               "        while (j >= 0 && arr[j] > key) {\n" +
               "            arr[j + 1] = arr[j];\n" +
               "            j--;\n" +
               "        }\n" +
               "        arr[j + 1] = key;\n" +
               "    }\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure insertionSort(list : array of items)\n" +
               "   n = list.count\n" +
               "   for i = 1 to n\n" +
               "      key = list[i]\n" +
               "      j = i - 1\n" +
               "      while j >= 0 and list[j] > key\n" +
               "         list[j+1] = list[j]\n" +
               "         j = j - 1\n" +
               "      list[j+1] = key\n" +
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
