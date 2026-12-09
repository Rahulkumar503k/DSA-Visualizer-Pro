package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Question Bank containing 270 high-quality DSA questions.
 * 9 topics, each having 5 Easy, 10 Medium, and 15 Hard questions.
 */
public class QuizQuestionBank {

    public static List<Question> getQuestions(String topic, String difficulty) {
        List<Question> list = new ArrayList<>();
        String normTopic = topic == null ? "" : topic.trim().toLowerCase();
        String normDiff = difficulty == null ? "" : difficulty.trim().toLowerCase();

        switch (normTopic) {
            case "arrays":
                fillArrays(list, normDiff);
                break;
            case "sorting":
                fillSorting(list, normDiff);
                break;
            case "searching":
                fillSearching(list, normDiff);
                break;
            case "stack":
                fillStack(list, normDiff);
                break;
            case "queue":
                fillQueue(list, normDiff);
                break;
            case "linked list":
                fillLinkedList(list, normDiff);
                break;
            case "tree":
                fillTree(list, normDiff);
                break;
            case "graph":
                fillGraph(list, normDiff);
                break;
            case "recursion":
                fillRecursion(list, normDiff);
                break;
            default:
                break;
        }

        // Return a copy and shuffle to make it dynamic, or keep default order
        // Let's keep default order so progress and navigation feel consistent
        return list;
    }

    private static void fillArrays(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("What is the time complexity to access an element in an array by index?", "O(1)", "O(log N)", "O(N)", "O(N^2)", 0));
            list.add(new Question("What index represents the first element of a standard Java array?", "1", "0", "-1", "null", 1));
            list.add(new Question("Can the size of a standard Java array be altered after initialization?", "Yes, anytime", "Yes, but only once", "No, it is fixed-size", "Yes, using resize()", 2));
            list.add(new Question("Which exception is thrown when accessing a negative index in a Java array?", "NullPointerException", "ArrayIndexOutOfBoundsException", "IllegalArgumentException", "IndexOutOfBoundsException", 1));
            list.add(new Question("How are arrays stored in physical computer memory?", "Linked Nodes", "Contiguous memory locations", "Hash buckets", "Randomly scattered blocks", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the worst-case time complexity of searching an element in an unsorted array of size N?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 2));
            list.add(new Question("What is the time complexity to insert an element at index 0 of an array of size N?", "O(1)", "O(N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("What is the time complexity to delete an element from the middle of an array?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 1));
            list.add(new Question("What is the primary advantage of arrays over linked lists?", "Dynamic resizing", "Fast random access of elements", "Low insertion cost", "Zero memory overhead", 1));
            list.add(new Question("What is the auxiliary space complexity of reversing an array in-place?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
            list.add(new Question("How do you obtain the number of elements in a Java array named 'arr'?", "arr.size()", "arr.length", "arr.length()", "arr.capacity()", 1));
            list.add(new Question("If you initialize an int array of size 10 in Java, what are its default values?", "null", "Garbage values", "0", "-1", 2));
            list.add(new Question("In a 2D array defined as arr[rows][cols], how do you access the element at row r and column c?", "arr[r,c]", "arr[r][c]", "arr[c][r]", "arr(r)(c)", 1));
            list.add(new Question("Which algorithm is most appropriate for searching a sorted array in minimum time?", "Linear Search", "Binary Search", "Depth-First Search", "Hash Search", 1));
            list.add(new Question("What is the maximum number of dimensions a Java array can support?", "2", "3", "255", "Theoretically unlimited, restricted by JVM memory", 3));
        } else { // hard
            list.add(new Question("What is the time complexity of Kadane's algorithm for finding the maximum subarray sum?", "O(N^2)", "O(N log N)", "O(N)", "O(N^3)", 2));
            list.add(new Question("What is the time complexity of search in a 2D matrix of size N x N (row-wise and col-wise sorted)?", "O(N^2)", "O(N log N)", "O(N)", "O(log N)", 2));
            list.add(new Question("What is the worst-case space complexity of the Boyer-Moore Majority Vote Algorithm?", "O(N)", "O(1)", "O(log N)", "O(N^2)", 1));
            list.add(new Question("Which array-based algorithm is used to find all prime numbers up to N?", "Kadane's Algorithm", "Sieve of Eratosthenes", "Cyclic Sort", "Dutch National Flag", 1));
            list.add(new Question("How can we find the single duplicate integer in an array of size N+1 containing values 1 to N?", "Kadane's Algorithm", "Boyer-Moore Voting", "Floyd's Cycle Detection / Tortoise & Hare", "Kruskal's Algorithm", 2));
            list.add(new Question("What is the theoretical maximum index value in a standard Java array?", "Integer.MAX_VALUE", "Integer.MAX_VALUE - 2 (approx)", "Long.MAX_VALUE", "Unlimited", 1));
            list.add(new Question("If an array of size N is rotated by K elements, what is the best search time complexity?", "O(N)", "O(log N)", "O(N log N)", "O(1)", 1));
            list.add(new Question("What is the time complexity of merging two sorted arrays of sizes M and N in-place without extra space?", "O(M * N)", "O((M+N) log(M+N))", "O(M + N)", "O(log(M+N))", 0));
            list.add(new Question("What is the time complexity of finding the median of two sorted arrays of size N and M?", "O(N + M)", "O(log(min(N, M)))", "O(N log M)", "O(log(N+M))", 1));
            list.add(new Question("What is the optimal time complexity to find the longest contiguous subarray with equal 0s and 1s?", "O(N^2)", "O(N log N)", "O(N)", "O(1)", 2));
            list.add(new Question("What is the time complexity to solve the Sliding Window Maximum problem using a Deque?", "O(N log N)", "O(N^2)", "O(N)", "O(N log K)", 2));
            list.add(new Question("What is the time complexity of the Dutch National Flag algorithm (3-way partition)?", "O(N log N)", "O(N)", "O(N^2)", "O(1)", 1));
            list.add(new Question("Which Java class represents a resizable array implementation of the List interface?", "Vector", "LinkedList", "ArrayList", "Stack", 2));
            list.add(new Question("What is the time complexity of the Next Permutation algorithm for a sequence of size N?", "O(N!)", "O(N log N)", "O(N)", "O(2^N)", 2));
            list.add(new Question("What is the optimal time complexity of finding the trapping rain water trapped in an array of heights?", "O(N^2)", "O(N log N)", "O(N)", "O(1)", 2));
        }
    }

