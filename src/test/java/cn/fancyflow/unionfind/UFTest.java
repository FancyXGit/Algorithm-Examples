package cn.fancyflow.unionfind;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UFTest {

    @Test
    @DisplayName("初始状态：n 个元素各自独立，分量数为 n")
    void initiallyAllElementsAreIsolated() {
        int n = 5;
        UF uf = new UF(n);

        assertEquals(n, uf.count());
        for (int p = 0; p < n; p++) {
            assertTrue(uf.connected(p, p), "元素应与自身连通：" + p);
            for (int q = 0; q < n; q++) {
                if (p != q) {
                    assertFalse(uf.connected(p, q), "初始时不同元素不应连通：" + p + ", " + q);
                    assertNotEquals(uf.find(p), uf.find(q), "初始时不同元素应有不同的分量标识：" + p + ", " + q);
                }
            }
        }
    }

    @Test
    @DisplayName("一次 union 后两点连通，分量数减一")
    void singleUnionConnectsPairAndDecrementsCount() {
        UF uf = new UF(5);

        uf.union(3, 4);

        assertTrue(uf.connected(3, 4));
        assertTrue(uf.connected(4, 3));
        assertEquals(uf.find(3), uf.find(4));
        assertEquals(4, uf.count());
    }

    @Test
    @DisplayName("union 具有传递性")
    void unionIsTransitive() {
        UF uf = new UF(5);

        uf.union(0, 1);
        uf.union(1, 2);

        assertTrue(uf.connected(0, 2));
        assertTrue(uf.connected(2, 0));
        assertEquals(uf.find(0), uf.find(1));
        assertEquals(uf.find(1), uf.find(2));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("对已连通的点重复 union 不改变分量数")
    void repeatedUnionIsIdempotent() {
        UF uf = new UF(4);

        uf.union(0, 1);
        uf.union(0, 1);
        uf.union(1, 0);

        assertTrue(uf.connected(0, 1));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("元素与自身 union 不改变分量数")
    void selfUnionDoesNothing() {
        UF uf = new UF(3);

        uf.union(1, 1);

        assertTrue(uf.connected(1, 1));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("互不相交的分量合并不影响其他分量")
    void mergingComponentsDoesNotAffectOthers() {
        UF uf = new UF(6);

        uf.union(0, 1);
        uf.union(2, 3);

        assertFalse(uf.connected(0, 2));
        assertFalse(uf.connected(1, 3));
        assertNotEquals(uf.find(0), uf.find(2));
        assertEquals(4, uf.count());

        uf.union(1, 2);

        assertTrue(uf.connected(0, 3));
        assertTrue(uf.connected(1, 2));
        assertFalse(uf.connected(0, 4));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("n = 1 时只有一个分量")
    void singleElementHasOneComponent() {
        UF uf = new UF(1);

        assertEquals(1, uf.count());
        assertTrue(uf.connected(0, 0));
        assertEquals(uf.find(0), uf.find(0));
    }

    @Test
    @DisplayName("n = 0 时构造抛出 IllegalArgumentException")
    void zeroSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new UF(0));
    }

    @Test
    @DisplayName("n < 0 时构造抛出 IllegalArgumentException")
    void negativeSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new UF(-1));
    }

    @Test
    @DisplayName("把 n 个元素全部连起来后只剩一个分量")
    void fullyConnectedStructureHasOneComponent() {
        int n = 1000;
        UF uf = new UF(n);

        for (int p = 1; p < n; p++) {
            uf.union(p - 1, p);
        }

        assertEquals(1, uf.count());
        for (int p = 0; p < n; p++) {
            assertTrue(uf.connected(0, p), "所有元素应与 0 连通：" + p);
            assertEquals(uf.find(0), uf.find(p), "所有元素应共享同一分量标识：" + p);
        }
    }

    @Test
    @DisplayName("随机操作下与朴素实现逐对一致，且 count 只按合并次数减少")
    void randomOperationsMatchNaiveReference() {
        int n = 10;
        int operations = 300;
        long seed = 20261203L;
        Random random = new Random(seed);

        UF uf = new UF(n);
        int[] naiveComponent = new int[n];
        for (int i = 0; i < n; i++) {
            naiveComponent[i] = i;
        }
        int naiveCount = n;

        for (int step = 0; step < operations; step++) {
            int p = random.nextInt(n);
            int q = random.nextInt(n);
            String context = "seed=" + seed + ", step=" + step + ", union(" + p + ", " + q + ")";

            uf.union(p, q);
            if (naiveComponent[p] != naiveComponent[q]) {
                int from = naiveComponent[q];
                int to = naiveComponent[p];
                for (int i = 0; i < n; i++) {
                    if (naiveComponent[i] == from) {
                        naiveComponent[i] = to;
                    }
                }
                naiveCount--;
            }

            assertEquals(naiveCount, uf.count(), "分量数不一致：" + context);
            for (int a = 0; a < n; a++) {
                for (int b = 0; b < n; b++) {
                    boolean expected = naiveComponent[a] == naiveComponent[b];
                    assertEquals(expected, uf.connected(a, b),
                            "连通性不一致：" + context + ", pair=(" + a + ", " + b + ")");
                    assertEquals(expected, uf.find(a) == uf.find(b),
                            "find 结果与连通性不一致：" + context + ", pair=(" + a + ", " + b + ")");
                }
            }
        }
    }

    @Test
    @DisplayName("教材 tinyUF 数据：10 个点、11 条边后剩余 2 个分量")
    void tinyInputHasTwoComponents() {
        int[][] pairs = {
                {4, 3}, {3, 8}, {6, 5}, {9, 4}, {2, 1}, {8, 9},
                {5, 0}, {7, 2}, {6, 1}, {1, 0}, {6, 7}
        };
        UF uf = new UF(10);
        for (int[] pair : pairs) {
            uf.union(pair[0], pair[1]);
        }

        assertEquals(2, uf.count());
        assertTrue(uf.connected(4, 9));
        assertTrue(uf.connected(3, 8));
        assertTrue(uf.connected(6, 0));
        assertTrue(uf.connected(7, 5));
        assertFalse(uf.connected(4, 6));
        assertFalse(uf.connected(9, 0));
    }

    @Test
    @DisplayName("大规模随机输入：分区与图的连通分量完全一致")
    void largeRandomInputMatchesGraphComponents() {
        int n = 10_000;
        int m = 100_000;
        long seed = 20261203L;
        Random random = new Random(seed);

        int[] from = new int[m];
        int[] to = new int[m];
        UF uf = new UF(n);
        for (int i = 0; i < m; i++) {
            int p = random.nextInt(n);
            int q = random.nextInt(n);
            from[i] = p;
            to[i] = q;
            uf.union(p, q);
        }

        int[] component = graphComponents(n, from, to);
        int components = 0;
        for (int label : component) {
            components = Math.max(components, label + 1);
        }

        Map<Integer, Integer> rootToComponent = new HashMap<>();
        Map<Integer, Integer> componentToRoot = new HashMap<>();
        for (int v = 0; v < n; v++) {
            int root = uf.find(v);
            int label = component[v];
            Integer knownComponent = rootToComponent.putIfAbsent(root, label);
            Integer knownRoot = componentToRoot.putIfAbsent(label, root);
            if (knownComponent != null) {
                assertEquals(knownComponent.intValue(), label, "同一根的节点应属于同一图分量：" + v);
            }
            if (knownRoot != null) {
                assertEquals(knownRoot.intValue(), root, "图分量与根应一一对应：" + v);
            }
        }

        assertEquals(components, uf.count(), "分量数应与图连通分量数一致");
        assertEquals(components, rootToComponent.size(), "不同根的数量应等于图分量数");

        for (int i = 0; i < 1000; i++) {
            int p = random.nextInt(n);
            int q = random.nextInt(n);
            String context = "seed=" + seed + ", pair=(" + p + ", " + q + ")";
            assertEquals(component[p] == component[q], uf.connected(p, q),
                    "连通性与图分量不一致：" + context);
        }
    }

    private static int[] graphComponents(int n, int[] from, int[] to) {
        int[] start = new int[n + 1];
        for (int i = 0; i < from.length; i++) {
            start[from[i] + 1]++;
            start[to[i] + 1]++;
        }
        for (int v = 0; v < n; v++) {
            start[v + 1] += start[v];
        }

        int[] adjacency = new int[2 * from.length];
        int[] cursor = start.clone();
        for (int i = 0; i < from.length; i++) {
            adjacency[cursor[from[i]]++] = to[i];
            adjacency[cursor[to[i]]++] = from[i];
        }

        int[] component = new int[n];
        Arrays.fill(component, -1);
        int[] stack = new int[n];
        int label = 0;
        for (int s = 0; s < n; s++) {
            if (component[s] != -1) {
                continue;
            }
            int top = 0;
            stack[top++] = s;
            component[s] = label;
            while (top > 0) {
                int v = stack[--top];
                for (int k = start[v]; k < start[v + 1]; k++) {
                    int u = adjacency[k];
                    if (component[u] == -1) {
                        component[u] = label;
                        stack[top++] = u;
                    }
                }
            }
            label++;
        }
        return component;
    }
}
