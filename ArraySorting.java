import java.util.*;
import java.io.*;

public class ArraySorting {
    private static final Random rand = new Random();

    public static void main(String [] args) throws IOException{
        int [] sizes = {50, 500, 1000, 2000, 5000, 10000};
        int trials = 20;

        FileWriter writer = new FileWriter("results.csv");
        writer.write("Algorithm,Size,Time(ns)\n");

        ArraySorting sorter = new ArraySorting();

        for(int size: sizes){
            long insTotal = 0;
            long mergeTotal = 0;
            long heapTotal = 0;

            long qNoCut = 0;
            long q10 = 0;
            long q50 = 0;
            long q200 = 0;

            for(int t=0; t<trials+1; t++){
                if(t==0)
                    continue;

                int [] base = generateArray(size);

                //insertion sort
                int [] insArr = copy(base);
                long start = System.nanoTime();
                insertionSort(insArr, 0, insArr.length-1);
                long end = System.nanoTime();
                insTotal += (end - start);

                //merge sort
                int [] merArr = copy(base);
                start = System.nanoTime();
                sorter.mergeSort(merArr, 0, merArr.length-1);
                end = System.nanoTime();
                mergeTotal += (end - start);

                //heap sort
                int [] heapArr = copy(base);
                start = System.nanoTime();
                sorter.heapsort(heapArr);
                end = System.nanoTime();
                heapTotal += (end - start);

                //regular quick sort
                int [] qArr = copy(base);
                start = System.nanoTime();
                quickSortNoCutoff(qArr);
                end = System.nanoTime();
                qNoCut += (end - start);

                //quick sort cutoff 10
                int [] qArr10 = copy(base);
                start = System.nanoTime();
                quickSortCutoff(qArr10, 10);
                end = System.nanoTime();
                q10 += (end - start);

                //quick sort cutoff 50
                int [] qArr50 = copy(base);
                start = System.nanoTime();
                quickSortCutoff(qArr50, 50);
                end = System.nanoTime();
                q50 += (end - start);

                //quick sort cutoff 200
                int [] qArr200 = copy(base);
                start = System.nanoTime();
                quickSortCutoff(qArr200, 200);
                end = System.nanoTime();
                q200 += (end - start);
            }

            long insAvg = insTotal / trials;
            long mergeAvg = mergeTotal / trials;
            long heapAvg = heapTotal / trials;

            long q0Avg = qNoCut / trials;
            long q10Avg = q10 / trials;
            long q50Avg = q50 / trials;
            long q200Avg = q200 / trials;

            //write to csv
            write(writer, "Insertion", size, insAvg);
            write(writer, "Merge", size, mergeAvg);
            write(writer, "Heap", size, heapAvg);

            write(writer, "Quick_NoCutoff", size, q0Avg);
            write(writer, "Quick_10", size, q10Avg);
            write(writer, "Quick_50", size, q50Avg);
            write(writer, "Quick_200", size, q200Avg);

            //output
            printResults(size,
                    insAvg, mergeAvg, heapAvg,
                    q0Avg, q10Avg, q50Avg, q200Avg);

        }

        writer.close();
        System.out.println("results.csv created successfully");
    }

    public static void printResults(int size,long ins, long merge, long heap,long q0, long q10, long q50, long q200) {

        System.out.println("\nSIZE: " + size + " ");

        System.out.println("Insertion       : " + ins + " ns");
        System.out.println("Merge           : " + merge + " ns");
        System.out.println("Heap            : " + heap + " ns");

        System.out.println("Quick (no cut)  : " + q0 + " ns");
        System.out.println("Quick (10)      : " + q10 + " ns");
        System.out.println("Quick (50)      : " + q50 + " ns");
        System.out.println("Quick (200)     : " + q200 + " ns");

        System.out.println(" ");
    }

    //array generate 

    public static int [] generateArray(int size){
        int [] array = new int[size];
        for(int i=0; i<size; i++){
            array[i] = rand.nextInt(100000);
        }
        return array;
    }

    public static int [] copy(int[] array){
        return Arrays.copyOf(array, array.length);
    }

    public static void write(FileWriter writer, String name, int size, long time) throws IOException {
        writer.write(name + "," + size + "," + time + "\n");
    }

    //insertion sort
    public static void insertionSort(int[] dataArray, int left, int right) {
        int j;
        for (int p = left + 1; p <= right; p++) {
            int temp = dataArray[p];
            for (j = p; j > left && temp < dataArray[j - 1]; j--) {
                dataArray[j] = dataArray[j - 1];
            }
            dataArray[j] = temp;
        }
    }
    
    //merge sort
    public void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    public void merge(int[] arr, int left, int mid, int right) {
        int[] temp = new int[right - left + 1];

        int i = left, j = mid + 1, k = 0;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]){
                temp[k] = arr[i];
                k++;
                i++;
            }
            else{   
                temp[k] = arr[j];
                k++;
                j++;
            }
        }

        while (i <= mid){ 
            temp[k] = arr[i];
            k++;
            i++;
        }
        while (j <= right){ 
            temp[k] = arr[j];
            k++;
            j++;
        }

        for (i = left; i <= right; i++) {
            arr[i] = temp[i - left];
        }
    }

    //regular quick sort
    public static void quickSortNoCutoff(int[] arr) {
        quickSort(arr, 0, arr.length - 1, -1);
    }

    //quick sort with cutoff
    public static void quickSortCutoff(int[] arr, int cutoff) {
        quickSort(arr, 0, arr.length - 1, cutoff);
    }

    //quick sort
    private static void quickSort(int[] arr, int left, int right, int cutoff) {

        if (cutoff >= 0 && (right - left + 1) <= cutoff) {
            insertionSort(arr, left, right);
            return;
        }

        if (left+1 <= right) {
            int pivot = partition(arr, left, right);
            quickSort(arr, left, pivot - 1, cutoff);
            quickSort(arr, pivot + 1, right, cutoff);
        }
    }

    private static int partition(int[] arr, int left, int right) {
        int pivot = arr[right];
        int i = left - 1;

        for (int j = left; j < right; j++) {
            if (arr[j] <= pivot) {
                swap(arr, ++i, j);
            }
        }

        swap(arr, i + 1, right);
        return i + 1;
    }

    //heap sort
    public void heapsort(int[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--)
            percDown(a, i, a.length);

        for (int i = a.length - 1; i > 0; i--) {
            swap(a, 0, i);
            percDown(a, 0, i);
        }
    }

    public void percDown(int[] a, int i, int n) {
        int temp = a[i];

        while (2 * i + 1 < n) {
            int child = 2 * i + 1;

            if (child + 1 < n && a[child] < a[child + 1])
                child++;

            if (temp < a[child]) {
                a[i] = a[child];
                i = child;
            } else 
                break;
        }

        a[i] = temp;
    }

    //swap
    public static void swap(int[] arr, int i, int j) {
        int t = arr[i];
        arr[i] = arr[j];
        arr[j] = t;
    }
}