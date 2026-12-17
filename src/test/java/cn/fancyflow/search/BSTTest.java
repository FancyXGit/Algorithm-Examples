package cn.fancyflow.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("二叉查找树符号表")
class BSTTest {

    @Test
    @DisplayName("新建的树为空：size 为 0，get 返回 null，min 与 floor 返回 null，迭代器为空")
    void newTreeIsEmpty() {
        BST<Integer, String> st = new BST<>();

        assertEquals(0, st.size());
        assertNull(st.get(1));
        assertNull(st.min());
        assertNull(st.floor(1));
        assertEquals(List.of(), toList(st));
    }

    @Test
    @DisplayName("教材示例：put S E A R C H E X A M P L E 后按升序迭代且可 get")
    void textbookFrequencyCounterExample() {
        BST<String, Integer> st = new BST<>();
        for (String key : List.of("S", "E", "A", "R", "C", "H", "E", "X", "A", "M", "P", "L", "E")) {
            Integer count = st.get(key);
            st.put(key, count == null ? 1 : count + 1);
        }

        assertEquals(10, st.size());
        assertEquals(List.of("A", "C", "E", "H", "L", "M", "P", "R", "S", "X"), toList(st));
        assertEquals(3, st.get("E").intValue());
        assertEquals(2, st.get("A").intValue());
        assertEquals(1, st.get("X").intValue());
        assertNull(st.get("B"));
    }

    @Test
    @DisplayName("向同一键重复 put 会更新值且不增加 size")
    void putExistingKeyUpdatesValue() {
        BST<String, Integer> st = new BST<>();
        st.put("a", 1);
        st.put("b", 2);
        st.put("a", 3);

        assertEquals(2, st.size());
        assertEquals(3, st.get("a").intValue());
        assertEquals(2, st.get("b").intValue());
        assertEquals(List.of("a", "b"), toList(st));
    }

    @Test
    @DisplayName("依次升序、降序、乱序插入后，size 与中序遍历顺序都正确")
    void insertionOrdersProduceAscendingIteration() {
        List<Integer> keys = List.of(5, 3, 8, 1, 4, 7, 9, 2, 6);
        List<Integer> expected = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);

