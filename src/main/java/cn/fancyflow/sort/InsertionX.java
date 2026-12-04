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
        // 从第二个元素开始
        for (int i = 1; i < array.length; i++){
            // 向前遍历数组，找到小于等于自己的元素
            T target = array[i];
            // 之所以写j = i然后比较array[j - 1]是为了和遍历到头j = 0的情况保持一致
            // 让j最后停到最后一个大于它的元素，就是它要放的位置
            int j = i;
            while (j > 0 && less(target, array[j - 1])){
                j--;
            }

            // 此时j = 0或者array[j - 1] <= target
            // 两种情况下j都是目的地
            for (int k = i; k > j; k--){
                array[k] = array[k - 1];
            }
            array[j] = target;
        }
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        // 从第二个元素开始
        for (int i = 1; i < array.length; i++){
            // 向前遍历数组，找到小于等于自己的元素
            T target = array[i];
            int j = i;
            while (j > 0 && less(target, array[j - 1], cmp)){
                j--;
            }

            // 此时j = 0或者array[j - 1] <= target
            // 两种情况下j都是目的地
            for (int k = i; k > j; k--){
                array[k] = array[k - 1];
            }
            array[j] = target;
        }
    }

    private static <T extends Comparable<? super T>> boolean less(T a, T b){
        return a.compareTo(b) < 0;
    }

    private static <T> boolean less(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) < 0;
    }

}
