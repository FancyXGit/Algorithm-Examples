package cn.fancyflow.sort;

import java.util.Comparator;

public class Merge {

    private static final int CUTOFF = 15;

    private Merge(){

    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        @SuppressWarnings("unchecked")
        T[] buf = (T[])new Object[array.length];
        sortHelper(array, cmp, 0, array.length - 1, buf);
    }

    /**
     * 归并排序的辅助递归函数<br>
     * 排序{@code [low, high]}左闭右闭的区域
     * @param low 数组头部
     * @param high 数组尾部({@code array[high]}为最后一位)
     */
    private static <T> void sortHelper(T[] array, Comparator<? super T> cmp, int low, int high, T[] buf){
        // 小于等于防止空数组无限递归
        if (high <= low){
            return;
        }
        // 优化：数组长度较小时直接插入排序
        if (high - low + 1 <= CUTOFF){
            insertionSort(array, low, high, cmp);
            return;
        }
        // high == low + 1时mid = low; mid + 1 = high
        int mid = (low + high) / 2;
        sortHelper(array, cmp, low, mid, buf);
        sortHelper(array, cmp, mid + 1, high, buf);
        mergeArray(array, low, mid, high, cmp, buf);
    }

    /**
     * 合并两个有序的升序数组，分别是{@code [low, mid]}与{@code [mid + 1, high]}；左闭右闭<br>
     * 合并后变为有序的大数组
     *
     * @param buf 与{@code array}一样长度的数组，提前分配好传给方法
     */
    private static <T> void mergeArray(T[] array, int low, int mid, int high, Comparator<? super T> cmp, T[] buf){
        // 优化：数组已有序直接返回
        if (!less(array[mid + 1], array[mid], cmp)){
            // array[mid] <= array[mid + 1]
            return;
        }
        // 复制数组中需要归并的部分
        System.arraycopy(array, low, buf, low, high + 1 - low);
        // 开始归并
        // 在这里buf不变，而array会被归并
        int ptr1 = low; // 低数组
        int ptr2 = mid + 1; // 高数组
        int k = low;   // 目的地

        while (ptr1 <= mid && ptr2 <= high){
            if (less(buf[ptr2], buf[ptr1], cmp)){
                // buf[ptr2] < buf[ptr1]
                array[k] = buf[ptr2];
                ptr2++;
                k++;
            }else{
                // buf[ptr1] <= buf[ptr2]
                // 等于情况放到这里，使得相同元素的时候优先选择前面的，保证稳定性
                array[k] = buf[ptr1];
                ptr1++;
                k++;
            }
        }

        // 完成剩余的元素
        while (ptr1 <= mid){
            array[k] = buf[ptr1];
            ptr1++;
            k++;
        }
        // 只需要拷贝左半边未完成的，因为右半边的即使没完成，对应位置和原数组也完全一致，无需拷贝
    }

    private static <T> boolean less(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) < 0;
    }


    /**
     * 普通插入排序，排序{@code [low, high]}左闭右闭的区域
     */
    private static <T> void insertionSort(T[] array, int low, int high, Comparator<? super T> cmp){
        for (int i = low + 1; i <= high; i++){
            int j = i;
            while (j > low && less(array[j], array[j - 1], cmp)){
                swap(array, j, j - 1);
                j--;
            }
        }
    }

    private static <T> void swap(T[] array, int idx1, int idx2){
        T temp = array[idx1];
        array[idx1] = array[idx2];
        array[idx2] = temp;
    }

}