        for (List<Integer> order : List.of(keys, expected, expected.reversed())) {
            BST<Integer, Integer> st = new BST<>();
            for (Integer key : order) {
                st.put(key, key * 10);
            }
            assertEquals(expected.size(), st.size());
            assertEquals(expected, toList(st));
            for (Integer key : expected) {
                assertEquals(key * 10, st.get(key).intValue());
            }
        }
    }

    @Test
    @DisplayName("min 返回最小键：只有一个元素、多个元素以及重复更新后都正确")
    void minReturnsSmallestKey() {
        BST<Integer, String> st = new BST<>();
        st.put(42, "x");
        assertEquals(42, st.min().intValue());

        st.put(10, "a");
        st.put(30, "c");
        st.put(20, "b");
        assertEquals(10, st.min().intValue());

        st.put(10, "updated");
        assertEquals(10, st.min().intValue());
        assertEquals("updated", st.get(10));
        assertEquals(4, st.size());
    }

    @Test
    @DisplayName("floor 返回小于等于 key 的最大键：命中、介于两键之间、小于最小值、大于最大值")
    void floorReturnsGreatestKeyLessThanOrEqualToArgument() {
        BST<Integer, String> st = new BST<>();
        for (int key : new int[]{50, 20, 70, 10, 30, 60, 80}) {
            st.put(key, "v" + key);
        }

        assertEquals(50, st.floor(50).intValue());
        assertEquals(10, st.floor(10).intValue());
        assertEquals(10, st.floor(15).intValue());
        assertEquals(50, st.floor(55).intValue());
        assertEquals(80, st.floor(80).intValue());
        assertEquals(80, st.floor(100).intValue());
        assertNull(st.floor(5));
    }

    @Test
    @DisplayName("rank 返回严格小于 key 的键的个数：命中、缺失、小于最小、大于最大")
    void rankReturnsCountOfKeysStrictlyLess() {
        BST<String, Integer> st = new BST<>();
        for (String key : List.of("A", "C", "E", "H", "L", "M", "P", "R", "S", "X")) {
            st.put(key, 1);
        }

        assertEquals(0, st.rank("A"));
        assertEquals(1, st.rank("C"));
        assertEquals(9, st.rank("X"));
        assertEquals(10, st.rank("Z"));
        assertEquals(0, st.rank("0"));
        assertEquals(1, st.rank("B"));
        assertEquals(4, st.rank("L"));
        assertEquals(5, st.rank("M"));
        assertEquals(0, st.rank("A"));
    }

    @Test
    @DisplayName("rank 与 select 互为逆运算：select(rank(key)) 等于 key")
    void selectAndRankAreInverse() {
        List<Integer> keys = List.of(50, 20, 70, 10, 30, 60, 80, 25, 65);
        List<Integer> sorted = new ArrayList<>(keys);
        sorted.sort(Integer::compareTo);
        BST<Integer, String> st = new BST<>();
        for (Integer key : keys) {
            st.put(key, "v" + key);
        }

        for (int i = 0; i < sorted.size(); i++) {
            assertEquals(sorted.get(i), st.select(i));
            assertEquals(i, st.rank(sorted.get(i)));
        }
        assertEquals(0, st.rank(Integer.MIN_VALUE));
        assertEquals(sorted.size(), st.rank(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("select 在只有一个元素和单链结构的树上返回唯一键")
    void selectOnDegenerateTree() {
        BST<Integer, Integer> st = new BST<>();
        for (int i = 1; i <= 5; i++) {
            st.put(i, i);
        }

        for (int i = 0; i < 5; i++) {
            assertEquals(i + 1, st.select(i).intValue());
        }
        assertEquals(5, st.size());
    }

    @Test
    @DisplayName("deleteMin 删除最小键，其余键、值与大小保持正确")
    void deleteMinRemovesSmallestKey() {
        BST<Integer, String> st = new BST<>();
        for (int key : new int[]{50, 20, 70, 10, 30, 60, 80}) {
            st.put(key, "v" + key);
        }

        st.deleteMin();
        assertEquals(6, st.size());
        assertNull(st.get(10));
        assertEquals(20, st.min().intValue());
        assertEquals(List.of(20, 30, 50, 60, 70, 80), toList(st));

        st.deleteMin();
        st.deleteMin();
        assertEquals(4, st.size());
        assertEquals(50, st.min().intValue());
        assertEquals(List.of(50, 60, 70, 80), toList(st));
    }

    @Test
    @DisplayName("deleteMin 连续删除直到只剩根节点，size 逐步减少")
    void deleteMinUntilOneKeyRemains() {
        BST<Integer, Integer> st = new BST<>();
        for (int i = 1; i <= 5; i++) {
            st.put(i, i);
        }

        for (int i = 1; i <= 4; i++) {
            st.deleteMin();
            assertEquals(5 - i, st.size());
        }

        assertEquals(5, st.min().intValue());
        assertEquals(5, st.select(0).intValue());
        assertEquals(List.of(5), toList(st));
    }

    @Test
    @DisplayName("delete 删除叶子、只有一个孩子的节点、有两个孩子的节点后仍保持有序")
    void deleteLeafOneChildAndTwoChildren() {
        BST<Integer, String> st = new BST<>();
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) {
            st.put(key, "v" + key);
        }

        // 叶子
        st.delete(20);
        assertEquals(6, st.size());
        assertNull(st.get(20));
        assertEquals(List.of(30, 40, 50, 60, 70, 80), toList(st));

        // 只有一个孩子的节点
        st.delete(30);
        assertEquals(5, st.size());
        assertNull(st.get(30));
        assertEquals(List.of(40, 50, 60, 70, 80), toList(st));
        assertEquals("v40", st.get(40));

        // 有两个孩子的节点
        st.delete(70);
        assertEquals(4, st.size());
        assertNull(st.get(70));
        assertEquals(List.of(40, 50, 60, 80), toList(st));
        assertEquals("v60", st.get(60));
        assertEquals("v80", st.get(80));

        // 根节点
        st.delete(50);
        assertEquals(3, st.size());
        assertNull(st.get(50));
        assertEquals(List.of(40, 60, 80), toList(st));
        assertEquals("v40", st.get(40));
    }

    @Test
    @DisplayName("delete 不存在的键不改变任何内容")
    void deleteMissingKeyIsNoOp() {
        BST<Integer, String> st = new BST<>();
        st.put(10, "a");
        st.put(30, "c");

        st.delete(20);
        st.delete(40);
        st.delete(0);

        assertEquals(2, st.size());
        assertEquals(List.of(10, 30), toList(st));
        assertEquals("a", st.get(10));
        assertEquals("c", st.get(30));
    }

    @Test
    @DisplayName("删除后重新插入被删的键可以恢复，rank/select/floor 随之更新")
    void reinsertAfterDeleteRestoresOrderAndQueries() {
        BST<Integer, Integer> st = new BST<>();
        for (int i = 1; i <= 7; i++) {
            st.put(i, i * 10);
        }
        st.delete(4);
        st.delete(7);

        assertEquals(5, st.size());
        assertEquals(List.of(1, 2, 3, 5, 6), toList(st));
        assertEquals(2, st.rank(3));
        assertEquals(3, st.rank(5));
        assertEquals(5, st.select(3).intValue());
        assertEquals(3, st.floor(4).intValue());

        st.put(4, 40);
        st.put(7, 70);
        assertEquals(7, st.size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), toList(st));
        assertEquals(3, st.rank(4));
        assertEquals(4, st.select(3).intValue());
        assertEquals(4, st.floor(4).intValue());
        assertEquals(40, st.get(4).intValue());
    }

    @Test
    @DisplayName("多次迭代互不干扰且都能遍历全部键")
    void multipleIterationsAreIndependent() {
        BST<Integer, Integer> st = new BST<>();
        for (int key : new int[]{4, 2, 6, 1, 3, 5, 7}) {
            st.put(key, key);
        }

        List<Integer> first = toList(st);
        List<Integer> second = toList(st);

        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), first);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("随机 put/get/delete/deleteMin/min/floor/rank/select/迭代与 TreeMap 参考实现一致")
    void randomOperationsMatchTreeMapReference() {
        long seed = 20261217L;
        Random random = new Random(seed);
        BST<Integer, Integer> st = new BST<>();
        TreeMap<Integer, Integer> reference = new TreeMap<>();

        for (int step = 0; step < 4000; step++) {
            String context = "seed=" + seed + ", step=" + step;
            int key = random.nextInt(101) - 50;
            int action = random.nextInt(100);

            if (action < 45) {
                int val = random.nextInt(1000);
                st.put(key, val);
                reference.put(key, val);
            } else if (action < 60) {
                st.delete(key);
                reference.remove(key);
            } else if (action < 70) {
                if (!reference.isEmpty()) {
                    st.deleteMin();
                    reference.pollFirstEntry();
                }
            } else if (action < 80) {
                assertEquals(reference.get(key), st.get(key), context);
            } else if (action < 88) {
                assertEquals(reference.floorKey(key), st.floor(key), context);
            } else if (action < 94) {
                assertEquals(reference.headMap(key, false).size(), st.rank(key), context);
            } else {
                if (!reference.isEmpty()) {
                    List<Integer> sorted = new ArrayList<>(reference.keySet());
                    int k = random.nextInt(sorted.size());
                    assertEquals(sorted.get(k), st.select(k), context);
                    assertEquals(reference.firstKey(), st.min(), context);
                }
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
        assertEquals(reference.floorKey(1000), st.floor(1000));
        assertEquals(reference.floorKey(-1000), st.floor(-1000));
        assertEquals(reference.headMap(1000, false).size(), st.rank(1000));
        assertEquals(0, st.rank(-1000));
    }

    private static <K extends Comparable<? super K>, V> List<K> toList(BST<K, V> st) {
        List<K> result = new ArrayList<>();
        for (K key : st) {
            result.add(key);
        }
        return result;
    }
}
