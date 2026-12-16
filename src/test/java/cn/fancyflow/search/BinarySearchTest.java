package cn.fancyflow.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("二分查找符号表")
class BinarySearchTest {

    @Test
    @DisplayName("新建的表为空：size 为 0，get 返回 null，rank 为 0，迭代器为空")
    void newTableIsEmpty() {
        BinarySearch<Integer, String> st = new BinarySearch<>();

        assertEquals(0, st.size());
        assertNull(st.get(1));
        assertEquals(0, st.rank(1));
        assertEquals(List.of(), toList(st));
    }

    @Test
    @DisplayName("教材示例：put S E A R C H E X A M P L E 后按升序迭代且可 get")
    void textbookFrequencyCounterExample() {
        BinarySearch<String, String> st = new BinarySearch<>();
        putAll(st, "S", "E", "A", "R", "C", "H", "E", "X", "A", "M", "P", "L", "E");

        assertEquals(10, st.size());
        assertEquals(List.of("A", "C", "E", "H", "L", "M", "P", "R", "S", "X"), toList(st));
        for (String key : List.of("A", "C", "E", "H", "L", "M", "P", "R", "S", "X")) {
            assertEquals(key, st.get(key));
        }
        assertNull(st.get("B"));
    }

    @Test
    @DisplayName("get 对表中不存在的键返回 null：小于最小、介于中间、大于最大")
    void getMissingKeyReturnsNull() {
        BinarySearch<Integer, String> st = new BinarySearch<>();
        st.put(10, "ten");
        st.put(30, "thirty");
        st.put(20, "twenty");

        assertNull(st.get(5));
        assertNull(st.get(15));
        assertNull(st.get(25));
        assertNull(st.get(35));
        assertEquals(3, st.size());
    }

    @Test
    @DisplayName("向同一键重复 put 会更新值且不增加 size")
    void putExistingKeyUpdatesValue() {
        BinarySearch<String, Integer> st = new BinarySearch<>();
        st.put("a", 1);
        st.put("b", 2);
        st.put("a", 3);

        assertEquals(2, st.size());
        assertEquals(3, st.get("a").intValue());
        assertEquals(2, st.get("b").intValue());
        assertEquals(List.of("a", "b"), toList(st));
    }

    @Test
    @DisplayName("put(key, null) 等价于删除该键")
    void putNullValueDeletesKey() {
        BinarySearch<String, String> st = new BinarySearch<>();
        st.put("a", "A");
        st.put("b", "B");
        st.put("c", "C");

        st.put("b", null);

        assertEquals(2, st.size());
        assertNull(st.get("b"));
        assertEquals(List.of("a", "c"), toList(st));
    }

    @Test
    @DisplayName("delete 删除存在的键后，其余键的值与顺序保持正确")
    void deleteExistingKey() {
        BinarySearch<Integer, String> st = new BinarySearch<>();
        for (int i = 1; i <= 5; i++) {
            st.put(i * 10, "v" + i);
        }

        st.delete(30);

        assertEquals(4, st.size());
        assertNull(st.get(30));
        assertEquals(List.of(10, 20, 40, 50), toList(st));
        assertEquals("v4", st.get(40));
        assertEquals("v2", st.get(20));
    }

    @Test
    @DisplayName("delete 不存在的键不改变任何内容")
    void deleteMissingKeyIsNoOp() {
        BinarySearch<Integer, String> st = new BinarySearch<>();
        st.put(10, "a");
        st.put(30, "c");

        st.delete(20);
        st.delete(40);
        st.delete(0);

        assertEquals(2, st.size());
        assertEquals(List.of(10, 30), toList(st));
    }

    @Test
    @DisplayName("rank 返回严格小于 key 的键的个数")
    void rankReturnsCountOfKeysStrictlyLess() {
        BinarySearch<String, Integer> st = new BinarySearch<>();
        for (String key : List.of("A", "C", "E", "H", "L", "M", "P", "R", "S", "X")) {
            st.put(key, 1);
        }

        assertEquals(0, st.rank("A"));
        assertEquals(1, st.rank("C"));
        assertEquals(9, st.rank("X"));
        assertEquals(0, st.rank("0"));
        assertEquals(1, st.rank("B"));
        assertEquals(10, st.rank("Z"));
    }

    @Test
    @DisplayName("空表上任意键的 rank 都是 0")
    void rankOnEmptyTableIsZero() {
        BinarySearch<String, Integer> st = new BinarySearch<>();

        assertEquals(0, st.rank("m"));
    }

    @Test
    @DisplayName("由数组构造：按键排序并与值对应，且不修改原数组")
    void arrayConstructorSortsKeysWithValues() {
        Integer[] keys = {5, 1, 4, 2, 3};
        String[] vals = {"five", "one", "four", "two", "three"};
        Integer[] originalKeys = keys.clone();
        String[] originalVals = vals.clone();

        BinarySearch<Integer, String> st = new BinarySearch<>(keys, vals);

        assertEquals(5, st.size());
        assertEquals(List.of(1, 2, 3, 4, 5), toList(st));
        assertEquals("one", st.get(1));
        assertEquals("three", st.get(3));
        assertEquals("five", st.get(5));
        assertArrayEquals(originalKeys, keys);
        assertArrayEquals(originalVals, vals);
    }

