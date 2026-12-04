package cn.fancyflow.sort;

import java.util.Comparator;


/**
 * <p>希尔排序</p>
 *
 * <p>设置若干间隔，例如{@code h_n = 3 * n + 1}(要求最后能取到1)<br>
 * 对于每个h，间隔h取数得到若干子数组，例如{@code [i, i + h, i + 2h, ...]}<br>
 * 之后对每个子数组做插入排序，使得子数组有序<br>
 * 一般而言，先插入相同项的元素，例如{@code h, h + 1, h + 2, ...}都是对应子数组的第1项，所有子数组插入完毕之后，再插入每一个的下一项<br>
 * 最后h到1做普通插入排序保证有序，由于数组大部分有序所以排序很快</p>
 *
 * <p>希尔排序不稳定，因为在排序子数组的过程中交换时可能越过相同的不在此子数组的元素</p>
 */
public class Shell {

    private Shell(){

    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        int h = 1;
        // 得到小于n的h，也就是子数列的元素间隔
        // h_prev < n / 3则h = h_prev * 3 + 1 < n + 1, 即h <= n
        while (h < array.length / 3) {
            h = h * 3 + 1; // 1, 4, 13, 40, 121, 364
        }
        while (h >= 1){
            // 这里实际上是先把每一个子数组的第k个元素插入到对应的位置
            // 处理好所有子数组之后，再处理相同子数组的第k + 1个元素
            // 一共有h个子数组，i加了h之后才回到之前的子数组
            // 例如i = h和i = 2h排序的子数组一致
            for (int i = h; i < array.length; i++){
                // j表示要插入的位置
                int j = i;
                T target = array[j];
                // 一个循环同时将元素往后移，最后插入
                // 教材使用的是逐项交换，我这里做了改进
                while (j >= h && less(target, array[j - h], cmp)){
                    // array[j - h] > target，应该后移
                    array[j] = array[j - h];
                    j -= h;
                }
                array[j] = target;
            }

            // 缩小间隔，再循环
            h /= 3;
        }
    }

    private static <T> boolean less(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) < 0;
    }
}
