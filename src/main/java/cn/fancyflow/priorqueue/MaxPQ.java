package cn.fancyflow.priorqueue;

import java.util.Arrays;
import java.util.Comparator;

public class MaxPQ<Key extends Comparable<? super Key>> {

    private static final int DEFAULT_CAPACITY = 8;

    // pq[0]弃用，完全二叉树索引从1开始
    private Key[] pq;
    // 数组中的元素个数，MaxPQ元素个数 = size - 1
    private int size;

    @SuppressWarnings("unchecked")
    public MaxPQ(){
        pq = (Key[])new Comparable[DEFAULT_CAPACITY];
        size = 1;
    }

    @SuppressWarnings("unchecked")
    public MaxPQ(int max){
        pq = (Key[])new Comparable[max + 1];
        size = 1;
    }

    @SuppressWarnings("unchecked")
    public MaxPQ(Key[] array){
        pq = (Key[])new Comparable[array.length + 1];
        System.arraycopy(array, 0, pq, 1, array.length);
        size = array.length + 1;
        for (int i = (size - 1) / 2; i >= 1; i--){
            // 如果左右孩子是排好的堆
            // 那么对父节点执行sink得到的新子堆也是排好的
            sink(i);
        }
    }

    public void insert(Key v){
        if (size == pq.length){
            resize(2 * pq.length);
        }

        pq[size] = v;
        swim(size);
        size++;
    }

    public Key max(){
        return pq[1];
    }

    public Key delMax(){
        // 与最后一个元素交换
        // 然后对根节点下沉
        Key res = pq[1];
        swap(1, size - 1);
        pq[size - 1] = null;
        size--;
        sink(1);

        // 动态扩容
        if (size < pq.length / 4 && pq.length >= DEFAULT_CAPACITY * 2){
            resize(pq.length / 2);
        }

        return res;
    }

    public boolean isEmpty(){
        return size == 1;
    }

    public int size(){
        return size - 1;
    }

    private void resize(int capacity){
        @SuppressWarnings("unchecked")
        Key[] newPQ = (Key[]) new Comparable[capacity];

        int newSize = Math.min(capacity, size);
        System.arraycopy(pq, 0, newPQ, 0, newSize); // 严格上来说索引为0的不用复制
        size = newSize;
        pq= newPQ;
    }

    // 上浮操作
    private void swim(int index){
        // index和父节点比较，如果更大则交换位置
        // index > 1到index=根结点时停止
        // 完全二叉树父节点索引index / 2
        while (index > 1 && less(index / 2, index)){
            swap(index / 2, index);
            index = index / 2;
        }
    }

    // 下沉操作
    private void sink(int index){
        // index和左右孩子比较
        // 选择左右孩子中最大的交换
        while (index <= (size - 1) / 2){ // size - 1最后的元素，(size - 1) / 2最后一个父节点
            int maxChild = maxChildIndex(index);
            if (less(index, maxChild)){
                swap(index, maxChild);
                index = maxChild;
            }else{
                // 与孩子值相同也退出
                break;
            }
        }
    }

    /**
     * pq[i] < pq[j] return true
     */
    private boolean less(int i, int j){
        return pq[i].compareTo(pq[j]) < 0;
    }

    private void swap(int i, int j){
        Key t = pq[i];
        pq[i] = pq[j];
        pq[j] = t;
    }

    private int maxChildIndex(int index){
        int left = index * 2;
        int right = index * 2 + 1;

        // 只有左孩子特殊处理
        if (right >= size){
            return left;
        }

        if (less(left, right)){
            // 左孩子比右孩子小
            return right;
        }else{
            return left;
        }
    }

/***********************************************************
 * 下面的是堆排序的代码
 * 此时树从0开始，对于节点n
 * 父节点(n - 1) / 2
 * 子节点n * 2 + 1与n * 2 + 2
 ***********************************************************
 */

    private static <T> void swap(T[] array, int i, int j){
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    private static <T> void sink(T[] array, int curr, Comparator<? super T> cmp, int length){
        // length为数组上限，在length及length之后的元素不变
        while (2 * curr + 1 < length){
            // 最大的孩子为child
            int child = maxChildIndex(array, curr, cmp, length);
            // 交换
            if (less(array, curr, child, cmp)){
                swap(array, curr, child);
                curr = child;
            }else{
                break;
            }
        }
    }

    private static <T> int maxChildIndex(T[]array, int index, Comparator<? super T> cmp, int length){
        int left = index * 2 + 1;
        int right = index * 2 + 2;

        // 只有左孩子特殊处理
        if (right >= length){
            return left;
        }

        if (less(array, left, right, cmp)){
            // 左孩子比右孩子小
            return right;
        }else{
            return left;
        }
    }

    private static <T> boolean less(T[] array, int idx1, int idx2, Comparator<? super T> cmp){
        return cmp.compare(array[idx1], array[idx2]) < 0;
    }

    public static <T extends Comparable<? super T>> void sort(T[] array){
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> cmp) {
        // 建堆
        for (int i = (array.length - 2) / 2; i >= 0; i--) {
            // sink
            sink(array, i, cmp, array.length);
        }
        // 排序
        for (int end = array.length - 1; end > 0; end--){
            swap(array, 0, end);
            sink(array, 0, cmp, end);
        }
    }
}
