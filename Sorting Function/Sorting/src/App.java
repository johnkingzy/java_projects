/*
When size of array is 1000
    Insertion Sort 7 milliseconds
    Arrays.sort 0 milliseconds

When size of array is 10,000
    Insertion Sort 39 milliseconds
    Arrays.sort 4 milliseconds

When size of array is 100,000
    Insertion Sort 4806 milliseconds
    Arrays.sort 50 milliseconds
*/

import java.util.Arrays;

public class App {

    public static void main(String[] args) throws Exception {
        final int sizeOfArr = 1000;
        int[] arrOne = new int[sizeOfArr];
        int[] arrTwo = new int[sizeOfArr];

        for (int i = 0; i < sizeOfArr; i++) {
            int randomValue = (int) (Integer.MAX_VALUE * Math.random());
            arrOne[i] = randomValue;
            arrTwo[i] = randomValue;
        }

        calculateInsertionSortingTime(arrOne);
        calculateArrSortingTime(arrTwo);
    }

    static void calculateArrSortingTime(int[] Data) {
        long startTime = System.currentTimeMillis();
        Arrays.sort(Data);
        long runTime = System.currentTimeMillis() - startTime;
        System.out.println("Arrays.sort " + runTime + " milliseconds");
    }

    static void calculateInsertionSortingTime(int[] Arr) {
        long startTime = System.currentTimeMillis();
        insertionSort(Arr);
        long runTime = System.currentTimeMillis() - startTime;
        System.out.println("Insertion Sort " + runTime + " milliseconds");
    }

    static void insertionSort(int[] A) {
        // Sort the array A into increasing order.
        int itemsSorted;
        for (itemsSorted = 1; itemsSorted < A.length; itemsSorted++) {
            int temp = A[itemsSorted];
            int loc = itemsSorted - 1;

            while (loc >= 0 && A[loc] > temp) {
                A[loc + 1] = A[loc]; // Bump item from A[loc] up to loc+1.
                loc = loc - 1; // Go on to next location.
            }
            A[loc + 1] = temp; // Put temp in last vacated space. }
        }

    }
}