    @Test
    @DisplayName("由空数组构造会抛出 IllegalArgumentException")
    void arrayConstructorRejectsEmptyArrays() {
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[0], new String[0]));
    }

    @Test
    @DisplayName("由长度不一致的数组构造会抛出 IllegalArgumentException")
    void arrayConstructorRejectsDifferentLengths() {
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[]{1, 2}, new String[]{"one"}));
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[]{1}, new String[]{"one", "two"}));
    }

    @Test
    @DisplayName("数组中有 null 元素时构造会抛出 IllegalArgumentException")
    void arrayConstructorRejectsNullElements() {
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[]{1, null}, new String[]{"one", "two"}));
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[]{1, 2}, new String[]{"one", null}));
    }

    @Test
    @DisplayName("数组中有重复键时构造会抛出 IllegalArgumentException")
    void arrayConstructorRejectsDuplicateKeys() {
        assertThrows(IllegalArgumentException.class,
                () -> new BinarySearch<>(new Integer[]{2, 1, 2}, new String[]{"two", "one", "again"}));
    }

    @Test
    @DisplayName("大量插入触发扩容：头、中、尾插入后顺序与值都正确")
    void growsBeyondDefaultCapacity() {
        BinarySearch<Integer, Integer> st = new BinarySearch<>();
        for (int i = 500; i >= 1; i--) {
            st.put(i, i * 2);
        }

        assertEquals(500, st.size());
        for (int i = 1; i <= 500; i++) {
            assertEquals(i * 2, st.get(i).intValue());
        }
        List<Integer> keys = toList(st);
        for (int i = 0; i < keys.size(); i++) {
            assertEquals(i + 1, keys.get(i).intValue());
        }
    }

    @Test
    @DisplayName("大量插入后再删除大部分键，缩容后剩余的键仍正确")
    void shrinksAfterManyDeletes() {
        BinarySearch<Integer, String> st = new BinarySearch<>();
        for (int i = 0; i < 1000; i++) {
            st.put(i, "v" + i);
        }
        for (int i = 0; i < 990; i++) {
            st.delete(i);
        }

        assertEquals(10, st.size());
        assertEquals(List.of(990, 991, 992, 993, 994, 995, 996, 997, 998, 999), toList(st));
        assertNull(st.get(500));
        assertEquals("v995", st.get(995));

        st.put(-1, "negative");
        assertEquals("negative", st.get(-1));
        assertEquals(11, st.size());
        assertEquals(-1, toList(st).get(0).intValue());
    }

    @Test
    @DisplayName("随机 put/get/delete/rank/迭代与 TreeMap 朴素实现一致")
    void randomOperationsMatchTreeMapReference() {
        long seed = 20261216L;
        Random random = new Random(seed);
        BinarySearch<Integer, Integer> st = new BinarySearch<>();
        TreeMap<Integer, Integer> reference = new TreeMap<>();

        for (int step = 0; step < 4000; step++) {
            String context = "seed=" + seed + ", step=" + step;
            int key = random.nextInt(101) - 50;
            int action = random.nextInt(100);

            if (action < 55) {
                int val = random.nextInt(1000);
                st.put(key, val);
                reference.put(key, val);
            } else if (action < 75) {
                st.delete(key);
                reference.remove(key);
            } else if (action < 90) {
                assertEquals(reference.get(key), st.get(key), context);
            } else {
                assertEquals(reference.headMap(key, false).size(), st.rank(key), context);
            }

            assertEquals(reference.size(), st.size(), context);
            if (step % 50 == 0) {
                assertEquals(new ArrayList<>(reference.keySet()), toList(st), context);
            }
        }

        assertEquals(new ArrayList<>(reference.keySet()), toList(st));
        for (Map.Entry<Integer, Integer> entry : reference.entrySet()) {
            assertEquals(entry.getValue(), st.get(entry.getKey()));
        }
        assertEquals(reference.size(), st.rank(1000));
        assertEquals(0, st.rank(-1000));
    }

    @Test
    @DisplayName("迭代器按升序遍历全部键")
    void iteratorReturnsKeysInAscendingOrder() {
        BinarySearch<Integer, String> st = new BinarySearch<>();
        st.put(3, "c");
        st.put(1, "a");
        st.put(4, "d");
        st.put(2, "b");

        List<Integer> keys = toList(st);

        assertEquals(List.of(1, 2, 3, 4), keys);
        assertEquals(st.size(), keys.size());
    }

    @SafeVarargs
    private static <K extends Comparable<? super K>> void putAll(BinarySearch<K, K> st, K... keys) {
        for (K key : keys) {
            st.put(key, key);
        }
    }

    private static <K extends Comparable<? super K>, V> List<K> toList(BinarySearch<K, V> st) {
        List<K> result = new ArrayList<>();
        for (K key : st) {
            result.add(key);
        }
        return result;
    }
}