    private static void fillSorting(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("Which sorting algorithm has a best-case time complexity of O(N) when the array is already sorted?", "Selection Sort", "Bubble Sort (optimized)", "Merge Sort", "Quick Sort", 1));
            list.add(new Question("What is the worst-case time complexity of Selection Sort?", "O(N)", "O(N log N)", "O(N^2)", "O(log N)", 2));
            list.add(new Question("Which algorithm divides the array recursively and merges them back in sorted order?", "Quick Sort", "Insertion Sort", "Merge Sort", "Bubble Sort", 2));
            list.add(new Question("Is Selection Sort a stable sorting algorithm in its standard implementation?", "Yes", "No", "Depends on array contents", "Stable only for small arrays", 1));
            list.add(new Question("Which sorting algorithm behaves like inserting cards into a sorted deck?", "Insertion Sort", "Heap Sort", "Bubble Sort", "Quick Sort", 0));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the average-case time complexity of Quick Sort?", "O(N)", "O(N log N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("Which sorting algorithm is typically implemented in-place and utilizes heap structures?", "Merge Sort", "Heap Sort", "Counting Sort", "Radix Sort", 1));
            list.add(new Question("What is the auxiliary space complexity of standard Merge Sort?", "O(1)", "O(N)", "O(log N)", "O(N log N)", 1));
            list.add(new Question("Under what condition does Quick Sort exhibit its worst-case performance of O(N^2)?", "Array is already sorted or reverse-sorted (with bad pivot choice)", "Array is completely randomized", "All elements are equal", "Array size is a power of two", 0));
            list.add(new Question("Which sorting algorithm uses a divide-and-conquer strategy with a 'pivot' element?", "Merge Sort", "Quick Sort", "Radix Sort", "Shell Sort", 1));
            list.add(new Question("What is the average time complexity of Heap Sort?", "O(N)", "O(N log N)", "O(N^2)", "O(2^N)", 1));
            list.add(new Question("Which of the following sorting algorithms is stable?", "Quick Sort", "Heap Sort", "Selection Sort", "Merge Sort", 3));
            list.add(new Question("What is the best-case time complexity of standard Selection Sort?", "O(N)", "O(N log N)", "O(N^2)", "O(1)", 2));
            list.add(new Question("Which sorting algorithm is non-comparison based?", "Merge Sort", "Quick Sort", "Radix Sort", "Insertion Sort", 2));
            list.add(new Question("In Heap Sort, what is the time complexity of building a heap from an array of size N?", "O(N log N)", "O(N)", "O(log N)", "O(N^2)", 1));
        } else { // hard
            list.add(new Question("What is the worst-case time complexity of IntroSort?", "O(N^2)", "O(N log N)", "O(N log log N)", "O(2^N)", 1));
            list.add(new Question("Which sorting algorithm is used by Java's Arrays.sort() for objects?", "Dual-Pivot QuickSort", "TimSort", "HeapSort", "BubbleSort", 1));
            list.add(new Question("What is the worst-case time complexity of Counting Sort for N elements with values in range 1 to K?", "O(N log K)", "O(N + K)", "O(N * K)", "O(N^2)", 1));
            list.add(new Question("What is the optimal lower bound for the comparison-based sorting algorithms?", "O(N)", "O(N log N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("Which algorithm represents an in-place version of Merge Sort but with higher constants?", "Block Sort", "In-place Merge Sort", "TimSort", "QuickSort", 1));
            list.add(new Question("What is the worst-case space complexity of Radix Sort (where N is elements, D is digits, B is base)?", "O(N)", "O(N + B)", "O(D * B)", "O(N * D)", 1));
            list.add(new Question("Which sorting algorithm utilizes the concept of 'buckets' to distribute elements?", "Bucket Sort", "Shell Sort", "Heap Sort", "Selection Sort", 0));
            list.add(new Question("What is the average-case time complexity of Shell Sort?", "O(N log N)", "O(N^1.25) to O(N^1.5) (depends on gap sequence)", "O(N^2)", "O(N)", 1));
            list.add(new Question("Which partition scheme is commonly used in Quick Sort that is faster than Lomuto partition?", "Hoare Partition Scheme", "Dutch Flag Partition", "Merge Partition", "Binary Partition", 0));
            list.add(new Question("What is the worst-case time complexity of Tree Sort?", "O(N log N)", "O(N^2) (when BST is unbalanced)", "O(N)", "O(log N)", 1));
            list.add(new Question("How many comparisons are required to sort 3 elements in the worst case using comparison sort?", "2", "3", "4", "5", 1));
            list.add(new Question("Which sorting algorithm is adaptive and works extremely fast on partially sorted data?", "Selection Sort", "Insertion Sort", "Heap Sort", "Quick Sort", 1));
            list.add(new Question("What is the time complexity of the Tournament Sort?", "O(N log N)", "O(N^2)", "O(N)", "O(N^1.5)", 0));
            list.add(new Question("What is the time complexity of Gnome Sort in the worst case?", "O(N log N)", "O(N^2)", "O(N)", "O(2^N)", 1));
            list.add(new Question("Which sorting algorithm requires O(1) auxiliary space and is stable, but is not comparison-based?", "Counting Sort", "Merge Sort", "No such algorithm exists", "Radix Sort", 2));
        }
    }

    private static void fillSearching(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("What is the time complexity of Linear Search in an array of size N?", "O(1)", "O(N)", "O(log N)", "O(N log N)", 1));
            list.add(new Question("What is the key prerequisite for performing Binary Search on an array?", "Elements must be unique", "Array must be sorted", "Array must be dynamically sized", "Array size must be prime", 1));
            list.add(new Question("What is the time complexity of Binary Search in the best case?", "O(log N)", "O(1)", "O(N)", "O(N log N)", 1));
            list.add(new Question("In Linear Search, what do we return if the target element is not found?", "0", "N", "-1", "null", 2));
            list.add(new Question("If the target element is at the very beginning of the array, how many comparisons does Linear Search make?", "N", "1", "log N", "0", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the average-case time complexity of Binary Search?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
            list.add(new Question("How is the middle index calculated in Binary Search to prevent integer overflow in Java?", "mid = (low + high) / 2", "mid = low + (high - low) / 2", "mid = (low * high) / 2", "mid = high - (low / 2)", 1));
            list.add(new Question("Which search algorithm is based on jumping indices by a fixed step size?", "Linear Search", "Jump Search", "Exponential Search", "Binary Search", 1));
            list.add(new Question("What is the time complexity of Jump Search for step size √N?", "O(√N)", "O(log N)", "O(N)", "O(N log N)", 0));
            list.add(new Question("Which searching algorithm mimics dictionary searching by estimating target position?", "Jump Search", "Interpolation Search", "Ternary Search", "Linear Search", 1));
            list.add(new Question("What is the time complexity of Interpolation Search in the average case?", "O(log N)", "O(log log N)", "O(N)", "O(1)", 1));
            list.add(new Question("Under what condition does Interpolation Search degrade to O(N) worst-case time complexity?", "Elements are uniformly distributed", "Elements are sorted exponentially or non-uniformly", "Array is unsorted", "Array size is small", 1));
            list.add(new Question("Which search algorithm works by dividing search space into three parts?", "Ternary Search", "Binary Search", "Fibonacci Search", "Jump Search", 0));
            list.add(new Question("What is the relationship between the number of comparisons in Ternary Search vs. Binary Search?", "Ternary Search always does fewer comparisons", "Ternary Search does more comparisons in the worst case", "Ternary Search is always O(1)", "Ternary Search is O(N)", 1));
            list.add(new Question("What is the time complexity of Exponential Search?", "O(N)", "O(log N)", "O(log K) where K is the target index position", "O(N log N)", 2));
        } else { // hard
            list.add(new Question("What is the time complexity of Fibonacci Search?", "O(N)", "O(log N)", "O(log log N)", "O(√N)", 1));
            list.add(new Question("Which algorithm can find the peak element in an unsorted array of size N in O(log N) time?", "Linear Search", "Binary Search (modified on slopes)", "Ternary Search", "KMP Search", 1));
            list.add(new Question("What is the time complexity of the Boyer-Moore string search algorithm in the best case?", "O(N)", "O(N/M) where M is pattern length", "O(N * M)", "O(log N)", 1));
            list.add(new Question("What is the worst-case time complexity of Knuth-Morris-Pratt (KMP) pattern searching?", "O(N * M)", "O(N + M)", "O(N log M)", "O(M log N)", 1));
            list.add(new Question("Which string matching algorithm uses hashing to search for patterns?", "KMP Algorithm", "Rabin-Karp Algorithm", "Boyer-Moore", "Aho-Corasick", 1));
            list.add(new Question("What is the worst-case time complexity of the Rabin-Karp algorithm?", "O(N + M)", "O(N * M)", "O(N log N)", "O(M)", 1));
            list.add(new Question("Which data structure is optimal for solving multi-pattern search problems?", "Binary Search Tree", "Trie / Aho-Corasick Automaton", "Hash Table", "Skip List", 1));
            list.add(new Question("What is the search time complexity in a balanced Skip List containing N elements?", "O(N)", "O(log N)", "O(√N)", "O(1)", 1));
            list.add(new Question("What is the worst-case lookup time in a Hash Table with Chaining using a linked list?", "O(1)", "O(log N)", "O(N)", "O(1) amortized", 2));
            list.add(new Question("What is the time complexity to find the K-th smallest element in an unsorted array using QuickSelect in the average case?", "O(N log N)", "O(N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("What is the worst-case time complexity of QuickSelect?", "O(N log N)", "O(N^2)", "O(N)", "O(N!)", 1));
            list.add(new Question("Which searching algorithm utilizes golden ratio divisions?", "Ternary Search", "Fibonacci Search", "Golden Section Search", "Interpolation Search", 2));
            list.add(new Question("What is the space complexity of KMP algorithm's preprocessing phase?", "O(1)", "O(M) where M is pattern length", "O(N) where N is text length", "O(N + M)", 1));
            list.add(new Question("In a self-balancing BST (AVL Tree), what is the worst-case search complexity for N nodes?", "O(N)", "O(log N)", "O(N log N)", "O(1)", 1));
            list.add(new Question("What is the best-case time complexity of Rabin-Karp algorithm?", "O(N + M)", "O(N)", "O(M)", "O(log N)", 0));
        }
    }

    private static void fillStack(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("Which policy does a Stack follow?", "First-In, First-Out (FIFO)", "Last-In, First-Out (LIFO)", "Random-In, Random-Out", "Highest-Priority, First-Out", 1));
            list.add(new Question("Which operation adds an element to the top of a Stack?", "pop()", "push()", "peek()", "enqueue()", 1));
            list.add(new Question("Which operation removes and returns the top element of a Stack?", "pop()", "push()", "peek()", "dequeue()", 0));
            list.add(new Question("What does peek() or top() do?", "Removes the top element", "Retrieves the top element without removing it", "Clears the stack", "Checks if stack is empty", 1));
            list.add(new Question("What condition occurs when attempting to pop from an empty Stack?", "Stack Overflow", "Stack Underflow", "Null Pointer Exception", "Infinite Loop", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity of push and pop operations in a standard Stack?", "O(N)", "O(log N)", "O(1)", "O(N log N)", 2));
            list.add(new Question("If a stack is implemented using an array, what condition occurs when push() exceeds array size?", "Stack Underflow", "Stack Overflow", "ArrayStoreException", "Memory Leak", 1));
            list.add(new Question("Which of the following is a primary application of Stacks?", "Scheduling CPU processes", "Evaluating / Infixing arithmetic expressions", "Breadth-First Search (BFS)", "Buffer queuing", 1));
            list.add(new Question("What is the prefix form of the infix expression (A + B) * C?", "* + A B C", "+ * A B C", "A B + C *", "C * A B +", 0));
            list.add(new Question("Which standard Java Collection class implements a Stack directly?", "ArrayList", "Stack", "Queue", "HashMap", 1));
            list.add(new Question("What is the postfix form of the infix expression A + B * C?", "A B C * +", "+ A * B C", "A B + C *", "A B * C +", 0));
            list.add(new Question("How can we implement a Queue using two Stacks?", "By reversing elements during push or pop", "It is impossible", "By using one stack as a buffer", "By merging stacks", 0));
            list.add(new Question("Which traversal of trees uses a stack implicitly (via recursion) or explicitly?", "Breadth-First Search (BFS)", "Depth-First Search (DFS)", "Level-order traversal", "Topological sort", 1));
            list.add(new Question("What is the space complexity of a Stack storing N elements?", "O(1)", "O(log N)", "O(N)", "O(N^2)", 2));
            list.add(new Question("What is the time complexity of checking if a stack of size N is empty?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
        } else { // hard
            list.add(new Question("How many stacks are minimum required to evaluate a postfix expression?", "1", "2", "3", "0", 0));
            list.add(new Question("What is the time complexity of the Min Stack's getMin() operation?", "O(N)", "O(log N)", "O(1)", "O(N^2)", 2));
            list.add(new Question("What is the worst-case space complexity of a Min Stack?", "O(1)", "O(N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("Which data structure is useful to find the Next Greater Element in an array in O(N) time?", "Queue", "Heap", "Monotonic Stack", "Trie", 2));
            list.add(new Question("What is the time complexity of reversing a Stack using only push and pop recursion?", "O(N)", "O(N^2)", "O(log N)", "O(1)", 1));
            list.add(new Question("What is the worst-case space complexity of the recursion stack during Depth-First Search on a graph with V vertices?", "O(1)", "O(V)", "O(V^2)", "O(log V)", 1));
            list.add(new Question("What is the correct postfix evaluation of: 5 3 + 8 2 / -?", "2", "4", "6", "8", 1));
            list.add(new Question("How do you design a Stack where push, pop, and getMin are O(1) and uses O(1) extra space?", "By storing difference values relative to minimums", "It is mathematically impossible", "By using a doubly linked list", "By using three arrays", 0));
            list.add(new Question("Which algorithm uses an explicit stack to find the convex hull of a set of points?", "Kruskal's Algorithm", "Graham Scan", "Dijkstra's Algorithm", "Jarvis March", 1));
            list.add(new Question("What is the time complexity of solving the Largest Rectangle in Histogram problem using a Stack?", "O(N^2)", "O(N log N)", "O(N)", "O(2^N)", 2));
            list.add(new Question("What is the time complexity to check for balanced parentheses in a string of length N?", "O(1)", "O(log N)", "O(N)", "O(N^2)", 2));
            list.add(new Question("What is the minimum number of queues required to implement a Stack?", "1", "2", "3", "0", 1));
            list.add(new Question("Which parsing algorithm uses a stack extensively for compilation syntax analysis?", "LR Parser", "Linear Search", "Bubble Sort", "Greedy Search", 0));
            list.add(new Question("In the Tower of Hanoi problem, which structure simulates the pegs?", "Queue", "Stack", "Binary Tree", "Graph", 1));
            list.add(new Question("What is the result of applying a pop operation on a Stack containing elements [10, 20, 30] (with 30 at top)?", "10 is removed", "30 is removed", "20 is removed", "Stack is cleared", 1));
        }
    }

    private static void fillQueue(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("Which policy does a standard Queue follow?", "Last-In, First-Out (LIFO)", "First-In, First-Out (FIFO)", "Random-In", "Priority-based", 1));
            list.add(new Question("Which term refers to adding an element to the rear of a Queue?", "Dequeue", "Enqueue", "Pop", "Push", 1));
            list.add(new Question("Which term refers to removing an element from the front of a Queue?", "Dequeue", "Enqueue", "Pop", "Push", 0));
            list.add(new Question("From which end are elements deleted in a standard Queue?", "Rear", "Front", "Middle", "Anywhere", 1));
            list.add(new Question("What is the state called when a queue is full and a enqueue is attempted?", "Queue Underflow", "Queue Overflow", "Queue OutOfMemory", "Empty Queue", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity of enqueue and dequeue in a standard Queue?", "O(N)", "O(log N)", "O(1)", "O(N^2)", 2));
            list.add(new Question("Which queue variant allows insertion and deletion at both front and rear ends?", "Priority Queue", "Double-Ended Queue (Deque)", "Circular Queue", "Single Queue", 1));
            list.add(new Question("Which data structure is primary for Breadth-First Search (BFS) in graphs?", "Stack", "Queue", "Binary Search Tree", "Linked List", 1));
            list.add(new Question("What is the main benefit of a Circular Queue over a simple Array Queue?", "Saves memory by reusing empty indices", "No memory overhead", "O(log N) operations", "Dynamic size adjustment", 0));
            list.add(new Question("How is a Priority Queue represented in standard library implementations?", "Array", "Min/Max Heap", "BST", "Stack", 1));
            list.add(new Question("What is the time complexity of inserting an element into a Priority Queue of size N?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
            list.add(new Question("Which interface in Java standard collection represents a Queue?", "java.util.Queue", "java.util.List", "java.util.Stack", "java.util.Set", 0));
            list.add(new Question("What is the time complexity of peek() in a Priority Queue (Min-Heap)?", "O(log N)", "O(1)", "O(N)", "O(N log N)", 1));
            list.add(new Question("What is the space complexity of a Queue storing N elements?", "O(1)", "O(log N)", "O(N)", "O(N^2)", 2));
            list.add(new Question("How do you implement a Stack using two Queues?", "By moving elements on push/pop to reverse order", "It is impossible", "By using queue elements as pointers", "By sorting queues", 0));
        } else { // hard
            list.add(new Question("What is the time complexity of the enqueue operation in a queue implemented with two Stacks?", "O(1) (amortized)", "O(N)", "O(log N)", "O(N^2)", 0));
            list.add(new Question("Which data structure is optimal for implementing a Least Recently Used (LRU) Cache?", "Hash Map + Doubly Linked List", "Queue + Stack", "Min-Heap", "Trie", 0));
            list.add(new Question("What is the time complexity of extracting the minimum element from a Fibonacci Heap?", "O(1) amortized", "O(log N) amortized", "O(N)", "O(log N) worst case", 1));
            list.add(new Question("Which scheduling algorithm in OS uses a circular queue?", "First Come First Served", "Round Robin Scheduling", "Shortest Job First", "Priority Scheduling", 1));
            list.add(new Question("What is the time complexity to find the maximum element in a standard Min-Heap?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 2));
            list.add(new Question("In a circular queue of capacity C, front = 3, rear = 2. What is the number of elements?", "0", "C - 1", "C", "Cannot be determined", 1));
            list.add(new Question("Which structure represents the message queue in distributed systems?", "RabbitMQ / Kafka", "Stack", "Stack & Heap", "Circular List", 0));
            list.add(new Question("What is the time complexity of checking if a Deque contains a specific element?", "O(1)", "O(log N)", "O(N)", "O(N^2)", 2));
            list.add(new Question("Which heap variant guarantees O(1) merge time?", "Binary Heap", "Fibonacci Heap", "Binomial Heap", "Leftist Heap", 1));
            list.add(new Question("What is the time complexity of sorting N elements using a Priority Queue (HeapSort)?", "O(N)", "O(N log N)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("Which structure is used for the sliding window maximum problem in O(N) time?", "Stack", "Monotonic Deque", "Priority Queue", "BST", 1));
            list.add(new Question("Which heap variant maintains the heap property and is easy to implement in an array?", "Binary Heap", "Fibonacci Heap", "Binomial Heap", "Leftist Heap", 0));
            list.add(new Question("What is the time complexity to merge two Binary Heaps of size N and M?", "O(N + M)", "O(log N * log M)", "O(1)", "O(N log M)", 0));
            list.add(new Question("What is the time complexity of decreaseKey in a Fibonacci Heap?", "O(log N)", "O(1) amortized", "O(N)", "O(N log N)", 1));
            list.add(new Question("What is the space complexity of BFS on a tree with maximum breadth B?", "O(1)", "O(B)", "O(N)", "O(log B)", 1));
        }
    }

    private static void fillLinkedList(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("What does a single node in a Singly Linked List contain?", "Data and Pointer to Prev", "Data and Pointer to Next", "Data only", "Pointers to Left and Right child", 1));
            list.add(new Question("What value does the 'next' pointer of the tail node in a Singly Linked List hold in Java?", "0", "self", "null", "head", 2));
            list.add(new Question("What is the time complexity to insert a new node at the head of a Linked List?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
            list.add(new Question("Which linked list structure has nodes pointing to both next and prev nodes?", "Singly Linked List", "Doubly Linked List", "Circular Linked List", "Header Linked List", 1));
            list.add(new Question("In a Circular Linked List, what does the tail node's next pointer point to?", "null", "head node", "self", "dummy node", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity to search an element in a Singly Linked List of size N?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 2));
            list.add(new Question("What is the time complexity to delete a node at the tail of a Singly Linked List (without tail pointer)?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 1));
            list.add(new Question("What is the main advantage of Linked Lists over standard Arrays?", "Dynamic allocation & ease of insertion/deletion", "Fast random access", "Less memory per element", "Cache friendliness", 0));
            list.add(new Question("Which algorithm detects cycles in a Linked List using two pointers?", "Kadane's Algorithm", "Floyd's Cycle Detection (Tortoise and Hare)", "KMP Algorithm", "Dijkstra's Algorithm", 1));
            list.add(new Question("What is the time complexity to delete a node given a reference to it in a Doubly Linked List?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
            list.add(new Question("What is the space complexity of reversing a singly linked list in-place recursively?", "O(1)", "O(N) (call stack)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("How do you find the middle element of a Linked List in a single pass?", "By using fast and slow pointers", "By storing elements in array", "By dividing length by 2", "By reversing the list", 0));
            list.add(new Question("What is the auxiliary space complexity of reversing a singly linked list iteratively?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
            list.add(new Question("Which linked list allows traversal in both forward and backward directions?", "Singly Linked List", "Circular Singly Linked List", "Doubly Linked List", "Unrolled Linked List", 2));
            list.add(new Question("In a Doubly Linked List, what is the time complexity of deleting a node at the tail if a tail pointer is maintained?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 0));
        } else { // hard
            list.add(new Question("What is the time complexity to search an element in a Skip List of size N?", "O(N)", "O(log N)", "O(√N)", "O(N log N)", 1));
            list.add(new Question("How do you merge two sorted linked lists of size N and M in O(1) auxiliary space?", "By using recursion", "By adjusting pointers iteratively", "By copying elements to an array", "It is impossible", 1));
            list.add(new Question("What is the time complexity of sorting a linked list using Merge Sort?", "O(N log N)", "O(N^2)", "O(N)", "O(2^N)", 0));
            list.add(new Question("What is the time complexity of sorting a linked list using Quick Sort in the worst case?", "O(N log N)", "O(N^2)", "O(N)", "O(N log N log N)", 1));
            list.add(new Question("Which type of linked list contains multiple elements in each node, improving cache performance?", "Unrolled Linked List", "Skip List", "XOR Linked List", "Doubly Linked List", 0));
            list.add(new Question("What is the key optimization of a memory-efficient XOR Linked List?", "Uses XOR of next and prev node addresses in a single pointer field", "Uses Stacks", "Uses hashing", "Uses binary search", 0));
            list.add(new Question("What is the time complexity of detecting the node where a cycle starts in a linked list?", "O(N^2)", "O(N log N)", "O(N)", "O(√N)", 2));
            list.add(new Question("Which linked list variant is used to represent matrices with a high number of zero values?", "Sparse Matrix Representation via Circular Lists", "Skip List", "Doubly Linked List", "XOR Linked List", 0));
            list.add(new Question("What is the time complexity of deleting a node in a singly linked list given only a pointer to that node (not head)?", "O(N)", "O(1) (by copying data from next node)", "O(log N)", "Impossible without head", 1));
            list.add(new Question("What is the time complexity to reverse a Linked List in groups of size K?", "O(N^2)", "O(N log K)", "O(N)", "O(N/K)", 2));
            list.add(new Question("What is the space complexity of sorting a linked list using Merge Sort recursively?", "O(1)", "O(log N) (call stack)", "O(N)", "O(N log N)", 1));
            list.add(new Question("What is the time complexity to check if a linked list of size N is a palindrome in O(1) auxiliary space?", "O(N^2)", "O(N)", "O(N log N)", "O(1)", 1));
            list.add(new Question("How do you clone a linked list with next and random pointers in O(N) time and O(1) auxiliary space?", "By weaving the cloned nodes into original list", "By using a HashMap", "By reversing the list", "By using a queue", 0));
            list.add(new Question("What is the time complexity to find the intersection node of two linked lists of size N and M?", "O(N * M)", "O(N + M)", "O(log(N+M))", "O(N log M)", 1));
            list.add(new Question("Which linked list pointer adjustment is required to delete node 'curr' in singly linked list after finding 'prev'?", "prev.next = curr.next", "prev.next = curr", "curr.next = prev", "prev = curr.next", 0));
        }
    }

    private static void fillTree(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("What is the maximum number of children a node in a Binary Tree can have?", "1", "2", "3", "Unlimited", 1));
            list.add(new Question("Which tree traversal visits nodes in: Left, Root, Right order?", "Pre-order", "In-order", "Post-order", "Level-order", 1));
            list.add(new Question("What is a leaf node in a tree?", "The root node", "A node with no children", "A node with exactly one child", "A node with two children", 1));
            list.add(new Question("Which traversal visits nodes in: Root, Left, Right order?", "Pre-order", "In-order", "Post-order", "Level-order", 0));
            list.add(new Question("Which tree structure guarantees that left child < root < right child?", "Binary Tree", "Binary Search Tree (BST)", "AVL Tree", "Max-Heap", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity of searching an element in a balanced Binary Search Tree of size N?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
            list.add(new Question("What is the worst-case search complexity in an unbalanced Binary Search Tree?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 2));
            list.add(new Question("Which traversal of a Binary Search Tree produces elements in sorted ascending order?", "Pre-order", "In-order", "Post-order", "Level-order", 1));
            list.add(new Question("What is the height of a balanced Binary Tree with N nodes?", "O(N)", "O(log N)", "O(N log N)", "O(√N)", 1));
            list.add(new Question("What is a full binary tree?", "Every node has 0 or 2 children", "All leaf nodes are at same level", "Every node has exactly 2 children", "Tree is complete", 0));
            list.add(new Question("Which tree traversal uses a Queue for implementation?", "Pre-order", "In-order", "Post-order", "Level-order / BFS", 3));
            list.add(new Question("What is the time complexity of inserting a node in an AVL Tree?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
            list.add(new Question("Which of the following is a self-balancing binary search tree?", "Trie", "B-Tree", "AVL Tree", "Min-Heap", 2));
            list.add(new Question("In a complete binary tree of height H, what is the maximum number of nodes?", "2^H", "2^(H+1) - 1", "2^H - 1", "H^2", 1));
            list.add(new Question("What is the relationship between AVL tree and Red-Black tree?", "Both are self-balancing BSTs", "AVL is always unbalanced", "Red-Black tree has strict balance than AVL", "AVL is a subset of Red-Black", 0));
        } else { // hard
            list.add(new Question("What is the worst-case time complexity of searching in a Red-Black Tree?", "O(N)", "O(log N)", "O(N log N)", "O(1)", 1));
            list.add(new Question("What is the maximum height of a Red-Black tree with N nodes?", "2 log(N+1)", "log(N)", "N", "2^N", 0));
            list.add(new Question("Which self-balancing search tree is optimized for disk storage systems and databases?", "AVL Tree", "B-Tree", "Red-Black Tree", "Splay Tree", 1));
            list.add(new Question("What is the amortized search time complexity of a Splay Tree?", "O(N)", "O(log N)", "O(1)", "O(N log N)", 1));
            list.add(new Question("Which tree structure is optimal for autocomplete search queries?", "AVL Tree", "Trie", "Segment Tree", "Suffix Tree", 1));
            list.add(new Question("What is the time complexity to build a Segment Tree of size N?", "O(N log N)", "O(N)", "O(log N)", "O(N^2)", 1));
            list.add(new Question("What is the query time complexity in a Segment Tree of size N?", "O(1)", "O(log N)", "O(N)", "O(√N)", 1));
            list.add(new Question("Which tree is used to represent string suffixes, allowing linear time substring queries?", "Trie", "Suffix Tree", "B+ Tree", "Fenwick Tree", 1));
            list.add(new Question("What is another name for a Binary Indexed Tree?", "Fenwick Tree", "Segment Tree", "Treap", "Threaded Binary Tree", 0));
            list.add(new Question("What is a Treap?", "A combination of Tree and Heap", "A trie with pointers", "A threaded heap", "A tree with heap pointers", 0));
            list.add(new Question("What is the time complexity of deleting a node from an AVL tree in the worst case?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
            list.add(new Question("Which tree traversal does not require a recursion stack or helper stack (uses thread pointers)?", "Morris Inorder Traversal", "BFS Traversal", "Recursive Preorder", "Iterative Postorder", 0));
            list.add(new Question("What is the worst-case space complexity of a Trie with N words of max length L?", "O(N * L)", "O(N * L * alphabet_size)", "O(N)", "O(L)", 1));
            list.add(new Question("What is the height of a red-black tree compared to AVL tree?", "RBT height <= AVL height", "RBT height >= AVL height (RBT is more loosely balanced)", "RBT and AVL have identical height", "Red-Black trees have height O(N)", 1));
            list.add(new Question("What is the time complexity of querying a Fenwick Tree (Binary Indexed Tree) of size N?", "O(1)", "O(log N)", "O(N)", "O(N log N)", 1));
        }
    }

    private static void fillGraph(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("Which traversal visits vertices of a graph level-by-level?", "DFS", "BFS", "Dijkstra", "Bellman-Ford", 1));
            list.add(new Question("Which data structure is primary for Breadth-First Search?", "Stack", "Queue", "Priority Queue", "Heap", 1));
            list.add(new Question("Which data structure is primary for Depth-First Search?", "Stack", "Queue", "Hash Map", "BST", 0));
            list.add(new Question("A graph without any cycles is called?", "Cyclic Graph", "Acyclic Graph / Tree", "Bipartite Graph", "Complete Graph", 1));
            list.add(new Question("What is a graph where every pair of vertices is connected by an edge?", "Sparse Graph", "Complete Graph", "Directed Graph", "Tree", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity of BFS on a graph with V vertices and E edges using adjacency list?", "O(V + E)", "O(V * E)", "O(V^2)", "O(log V)", 0));
            list.add(new Question("What is the time complexity of Dijkstra's algorithm using a binary heap?", "O(V^2)", "O(E log V)", "O(V + E)", "O(E^2)", 1));
            list.add(new Question("Which algorithm finds the Shortest Path in a graph with negative weight edges?", "Dijkstra's Algorithm", "Bellman-Ford Algorithm", "Kruskal's Algorithm", "Prim's Algorithm", 1));
            list.add(new Question("What is the time complexity of the Bellman-Ford algorithm?", "O(V + E)", "O(V * E)", "O(V^2)", "O(E log V)", 1));
            list.add(new Question("Which algorithms find the Minimum Spanning Tree (MST) of a graph?", "Dijkstra and Bellman-Ford", "Kruskal and Prim", "BFS and DFS", "Floyd-Warshall and Kosaraju", 1));
            list.add(new Question("What is the time complexity of Kruskal's algorithm?", "O(E log V)", "O(V^2)", "O(V * E)", "O(V + E)", 0));
            list.add(new Question("Which data structure is essential for Kruskal's MST algorithm?", "Stack", "Priority Queue", "Disjoint Set Union (DSU) / Union-Find", "Trie", 2));
            list.add(new Question("What is the time complexity of the Floyd-Warshall all-pairs shortest path algorithm?", "O(V^2)", "O(V^3)", "O(V * E)", "O(E log V)", 1));
            list.add(new Question("What is the linear ordering of vertices in a Directed Acyclic Graph (DAG) called?", "Topological Sort", "DFS Traversal", "MST", "Bipartite Partition", 0));
            list.add(new Question("Which algorithm detects cycles in a directed graph?", "Kruskal's Algorithm", "DFS with recursion stack tracking / Graph Coloring", "Dijkstra's Algorithm", "Prim's Algorithm", 1));
        } else { // hard
            list.add(new Question("What is the time complexity of Kosaraju's algorithm for finding Strongly Connected Components?", "O(V^3)", "O(V + E)", "O(V^2)", "O(E log V)", 1));
            list.add(new Question("Which algorithm can find Strongly Connected Components in a single DFS pass?", "Tarjan's Algorithm", "Kosaraju's Algorithm", "Floyd-Warshall", "Bellman-Ford", 0));
            list.add(new Question("What is the time complexity of Dijkstra's algorithm using a Fibonacci Heap?", "O(E + V log V)", "O(E log V)", "O(V^2)", "O(V * E)", 0));
            list.add(new Question("Which algorithm is used to find the maximum flow in a flow network?", "Bellman-Ford", "Ford-Fulkerson / Edmonds-Karp", "Kosaraju", "Kruskal", 1));
            list.add(new Question("What is the time complexity of the Edmonds-Karp maximum flow algorithm?", "O(V * E^2)", "O(V^2 * E)", "O(E log V)", "O(V^3)", 0));
            list.add(new Question("What is a graph where vertices can be divided into two disjoint sets such that no two vertices in the same set are adjacent?", "Bipartite Graph", "Eulerian Graph", "Hamiltonian Graph", "Planar Graph", 0));
            list.add(new Question("Which condition indicates a negative cycle in a graph during the Bellman-Ford algorithm?", "Distances decrease in the V-th iteration / relaxation step", "All distances become infinity", "The algorithm loops infinitely", "Edges have negative weight", 0));
            list.add(new Question("What is the time complexity of checking if a graph is Bipartite using BFS?", "O(V + E)", "O(V^2)", "O(V * E)", "O(E log V)", 0));
            list.add(new Question("What is an Eulerian Path?", "A path that visits every vertex exactly once", "A path that visits every edge exactly once", "A cycle that visits every vertex exactly once", "A cycle that visits every edge exactly once", 1));
            list.add(new Question("What is a Hamiltonian Cycle?", "A cycle that visits every edge exactly once", "A cycle that visits every vertex exactly once", "A path that visits every vertex exactly once", "A cycle that contains no edges", 1));
            list.add(new Question("What is the time complexity of finding bridges in a graph using Tarjan's bridge-finding algorithm?", "O(V^2)", "O(V + E)", "O(V * E)", "O(E log V)", 1));
            list.add(new Question("What is the space complexity of Dijkstra's algorithm when using adjacency matrix?", "O(V^2)", "O(V + E)", "O(E^2)", "O(V)", 0));
            list.add(new Question("Which algorithmic paradigm does Prim's Minimum Spanning Tree algorithm follow?", "Dynamic Programming", "Greedy Paradigm", "Divide and Conquer", "Backtracking", 1));
            list.add(new Question("What is the time complexity of topological sorting using Kahn's algorithm (indegree queue)?", "O(V^2)", "O(V + E)", "O(V * E)", "O(E log V)", 1));
            list.add(new Question("How do you find the number of connected components in an undirected graph in O(V+E) time?", "By counting DFS / BFS launches", "By using Dijkstra", "By using Bellman-Ford", "By using Floyd-Warshall", 0));
        }
    }

    private static void fillRecursion(List<Question> list, String diff) {
        if ("easy".equals(diff)) {
            list.add(new Question("What is the terminating condition in a recursive function called?", "Recursive Case", "Base Case", "Default Case", "Loop Condition", 1));
            list.add(new Question("What error occurs when a recursive function lacks a base case, resulting in infinite calls?", "NullPointerException", "StackOverflowError", "OutOfMemoryError", "DivideByZeroException", 1));
            list.add(new Question("Which data structure is used by the system internally to manage recursive function calls?", "Queue", "Stack (Call Stack)", "Heap", "Linked List", 1));
            list.add(new Question("What is the value of factorial(0) in recursive factorial definitions?", "0", "1", "-1", "undefined", 1));
            list.add(new Question("What is recursion?", "A loop that runs forever", "A function that calls itself", "A method to partition arrays", "A dynamic database query", 1));
        } else if ("medium".equals(diff)) {
            list.add(new Question("What is the time complexity of the recursive Fibonacci sequence calculation (without memoization)?", "O(N)", "O(log N)", "O(2^N) / O(1.618^N)", "O(N^2)", 2));
            list.add(new Question("What is the space complexity of recursive Fibonacci of N (without memoization) due to the call stack?", "O(1)", "O(N)", "O(2^N)", "O(log N)", 1));
            list.add(new Question("What is tail recursion?", "Recursive call is the first statement", "Recursive call is the last statement / operation before returning", "Recursive call occurs twice", "Recursive call has no parameters", 1));
            list.add(new Question("Why is tail recursion optimized by some compilers?", "Because it runs parallelly", "It reuse the current stack frame, reducing memory usage to O(1) space", "It avoids base cases", "It runs in O(1) time", 1));
            list.add(new Question("What is the time complexity to solve the Tower of Hanoi problem for N disks?", "O(N)", "O(2^N - 1)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("How many disks are moved in each step of the Tower of Hanoi?", "1", "2", "3", "N", 0));
            list.add(new Question("What is the space complexity of Depth-First Search on a tree of depth D?", "O(1)", "O(D) due to recursion stack", "O(N)", "O(D^2)", 1));
            list.add(new Question("What technique stores recursive function results to optimize time complexity?", "Garbage Collection", "Memoization / Caching", "Partitioning", "Paging", 1));
            list.add(new Question("What is the relationship between recursion and iteration?", "Recursion is always faster", "Any recursive algorithm can be solved iteratively using an explicit stack", "Iteration requires more memory", "Recursion does not use memory", 1));
            list.add(new Question("What is indirect recursion?", "Function calls itself directly", "Function A calls function B, which calls function A", "Recursion without base case", "Recursion with tail optimization", 1));
        } else { // hard
            list.add(new Question("What is the time complexity of the recursive Merge Sort algorithm on N elements?", "O(N^2)", "O(N log N)", "O(N)", "O(2^N)", 1));
            list.add(new Question("What is the space complexity of the recursive Quick Sort algorithm in the worst case (due to call stack)?", "O(1)", "O(N)", "O(log N)", "O(N^2)", 1));
            list.add(new Question("What is the time complexity of generating all permutations of a string of length N recursively?", "O(N!)", "O(2^N)", "O(N^2)", "O(N^N)", 0));
            list.add(new Question("What is the time complexity of the recursive Backtracking algorithm for the N-Queens problem?", "O(N!) / O(N^N)", "O(2^N)", "O(N^2)", "O(N log N)", 0));
            list.add(new Question("Which recursion variant uses a divide-and-conquer strategy to find the closest pair of points?", "Binary Search", "Closest Pair of Points Algorithm", "QuickSort", "Karatsuba Multiplication", 1));
            list.add(new Question("What is the time complexity of the Karatsuba multiplication algorithm for multiplying two N-digit numbers recursively?", "O(N^2)", "O(N^1.585) / O(N^log2(3))", "O(N log N)", "O(N^3)", 1));
            list.add(new Question("What is the time complexity of finding all subsets of a set of size N recursively?", "O(N)", "O(2^N)", "O(N^2)", "O(N!)", 1));
            list.add(new Question("What is the space complexity of tail recursive functions in compilers that do not support Tail Call Optimization (like standard Java)?", "O(1)", "O(N) (stack frames are still created)", "O(N^2)", "O(log N)", 1));
            list.add(new Question("Which programming paradigm is heavily dependent on recursion instead of loops?", "Object-Oriented Programming", "Functional Programming", "Procedural Programming", "Imperative Programming", 1));
            list.add(new Question("In the Ackermann function A(m, n), what is the time complexity / rate of growth?", "Extremely fast growing, non-primitive recursive", "Polynomial", "Exponential", "Logarithmic", 0));
            list.add(new Question("What is the worst-case space complexity of solving the Sudoku puzzle using backtracking?", "O(N^2)", "O(81) / O(1) constant recursive depth", "O(9^N)", "O(N log N)", 1));
            list.add(new Question("What is the time complexity of the Strassen's matrix multiplication algorithm?", "O(N^3)", "O(N^2.807)", "O(N^2)", "O(N log N)", 1));
            list.add(new Question("What is the recursion relation for the Master Theorem case T(T(N)) = 2T(N/2) + O(N)?", "T(N) = O(N log N)", "T(N) = O(N)", "T(N) = O(N^2)", "T(N) = O(log N)", 0));
            list.add(new Question("What is the recursion relation for binary search?", "T(N) = T(N/2) + O(1)", "T(N) = 2T(N/2) + O(1)", "T(N) = T(N-1) + O(1)", "T(N) = 2T(N/2) + O(N)", 0));
            list.add(new Question("What is the time complexity of the flood fill algorithm recursively on an M x N grid?", "O(M * N)", "O(M + N)", "O((M*N) log(M*N))", "O(1)", 0));
        }
    }
}
