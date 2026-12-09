package algorithms.searching;

/**
 * Linear Search implementation.
 * Sequentially checks each element of the list until a match is found or the whole list is searched.
 */
public class LinearSearch implements SearchAlgorithm {

    @Override
    public int search(int[] array, int target, SearchVisualizerController controller) throws InterruptedException {
        int n = array.length;
        controller.highlightLine(1);
        controller.step();
        
        controller.highlightSearchRange(0, n - 1);
        for (int i = 0; i < n; i++) {
            controller.highlightLine(3);
            controller.setStatus("Checking index " + i + ": Is " + array[i] + " equal to target " + target + "?");
            controller.highlightCompare(i);
            controller.incrementComparisons();
            controller.step();

            if (array[i] == target) {
                controller.highlightLine(4);
                controller.setStatus("Match Found! Target " + target + " is at index " + i);
                controller.clearHighlights();
                controller.highlightSuccess(i);
                controller.step();
                
                controller.highlightLine(5);
                controller.step();
                return i;
            }
        }

        controller.setStatus("Search complete. Target " + target + " was not found in the array.");
        controller.clearHighlights();
        controller.step();
        
        controller.highlightLine(8);
        controller.step();
        return -1;
    }

    @Override
    public String getName() {
        return "Linear Search";
    }

    @Override
    public String getExplanationHtml() {
        return "<h3>Linear Search</h3>" +
               "<p>Linear Search is a straightforward search algorithm that checks every element of the structure " +
               "sequentially from start to end until the target value is found.</p>";
    }

    @Override
    public String getComplexityHtml() {
        return "";
    }

    @Override
    public String getJavaCode() {
        return "public int linearSearch(int[] arr, int target) {\n" +
               "    int n = arr.length;\n" +
               "    for (int i = 0; i < n; i++) {\n" +
               "        if (arr[i] == target) {\n" +
               "            return i;\n" +
               "        }\n" +
               "    }\n" +
               "    return -1;\n" +
               "}";
    }

    @Override
    public String getPseudoCode() {
        return "procedure linearSearch(list : array, target : value)\n" +
               "   for each item in list\n" +
               "      if item == target\n" +
               "         return its index\n" +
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
        return "O(n)";
    }

    @Override
    public String getWorstTime() {
        return "O(n)";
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
