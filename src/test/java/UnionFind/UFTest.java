package UnionFind;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
