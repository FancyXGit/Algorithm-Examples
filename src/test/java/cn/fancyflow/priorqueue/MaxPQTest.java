package cn.fancyflow.priorqueue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("最大优先队列")
class MaxPQTest {

    @Test
    @DisplayName("新建的队列为空")
    void newQueueIsEmpty() {
        MaxPQ<Integer> pq = new MaxPQ<>();

        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
    }

    @Test
    @DisplayName("插入单个键后 max 与 delMax 都返回它")
    void singleKey() {
        MaxPQ<Integer> pq = new MaxPQ<>();

        pq.insert(42);

        assertFalse(pq.isEmpty());
        assertEquals(1, pq.size());
        assertEquals(42, pq.max().intValue());
        assertEquals(42, pq.delMax().intValue());
        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
    }

    @Test
    @DisplayName("max 只读取，不出队")
    void maxDoesNotRemove() {
        MaxPQ<Integer> pq = new MaxPQ<>();
        pq.insert(3);
        pq.insert(9);
        pq.insert(5);

        assertEquals(9, pq.max().intValue());
        assertEquals(9, pq.max().intValue());
        assertEquals(3, pq.size());
    }

    @Test
    @DisplayName("delMax 按降序返回全部键")
    void delMaxReturnsKeysInDescendingOrder() {
        MaxPQ<Integer> pq = new MaxPQ<>();
        int[] keys = {3, 1, 4, 1, 5, 9, 2, 6, 5};
        for (int key : keys) {
            pq.insert(key);
        }

        assertEquals(List.of(9, 6, 5, 5, 4, 3, 2, 1, 1), drain(pq));
        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
    }

    @Test
    @DisplayName("全部键相等时数量不丢失")
    void duplicateKeys() {
        MaxPQ<Integer> pq = new MaxPQ<>();
        for (int i = 0; i < 7; i++) {
            pq.insert(7);
        }

        assertEquals(List.of(7, 7, 7, 7, 7, 7, 7), drain(pq));
    }

    @Test
    @DisplayName("教材 tinyPQ 示例：P Q E - X A M - P L E - 依次取出 Q X P，剩 6 个")
    void textbookTinyPQExample() {
        MaxPQ<String> pq = new MaxPQ<>();
        List<String> deleted = new ArrayList<>();

        for (char key : "PQE-XAM-PLE-".toCharArray()) {
            if (key == '-') {
                deleted.add(pq.delMax());
            } else {
                pq.insert(String.valueOf(key));
            }
        }

        assertEquals(List.of("Q", "X", "P"), deleted);
        assertEquals(6, pq.size());
    }

    @Test
    @DisplayName("由数组构造：取出顺序等于数组元素的降序排列")
    void heapifyConstructorOrdersElements() {
        long seed = 20261212L;
        Random random = new Random(seed);

        for (int round = 0; round < 50; round++) {
            Integer[] keys = new Integer[random.nextInt(60)];
            for (int i = 0; i < keys.length; i++) {
                keys[i] = random.nextInt(201) - 100;
            }
            String context = "seed=" + seed + ", round=" + round + ", size=" + keys.length;

            MaxPQ<Integer> pq = new MaxPQ<>(keys);

            assertEquals(keys.length, pq.size(), context);
            assertEquals(keys.length == 0, pq.isEmpty(), context);
            assertEquals(descending(keys), drain(pq), context);
        }
    }

    @Test
    @DisplayName("由空数组构造得到空队列")
    void heapifyEmptyArray() {
        MaxPQ<Integer> pq = new MaxPQ<>(new Integer[0]);

        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
    }

    @Test
    @DisplayName("指定容量后继续插入会扩容，顺序不受影响")
    void growsBeyondGivenCapacity() {
        MaxPQ<Integer> pq = new MaxPQ<>(1);

        pq.insert(1);
        pq.insert(3);
        pq.insert(2);
        pq.insert(5);
        pq.insert(4);

        assertEquals(5, pq.size());
        assertEquals(List.of(5, 4, 3, 2, 1), drain(pq));
    }

    @Test
    @DisplayName("大量插入后再全部取出，扩容与缩容都不丢失元素")
    void growsAndShrinksWithoutLosingOrder() {
        MaxPQ<Integer> pq = new MaxPQ<>();
        for (int i = 0; i < 1000; i++) {
            pq.insert(i);
        }

        assertEquals(1000, pq.size());
        for (int i = 999; i >= 0; i--) {
            assertEquals(i, pq.delMax().intValue());
        }
        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());

        pq.insert(3);
        pq.insert(1);
        pq.insert(2);
        assertEquals(List.of(3, 2, 1), drain(pq));
    }

    @Test
    @DisplayName("随机插入/取出与 ArrayList 朴素实现一致")
    void randomOperationsMatchNaiveReference() {
        long seed = 20261213L;
        Random random = new Random(seed);
        MaxPQ<Integer> pq = new MaxPQ<>();
        List<Integer> naive = new ArrayList<>();

        for (int step = 0; step < 3000; step++) {
            String context = "seed=" + seed + ", step=" + step;
            if (naive.isEmpty() || random.nextInt(100) < 55) {
                int key = random.nextInt(201) - 100;
                pq.insert(key);
                naive.add(key);

                assertEquals(naive.size(), pq.size(), context);
                assertFalse(pq.isEmpty(), context);
                assertEquals(Collections.max(naive).intValue(), pq.max().intValue(), context);
            } else {
                int expected = Collections.max(naive);
                naive.remove(Integer.valueOf(expected));

                assertEquals(expected, pq.delMax().intValue(), context);
                assertEquals(naive.size(), pq.size(), context);
                assertEquals(naive.isEmpty(), pq.isEmpty(), context);
            }
        }

        assertEquals(descending(naive.toArray(new Integer[0])), drain(pq));
        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
    }

    private static List<Integer> drain(MaxPQ<Integer> pq) {
        List<Integer> keys = new ArrayList<>();
        while (!pq.isEmpty()) {
            keys.add(pq.delMax());
        }
        return keys;
    }

    private static List<Integer> descending(Integer[] keys) {
        Integer[] sorted = keys.clone();
        Arrays.sort(sorted);

        List<Integer> result = new ArrayList<>(sorted.length);
        for (int i = sorted.length - 1; i >= 0; i--) {
            result.add(sorted[i]);
        }
        return result;
    }
}
