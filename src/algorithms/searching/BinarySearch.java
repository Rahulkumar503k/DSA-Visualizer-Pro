package algorithms.searching;

/**
 * Binary Search implementation.
 * Finds the position of a target value within a sorted array.
 * Repeatedly divides the search interval in half.
 */
public class BinarySearch implements SearchAlgorithm {

    @Override
    public int search(int[] array, int target, SearchVisualizerController controller) throws InterruptedException {
        int low = 0;
        controller.highlightLine(2);
        controller.step();
        
        int high = array.length - 1;
        controller.highlightLine(3);
        controller.step();

        while (low <= high) {
            controller.highlightLine(4);
            controller.step();
            
            controller.highlightSearchRange(low, high);
            int mid = low + (high - low) / 2;
            controller.highlightLine(5);
            controller.setStatus("Checking middle index " + mid + " (Value: " + array[mid] + ") inside window [" + low + ", " + high + "]");
            controller.highlightCompare(mid);
            controller.incrementComparisons();
            controller.step();

            if (array[mid] == target) {
                controller.highlightLine(6);
                controller.setStatus("Match Found! Target " + target + " is at index " + mid);
                controller.clearHighlights();
                controller.highlightSuccess(mid);
                controller.step();
                
                controller.highlightLine(7);
                controller.step();
                return mid;
            }

            if (array[mid] < target) {
                controller.highlightLine(9);
                controller.setStatus("Middle value " + array[mid] + " < target " + target + ". Searching right half.");
                low = mid + 1;
                controller.highlightLine(10);
                controller.step();
            } else {
                controller.highlightLine(11);
                controller.setStatus("Middle value " + array[mid] + " > target " + target + ". Searching left half.");
                high = mid - 1;
                controller.highlightLine(12);
                controller.step();
            }
        }

        controller.setStatus("Search complete. Target " + target + " was not found in the array.");
        controller.clearHighlights();
        controller.step();
        
        controller.highlightLine(15);
        controller.step();
        return -1;
    }

    @Override
    public String getName() {
        return "Binary Search";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Binary Search</h3>" +
               "<p>Binary Search is a highly efficient search algorithm that works on <b>sorted arrays</b>. " +
               "It repeatedly divides the search range in half by comparing the middle element to the target key.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public int binarySearch(int[] arr, int target) {\n" +
               "    int low = 0;\n" +
               "    int high = arr.length - 1;\n" +
               "    while (low <= high) {\n" +
               "        int mid = low + (high - low) / 2;\n" +
               "        if (arr[mid] == target) {\n" +
               "            return mid;\n" +
               "        }\n" +
               "        if (arr[mid] < target) {\n" +
               "            low = mid + 1;\n" +
               "        } else {\n" +
               "            high = mid - 1;\n" +
               "        }\n" +
               "    }\n" +
               "    return -1;\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure binarySearch(list : sorted array, target : value)\n" +
               "   low = 0\n" +
               "   high = list.count - 1\n" +
               "   while low <= high\n" +
               "      mid = low + (high - low) / 2\n" +
               "      if list[mid] == target\n" +
               "         return mid\n" +
               "      if list[mid] < target\n" +
               "         low = mid + 1\n" +
               "      else\n" +
               "         high = mid - 1\n" +
               "   return -1\n" +
               "end procedure";
    }

    @Override
    public String getDifficulty() {
        return "Easy";
    }

    @Override
    public String getBestTime() {
        return "O(1)";
    }

    @Override
    public String getAverageTime() {
        return "O(log n)";
    }

    @Override
    public String getWorstTime() {
        return "O(log n)";
    }

    @Override
    public String getSpaceComplexity() {
        return "O(1)";
    }

    @Override
    public String getStability() {
        return "N/A";
    }

    @Override
    public String getInPlace() {
        return "Yes";
    }
}
