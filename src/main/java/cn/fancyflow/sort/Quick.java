package cn.fancyflow.sort;

import java.util.Comparator;

public class Quick {

    private static final int CUTOFF = 8;

    private Quick(){}

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp){
        sortHelper(array, cmp, 0, array.length - 1);
    }

    /**
     * <p>递归排序辅助函数</p>
     *
     * <p>对{@code [low, high]}进行递归的快速排序</p>
     */
    private static <T> void sortHelper(T[] array, Comparator<? super T> cmp, int low, int high){
        if (high - low <= 0){
            return;
        }
        if (high - low <= CUTOFF){
            Insertion.insertionSort(array, low, high, cmp);
            return;
        }
        int mid = partition(array, cmp, low, high);
        sortHelper(array, cmp, low, mid - 1);   // 必须mid-1排除mid自己，否则永久递归
        sortHelper(array, cmp, mid + 1, high);
    }

    /**
     * <p>切分函数</p>
     *
     * <p>以数组中的第一个元素为基准，使得切分后其前面的元素小于等于它，后面的元素大于等于它</p>
     *
     * <p>数组范围是{@code [start, end]}左闭右闭</p>
     *
     * @return 返回基准元素的索引
     */
    private static <T> int partition(T[] array, Comparator<? super T> cmp, int start, int end){
        T ref = array[start];
        int i = start + 1;
        int j = end;

        // 不变式
        // 每次循环开始都成立
        // [start, i) <= ref;
        // (j, end] >= ref
        // 初始状态成立

        while (true){
            // 每次看到array[i]<ref，都将i++
            // 不变式成立
            while (i <= end && less(array[i], ref, cmp)){
                i++;
            }
            // 退出时array[i]>=ref

            // 每次看到array[j]>ref，都将j--
            // 不变式成立
            while (j >= start && greater(array[j], ref, cmp)){  // j >= start多余，因为array[0]=ref
                j--;
            }
            // 退出时array[j]<=ref
            // 两个循环遇到等于都停下交换，避免相同元素过多堆积到同一侧

            if (i >= j){
                // 索引交错退出
                break;
            }

            // 此时[start, i)<=ref且array[i]>=ref
            // (j, end]>=ref且array[j]<=ref
            // 交换i与j然后各自加减，不变式成立
            swap(array, i, j);
            i++;
            j--;
        }

        // 注意退出时，i>=j
        // [start, i)<=ref且array[i]>=ref
        // (j, end]>=ref且array[j]<=ref
        // 由j<=i得[start, j] <= ref；又(j, end]>=ref
        // 故array[j]<=ref;交换j和start不变式成立
        swap(array, start, j);
        // 交换后[start, j)<=ref, array[j]=ref; (j, end]>=ref

        // i只能得出[start,i)<=ref;[i, end]>=ref
        // array[i]>=ref交换后可能出错，因此不能交换i
        return j;
    }

    /**
     * 小于
     */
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


}
