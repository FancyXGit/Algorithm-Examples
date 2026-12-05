package cn.fancyflow.sort;

import edu.princeton.cs.algs4.StdOut;

import java.util.Arrays;
import java.util.Comparator;

/**
 * <p>自底向上的归并排序</p>
 *
 * 去除了递归的反复的函数调用，同时代码更直观
 */
public class MergeBU {
    private MergeBU(){}

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        @SuppressWarnings("unchecked")
        T[] buf = (T[])new Object[array.length];
        // size: 半宽
        for (int size = 1; size < array.length; size *= 2){
            for (int low = 0; low + size < array.length; low += 2 * size){
                // 条件low + size < array.length保证mid不越界
                int mid = low + size - 1;
                int high = Math.min(low + 2 * size - 1, array.length - 1);
                // 两个数组：[low, mid];[mid + 1, high]
                mergeArray(array, buf, low, mid, high, cmp);
            }
        }
    }


    /**
     * {@code [low, mid]}与{@code [mid + 1, high]}
     */
    private static <T> void mergeArray(T[] array, T[]buf, int low, int mid, int high, Comparator<? super T> cmp){
        System.arraycopy(array, low, buf, low, high + 1 - low);

        int i = low;
        int j = mid + 1;
        for (int k = low; k <= high; k++){
            if (i > mid){
                // 前半部分已完毕，只拷贝后半部分
                array[k] = buf[j++];
            }else if (j > high){
                // 后半部分已完成
                array[k] = buf[i++];
            }else if (cmp.compare(buf[i], buf[j]) <= 0){
                // buf[i] <= buf[j]
                // 选择前半部分
                // 等号使得元素相等时前面的优先进入，保持稳定性
                array[k] = buf[i++];
            }else{
                array[k] = buf[j++];
            }
        }
    }

    public static void main(String[] args) {
        Integer[] array = new Integer[]{1,3,5,7,9,2,4,6,8,10};
        Integer[] buf = new Integer[array.length];
        mergeArray(array, buf, 0, 4, array.length - 1, Comparator.naturalOrder());
        System.out.println(Arrays.toString(array));
    }
}
