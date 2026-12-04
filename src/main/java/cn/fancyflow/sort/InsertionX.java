package cn.fancyflow.sort;

import java.util.Comparator;

/**
 * <p>快速插入的插入排序</p>
 *
 * <p>对于每个元素，直接找到需要插入到哪个位置，然后将该位置之后与该元素之间的元素向后移，之后将元素放入空出的位置上</p>
 */
public class InsertionX{

    private InsertionX(){

    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){

        // 数组中的元素是否交换过
        boolean exchanged = false;

        // 先把最小的元素移到第一位作为哨兵
        for (int i = array.length - 1; i > 0; i--){
            if (less(array[i], array[i - 1], cmp)){
                // array[i] < array[i - 1]，交换位置
                swap(array, i, i - 1);
                exchanged = true;
            }
            // 如果array[i - 1] <= array[i]，则不交换
            // 下一轮i--从前面那个元素开始
            // 这样同时保证了稳定性：相等时不交换，使得相同元素的位置不变
        }

        // 如果一次交换都没有，说明数组已经有序，直接退出，避免再做一次下面的有序时的O(n)操作
        if (!exchanged){
            return;
        }

        // 一次循环同时找出插入位置，并将元素向后移动
        for (int i = 2; i < array.length; i++){
            // 前面的排序已经保证了0和1有序，因此从2开始
            T target = array[i];
            int j = i;
            // j表示要插入的位置
            while (less(target, array[j - 1], cmp)){
                // target < array[j - 1]，说明可以插入前一位
                // 由于array[0]是最小值，不用担心越界
                array[j] = array[j - 1];
                j--;
            }
            // 最后array[j - 1] <= target，此时j就是要插入的位置，前一位元素小于等于自己
            array[j] = target;
        }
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
