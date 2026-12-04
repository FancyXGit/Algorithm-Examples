package cn.fancyflow.sort;

import java.util.Comparator;

/**
 * 选择排序<p>
 *
 * 对于数组中的每个元素，自它开始找到它之后的最小的元素（可能是它自己），然后与它交换位置<p>
 *
 * 排序是不稳定的。例如{@code [2a, 2b, 1]}第一轮排序交换{@code 2a}和{@code 1}之后变为{@code [1, 2b, 2a]}，两个{@code 2a}和{@code 2b}位置变化<p>
 */
public class Selection {

    private Selection(){

    }
    
    /**
     * 做选择排序，要求参数{@code array}或者参数的父类实现{@code Comparable<T>}接口
     *
     * @param array 要排序的数组
     */
    public static <T extends Comparable<? super T>> void sort(T[] array){
        int length = array.length;
        // 对于数组中的每一个元素，找出其之后的最小值，然后与它交换位置
        for (int i = 0; i < length; i++){
            // 这里包含自己，如果自己就是最小的，那么自己和自己交换不变
            int min = findMin(array, i);
            swap(array, i, min);
        }
    }

    /**
     * 选择排序，不要求参数实现{@code Comparable<T>}接口
     * @param array 排序数组
     * @param cmp 比较器
     */
    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        int length = array.length;
        for (int i = 0; i < length; i++){
            int min = findMin(array, i, cmp);
            swap(array, i, min);
        }
    }

    private static <T extends Comparable<? super T>> int findMin(T[] array, int start){
        T min_value = array[start];
        int min = start;
        for (int i = start + 1; i < array.length; i++){
            if (array[i].compareTo(min_value) < 0){
                // array[i] < min_value
                // 找到了更小的
                min_value = array[i];
                min = i;
            }
        }
        return min;
    }

    private static <T> int findMin(T[] array, int start, Comparator<? super T> cmp){
        T min_value = array[start];
        int min = start;
        for (int i = start + 1; i < array.length; i++){
            if (cmp.compare(array[i], min_value) < 0){
                // array[i] < min_value
                min_value = array[i];
                min = i;
            }
        }
        return min;
    }

    private static <T> void swap(T[] array, int idx1, int idx2){
        T temp = array[idx2];
        array[idx2] = array[idx1];
        array[idx1] = temp;
    }
}
