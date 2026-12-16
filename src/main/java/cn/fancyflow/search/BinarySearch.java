package cn.fancyflow.search;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;

public class BinarySearch<Key extends Comparable<? super Key>, Value> implements Iterable<Key>{

    int size;

    // 这里使用平行数组而不是聚合成一个类，提升性能，因为没有树一样的指针关系（一个key-value对指向另一对）
    Key[] keys;
    Value[] vals;

    private static final int DEFAULT_CAPACITY = 8;

    @SuppressWarnings("unchecked")
    public BinarySearch(){
        keys = (Key[]) new Comparable[DEFAULT_CAPACITY];
        vals = (Value[]) new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    public BinarySearch(Key[] keyArray, Value[] valueArray){
        checkArrays(keyArray, valueArray);
        // 排序到新数组中，原数组不变
        TwoArrays<Key, Value> sorted = sortTwoArray(keyArray, valueArray);
        // 在数组排序好之后调用，因为要检查有重复元素需要数组有序
        checkDistinct(sorted.keys);
        this.keys = sorted.keys;
        this.vals = sorted.values;
        size = keys.length;
    }

    /**
     * 检查数组是否长度相等且都大于0
     * 检查数组是否有null
     */
    private void checkArrays(Key[] keyArray, Value[] valueArray){
        if (keyArray == null || valueArray == null) {
            throw new IllegalArgumentException("keyArray or valueArray can't be null");
        }

        if (keyArray.length != valueArray.length){
            throw new IllegalArgumentException("keyArray and valueArray must have the same length");
        }

        if (keyArray.length == 0){
            throw new IllegalArgumentException("array length must be more than zero");
        }

        for (int i = 0; i < keyArray.length; i++){
            if (keyArray[i] == null || valueArray[i] == null){
                throw new IllegalArgumentException("elements in keyArray and valueArray must be not null");
            }
        }
    }

    /**
     * 检查数组是否有相同元素（需要已经有序的数组）
     */
    private void checkDistinct(Key[] keyArray){
        for (int i = 0; i < keyArray.length - 1; i++){
            if (i < keyArray.length - 1 && keyArray[i].compareTo(keyArray[i + 1]) == 0){
                throw new IllegalArgumentException("elements in keyArray must be distinct");
            }
        }
    }

    private record TwoArrays<T, U>(T[] keys, U[] values){}

    /**
     * 原数组不变，将排序好的新数组返回，不是原地排序
     * 按顺序排好key，同时按与key对应的顺序排好value
     */
    @SuppressWarnings("unchecked")
    private TwoArrays<Key, Value> sortTwoArray(Key[] keyArray, Value[] valueArray){
        final int n = keyArray.length;

        // 索引数组[0, 1, 2, ...]
        Integer[] indices = new Integer[n];
        for (int i = 0; i < n; i++) indices[i] = i;

        // 对索引数组按keyArray的顺序排序
        Arrays.sort(indices, Comparator.comparing(i -> keyArray[i])); // effectively final

        // 按顺序排原数组
        Key[] orderedKeys = (Key[]) new Comparable[n];
        Value[] orderedValues = (Value[]) new Object[n];
        for (int i = 0; i < n; i++){
            orderedKeys[i] = keyArray[indices[i]];
            orderedValues[i] = valueArray[indices[i]];
        }
        return new TwoArrays<>(orderedKeys, orderedValues);
    }

    private boolean less(Key key1, Key key2){
        return key1.compareTo(key2) < 0;
    }

    public int size(){
        return size;
    }

    public Value get(Key key){
        int keyRank = rank(key);

        // 只有rank对应的key相等才能返回
        // 注意如果key比数组都大返回rank == size会越界
        if (keyRank < size && keys[keyRank].compareTo(key) == 0){
            return vals[keyRank];
        }

        return null;
    }

    public int rank(Key key){
        // 返回的是严格小于key的个数
        int lo = 0;
        int hi = size - 1;
        // 不变量：
        // < lo的全部<key
        // > hi的全部>key
        // [lo, hi]待查

        while (lo <= hi){
            int mid = lo + (hi - lo) / 2;
            if (less(keys[mid], key)){
                // key > keys[mid]，在右边
                lo = mid + 1;
                // mid以及mid左边的都小于key，不变式成立
            }else if (less(key, keys[mid])){
                // key < keys[mid]，在左边
                hi = mid - 1;
                // mid及mid右边都大于key
            }else{
                return mid;
            }
        }

        // 上面循环不变式不会被破坏，所以返回lo
        return lo;
    }

    public void put(Key key, Value val){

        if (val == null){
            delete(key);
            return;
        }

        int keyRank = rank(key);

        // 和get逻辑一样
        if (keyRank < size && keys[keyRank].compareTo(key) == 0){
            vals[keyRank] = val;
        }else{
            // 不在列表内
            // 先检查扩容
            if (size == keys.length){
                resize(2 * keys.length);
            }

            // 腾出位置
            for (int i = size - 1; i >= keyRank; i--){
                // keyRank是要插入的位置，原本包括keyRank的元素全部向后移动
                keys[i + 1] = keys[i];
                vals[i + 1] = vals[i];
            }

            // 插入
            keys[keyRank] = key;
            vals[keyRank] = val;
            size++;
        }
    }

    public void delete(Key key){
        int keyRank = rank(key);

        if (keyRank < size && keys[keyRank].compareTo(key) == 0){
            for (int i = keyRank; i < size - 1; i++){
                keys[i] = keys[i + 1];
                vals[i] = vals[i + 1];
            }
            keys[size - 1] = null;
            vals[size - 1] = null;
            size--;

            if (size <= keys.length / 4 && keys.length >= 2 * DEFAULT_CAPACITY){
                resize(keys.length / 2);
            }
        }
    }

    @Override
    public Iterator<Key> iterator() {
        return Arrays.asList(keys).subList(0, size).iterator();
    }

    @SuppressWarnings("unchecked")
    private void resize(int capacity){
        Key[] newKeys = (Key[]) new Comparable[capacity];
        Value[] newValues = (Value[]) new Object[capacity];
        int newSize = Math.min(size, capacity);
        System.arraycopy(keys, 0, newKeys, 0, newSize);
        System.arraycopy(vals, 0, newValues, 0, newSize);
        size = newSize;
        keys = newKeys;
        vals = newValues;
    }
}
