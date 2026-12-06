package cn.fancyflow.sort;

import java.util.Comparator;

/**
 * <p>插入排序</p>
 *
 * <p>对于一个数组，从第二个元素开始，从后遍历数组。<br>
 * 遍历过程中，对于被遍历的元素，如果自己比前面的元素小，那么就交换；<br>
 * 交换之后再次检查是否比前面小，如果是则继续交换。<br>
 * 循环步骤，直到自己比前面的元素大于等于，或者到了数组头部尽头</p>
 *
 * <p>时间复杂度O(n^2)</p>
 *
 * <p>插入排序是稳定的，因为每次交换到相同元素都会终止，保证了相同元素的相对顺序不变</p>
 */
public class Insertion {

    private Insertion(){

    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        // 从第二个元素开始
        for (int i = 1; i < array.length; i++){
            int j = i;
            // 插入步骤，依次查看自己是不是比前面的元素更小
            // 如果自己更小，交换两个元素，自己到更前面，直到自己前面的元素比自己小，或者到数组头部
            while (j >= 1 && less(array[j], array[j - 1])){
                swap(array, j - 1, j);
                j--;
            }
        }
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        // 从第二个元素开始
        for (int i = 1; i < array.length; i++){
            int j = i;
            // 插入步骤，依次查看自己是不是比前面的元素更小
            // 如果自己更小，交换两个元素，自己到更前面，直到自己前面的元素比自己小，或者到数组头部
            while (j >= 1 && less(array[j], array[j - 1], cmp)){
                swap(array, j - 1, j);
                j--;
            }
        }
    }

    /**
     * 普通插入排序，排序{@code [low, high]}左闭右闭的区域
     * 给快速排序和归并排序的小数组使用
     */
    static <T> void insertionSort(T[] array, int low, int high, Comparator<? super T> cmp){
        for (int i = low + 1; i <= high; i++){
            int j = i;
            while (j > low && less(array[j], array[j - 1], cmp)){
                swap(array, j, j - 1);
                j--;
            }
        }
    }

    private static <T extends Comparable<? super T>> boolean less(T a, T b){
        return a.compareTo(b) < 0;
    }

    private static <T> boolean less(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) < 0;
    }

    private static <T> void swap(T[] array, int idx1, int idx2){
        T temp = array[idx1];
        array[idx1] = array[idx2];
        array[idx2] = temp;
    }
}
