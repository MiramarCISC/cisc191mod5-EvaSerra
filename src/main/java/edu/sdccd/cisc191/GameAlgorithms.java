package edu.sdccd.cisc191;

import java.util.Deque;
import java.util.ArrayDeque;

/**
 * Module 5 Lab: Recursion + Algorithms
 *
 * Reflection Questions:
 * 1. What is the base case for your recursive binary search?
 *      The base case is that the list is empty or that the value is found.
 * 2. Why is recursion natural for the bracket tree?
 *      Because it matches the shape of recursive data structure, each
 *      branch is a reduced version of the whole tree.
 * 3. Why might the iterative tile-counting method be safer on a very large map?
 *      To avoid a stack-overflow error.
 * 4. Which problems in this lab felt more natural with loops, and which felt more natural with recursion?
 *      Binary search felt more natural with loops; while the bracket tree and the
 *      tile counter felt more natural with recursion.
 */
public class GameAlgorithms {

    /**
     * Searches a sorted array of match IDs recursively.
     *
     * @param sortedMatchIds sorted in ascending order
     * @param target the match ID to find
     * @return index of target, or -1 if not found
     */
    public static int findMatchRecursive(int[] sortedMatchIds, int target) {
        // Calls a recursive helper method.
       return findMatchRecursiveHelper(sortedMatchIds, target, 0, sortedMatchIds.length - 1);
    }

    /**
     * Helper method for recursive binary search.
     *
     * @param sortedMatchIds sorted in ascending order
     * @param target the match ID to find
     * @param low starting index of the current search range
     * @param high ending index of the current search range
     * @return index of target, or -1 if not found
     */
    private static int findMatchRecursiveHelper(int[] sortedMatchIds, int target, int low, int high) {
        if (low > high) { //Checks if empty
            return -1;
        } else {
            int middle = low + (high - low) / 2; // avoids overflow in larger arrays
            if (target == sortedMatchIds[middle]){
                return middle;
            } else if (target < sortedMatchIds[middle]){
                return findMatchRecursiveHelper(sortedMatchIds, target, low, middle - 1);
            } else { //Value must be target > sortedMatchIds[middle]
                return findMatchRecursiveHelper(sortedMatchIds, target, middle + 1, high);
            }
        }
    }

    /**
     * Searches a sorted array of match IDs iteratively.
     *
     * @param sortedMatchIds sorted in ascending order
     * @param target the match ID to find
     * @return index of target, or -1 if not found
     */
    public static int findMatchIterative(int[] sortedMatchIds, int target) {
        // TODO: Implement iterative binary search with a loop.
        int low = 0;
        int high = sortedMatchIds.length - 1;

        while (low <= high) { //while not empty
            int middle = (low + high)/2;

            if (target == sortedMatchIds[middle]) {
                return middle;
            } else if (target < sortedMatchIds[middle]) {
                high = middle - 1;
            } else { //Value must be target > sortedMatchIds[middle]
                low = middle + 1;
            }
        }
        return -1;
    }

    /**
     * Counts connected walkable tiles recursively.
     * Walkable tiles are represented by '.'.
     * Blocked tiles can be any other character.
     *
     * This method should count the size of the connected region starting at (startRow, startCol).
     * Count only vertical and horizontal neighbors, not diagonals.
     *
     * @param map mutable map of tiles
     * @param startRow starting row
     * @param startCol starting column
     * @return number of connected walkable tiles
     */
    public static int countConnectedTilesRecursive(char[][] map, int startRow, int startCol) {

        if (isOutOfBounds(map,startRow, startCol)) return 0; //Checks if in bounds

        if (map[startRow][startCol] != '.') return 0; //Checks if already visited or not walkable
        // check bounds before this line to ensure both startRow or startCol were valid, might cause error

        map[startRow][startCol] = 'v'; //has been visited
        int count = 1;
        count += countConnectedTilesRecursive(map,startRow - 1, startCol);//down
        count += countConnectedTilesRecursive(map,startRow + 1, startCol);//up
        count += countConnectedTilesRecursive(map, startRow, startCol - 1);//left
        count += countConnectedTilesRecursive(map, startRow, startCol + 1);//right
        return count;
    }


    /**
     * Counts connected walkable tiles iteratively using an explicit stack.
     *
     * @param map mutable map of tiles
     * @param startRow starting row
     * @param startCol starting column
     * @return number of connected walkable tiles
     */
    public static int countConnectedTilesIterative(char[][] map, int startRow, int startCol) {
        //  iterative flood-fill / connected tile counting.
            if (map[startRow][startCol] != '.') { //Already visited/not walkable
                return 0;
            }

            int count = 0;
            Deque<CellPosition> stack = new ArrayDeque<>(); //Creates stack
            pushNeighbor(stack, startRow, startCol); //Adds starting position to stack

            while (!stack.isEmpty()) /*** strength: using stack is good for large recursion on maps ***/ {
                    CellPosition current = stack.pop(); //removes current position from stack
                    int row = current.row();
                    int col = current.col();

                    if (isOutOfBounds(map, row, col)) continue; //Checks bounds
                    if (map[row][col] != '.') continue; //Checks visited/not walkable

                    map[row][col] = 'v';//Marks visited
                    count++;

                    pushNeighbor(stack, row - 1, col); // adds up to the stack
                    pushNeighbor(stack, row + 1, col); // down
                    pushNeighbor(stack, row, col - 1); // left
                    pushNeighbor(stack, row, col + 1); // right
            }

            return count;
        }

    /**
     * Returns true if the tournament bracket contains a match with the given target name.
     * This public method should call a recursive helper.
     *
     * @param root root of the bracket tree
     * @param target match name to search for
     * @return true if found, false otherwise
     */
    public static boolean containsMatch(BracketNode root, String target) {
        // calls a helper method.
        return containsMatchHelper(root, target);
    }

    /**
     * Helper method for recursive bracket tree search.
     *
     * @param node current node
     * @param target match name to search for
     * @return true if found, false otherwise
     */
    private static boolean containsMatchHelper(BracketNode node, String target) {
        //recursive tree search.
        if (node == null) return false; //checks if empty

        if(node.getMatchName().equals(target)) { //if it's the same returns it true
            return true;
        } else {
            //Runs both sides of the bracket returns true if either of them contains it
            // better to call helper directly
            return containsMatchHelper(node.getLeft(), target) ||
            containsMatchHelper(node.getRight(), target);
        }
    }

    /**
     * Optional utility students may use if they want to avoid repeating bounds checks.
     */
    public static boolean isOutOfBounds(char[][] map, int row, int col) {
        return row < 0 || row >= map.length || col < 0 || col >= map[row].length;
    }

    /**
     * Optional utility students may use in the iterative flood-fill.
     */
    public static void pushNeighbor(Deque<CellPosition> stack, int row, int col) {
        stack.push(new CellPosition(row, col));
    }
}
