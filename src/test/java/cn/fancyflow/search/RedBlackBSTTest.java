package cn.fancyflow.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("红黑树符号表")
class RedBlackBSTTest {

    @Test
    @DisplayName("新建的树为空：size 为 0，get 返回 null，迭代器为空，红黑树性质成立")
    void newTreeIsEmpty() {
        RedBlackBST<Integer, String> st = new RedBlackBST<>();

        assertTrue(st.validate());
        assertEquals(0, st.size());
        assertNull(st.get(1));
        assertEquals(List.of(), toList(st));
    }

    @Test
    @DisplayName("单个键：put 后 size 为 1，可 get，迭代器返回该键，红黑树性质成立")
    void singleKey() {
        RedBlackBST<Integer, String> st = new RedBlackBST<>();
        st.put(42, "answer");

        assertTrue(st.validate());
        assertEquals(1, st.size());
        assertEquals("answer", st.get(42));
        assertNull(st.get(7));
        assertEquals(List.of(42), toList(st));
    }

    @Test
    @DisplayName("教材示例：put S E A R C H E X A M P L E 后按升序迭代且可 get")
    void textbookFrequencyCounterExample() {
        RedBlackBST<String, Integer> st = new RedBlackBST<>();
        for (String key : List.of("S", "E", "A", "R", "C", "H", "E", "X", "A", "M", "P", "L", "E")) {
            Integer count = st.get(key);
            st.put(key, count == null ? 1 : count + 1);
        }

        assertTrue(st.validate());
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
        RedBlackBST<String, Integer> st = new RedBlackBST<>();
        st.put("a", 1);
        st.put("b", 2);
        st.put("a", 3);

        assertTrue(st.validate());
        assertEquals(2, st.size());
        assertEquals(3, st.get("a").intValue());
        assertEquals(2, st.get("b").intValue());
        assertEquals(List.of("a", "b"), toList(st));
    }

    @Test
    @DisplayName("依次升序、降序、乱序插入后，size、中序遍历顺序与红黑树性质都正确")
    void insertionOrdersProduceAscendingIteration() {
        List<Integer> expected = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
        List<Integer> shuffled = List.of(5, 3, 8, 1, 4, 7, 9, 2, 6);

        for (List<Integer> order : List.of(expected, expected.reversed(), shuffled)) {
            RedBlackBST<Integer, Integer> st = new RedBlackBST<>();
            for (Integer key : order) {
                st.put(key, key * 10);
                assertTrue(st.validate(), "插入 " + key + " 后应保持合法红黑树");
            }
            assertEquals(expected.size(), st.size());
            assertEquals(expected, toList(st));
            for (Integer key : expected) {
                assertEquals(key * 10, st.get(key).intValue());
            }
            assertTrue(st.validate());
        }
    }

    @Test
    @DisplayName("大量升序插入后仍保持红黑树性质，size 与升序迭代正确")
    void largeAscendingInsertionStaysBalanced() {
        RedBlackBST<Integer, Integer> st = new RedBlackBST<>();
        int n = 200;
        for (int key = 1; key <= n; key++) {
            st.put(key, key);
        }
        List<Integer> expected = new ArrayList<>();
        for (int key = 1; key <= n; key++) {
            expected.add(key);
        }

        assertTrue(st.validate());
        assertEquals(n, st.size());
        assertEquals(expected, toList(st));
        assertEquals(n, st.get(n).intValue());
        assertEquals(1, st.get(1).intValue());
    }

    @Test
    @DisplayName("多次迭代互不干扰且都能遍历全部键")
    void multipleIterationsAreIndependent() {
        RedBlackBST<Integer, Integer> st = new RedBlackBST<>();
        for (int key : new int[]{4, 2, 6, 1, 3, 5, 7}) {
            st.put(key, key);
        }

        List<Integer> first = toList(st);
        List<Integer> second = toList(st);

        assertTrue(st.validate());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), first);
        assertEquals(first, second);
    }

    @Test
    @DisplayName("随机 put/get/迭代/size 与朴素参考实现一致，且操作后红黑树性质成立")
    void randomOperationsMatchNaiveReference() {
        long seed = 20261218L;
        Random random = new Random(seed);
        RedBlackBST<Integer, Integer> st = new RedBlackBST<>();
        NaiveSymbolTable reference = new NaiveSymbolTable();

        for (int step = 0; step < 2000; step++) {
            int key = random.nextInt(101) - 50;
            int action = random.nextInt(100);
            String context = "seed=" + seed + ", step=" + step + ", key=" + key + ", action=" + action;

            if (action < 45) {
                int val = random.nextInt(1000);
                context += ", val=" + val;
                st.put(key, val);
                reference.put(key, val);
                assertEquals(val, st.get(key), context);
            } else if (action < 80) {
                assertEquals(reference.get(key), st.get(key), context);
            } else {
                assertEquals(reference.size(), st.size(), context);
                assertEquals(reference.sortedKeys(), toList(st), context);
            }

            assertTrue(st.validate(), context);
            assertEquals(reference.size(), st.size(), context);
            if (step % 25 == 0) {
                assertEquals(reference.sortedKeys(), toList(st), context);
            }
        }

        assertTrue(st.validate());
        assertEquals(reference.sortedKeys(), toList(st));
    }

    private static <K extends Comparable<? super K>, V> List<K> toList(RedBlackBST<K, V> st) {
        List<K> result = new ArrayList<>();
        for (K key : st) {
            result.add(key);
        }
        return result;
    }

    private static final class NaiveSymbolTable {
        private final List<Integer> sortedKeys = new ArrayList<>();
        private final Map<Integer, Integer> values = new HashMap<>();

        void put(int key, int value) {
            if (!values.containsKey(key)) {
                int index = 0;
                while (index < sortedKeys.size() && sortedKeys.get(index) < key) {
                    index++;
                }
                sortedKeys.add(index, key);
            }
            values.put(key, value);
        }

        Integer get(int key) {
            return values.get(key);
        }

        int size() {
            return sortedKeys.size();
        }

        List<Integer> sortedKeys() {
            return new ArrayList<>(sortedKeys);
        }
    }
}
