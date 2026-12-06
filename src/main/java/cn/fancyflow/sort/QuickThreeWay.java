package cn.fancyflow.sort;

import java.util.Arrays;
import java.util.Comparator;

public class QuickThreeWay {

    private QuickThreeWay(){}

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        recursiveSort(array, cmp, 0, array.length - 1);
    }

    private static <T> void recursiveSort(T[] array, Comparator<? super T> cmp, int low, int high){
        if (high - low <= 0){
            return;
        }
        Range r = partition(array, cmp, low, high);
        recursiveSort(array, cmp, low, r.x - 1);
        recursiveSort(array, cmp, r.y + 1, high);
    }

    private static <T> Range partition(T[] array, Comparator<? super T> cmp, int low, int high){
        // 不变式
        // [low, lt) < ref
        // [lt, i) = ref
        // [i, gt] unchecked
        // (gt, high] > ref
        T ref = array[low];
        int lt = low;
        int i = low + 1;
        int gt = high;
        // 初始条件满足不变式
        // i 向前读，分三种情况
        // 1. array[i] < ref: swap(i, lt); i++; lt++;
        // 2. array[i] = ref: i++;
        // 3. array[i] > ref: swap(i, gt); gt--;(不加i，换过来的元素还要判断)
        while (i <= gt){
            if (less(array[i], ref, cmp)){
                swap(array, i, lt);
                lt++;
                i++;
            }else if (greater(array[i], ref, cmp)){
                swap(array, i, gt);
                gt--;
            }else{
                i++;
            }
        }
        return new Range(lt, gt);
    }

    private static <T> boolean less(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) < 0;
    }

    private static <T> boolean greater(T a, T b, Comparator<? super T> cmp){
        return cmp.compare(a, b) > 0;
    }

    private static <T> void swap(T[] array, int idx1, int idx2){
        T temp = array[idx1];
        array[idx1] = array[idx2];
        array[idx2] = temp;
    }

    private record Range(int x, int y){}
}
