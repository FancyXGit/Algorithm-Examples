package cn.fancyflow.sort;

import java.util.Comparator;

public class Merge {
    private Merge(){

    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        @SuppressWarnings("unchecked")
        T[] buf = (T[])new Object[array.length];
        SortHelper(array, cmp, 0, array.length - 1, buf);
    }

    /**
     * 归并排序的辅助递归函数<br>
     * 排序{@code [low, high]}左闭右闭的区域
     * @param low 数组头部
     * @param high 数组尾部({@code array[high]}为最后一位)
     */
    private static <T> void SortHelper(T[] array, Comparator<? super T> cmp, int low, int high, T[] buf){
        // 小于等于防止空数组无限递归
        if (high <= low){
            return;
        }
        // high == low + 1时mid = low; mid + 1 = high
        int mid = (low + high) / 2;
        SortHelper(array, cmp, low, mid, buf);
        SortHelper(array, cmp, mid + 1, high, buf);
        MergeArray(array, low, mid, high, cmp, buf);
    }

    /**
     * 合并两个有序的升序数组，分别是{@code [low, mid]}与{@code [mid + 1, high]}；左闭右闭<br>
     * 合并后变为有序的大数组
     *
     * @param buf 与{@code array}一样长度的数组，提前分配好传给方法
     */
    private static <T> void MergeArray(T[] array, int low, int mid, int high, Comparator<? super T> cmp, T[] buf){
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

}
