package cn.fancyflow.unionfind;

import java.util.Random;
import java.util.function.Supplier;

/**
 * 手动运行的性能实验，刻意不命名为 *Test，避免被 Surefire 自动执行。
 *
 * <pre>
 * mvn -q test-compile
 * java -cp "target/test-classes;target/classes" cn.fancyflow.unionfind.UFBench
 * </pre>
 *
 * 说明：
 * <ul>
 *   <li>UF 本身不提供计步接口且不应为测试改动，所以步数由两个同算法的计步副本统计；</li>
 *   <li>UF 的耗时为真实测量，步数一栏不适用；</li>
 *   <li>墙钟时间受 JIT、GC 与机器负载影响，仅供参考；步数列是确定性的。</li>
 * </ul>
 */
public final class UFBench {

    private static final long SEED = 20261203L;
    private static final int REPEATS = 3;

    private UFBench() {
    }

    public static void main(String[] args) {
        chainBenchmark();
        randomBenchmark();
    }

    /** 链式对抗序列：union(0,1), union(1,2), ... 不带权时树深为 n-1。 */
    private static void chainBenchmark() {
        System.out.println("== 链式对抗序列：union(0,1), union(1,2), ..., union(n-2,n-1) ==");
        System.out.printf("%10s %14s %12s %14s %12s %12s%n",
                "n", "plainSteps", "plain_ms", "balancedSteps", "balanced_ms", "UF_ms");
        for (int n : new int[]{1_000, 2_000, 4_000, 8_000, 16_000}) {
            int[] ps = new int[n - 1];
            int[] qs = new int[n - 1];
            for (int i = 0; i < n - 1; i++) {
                ps[i] = i;
                qs[i] = i + 1;
            }

            Result plain = measure(() -> new PlainQuickUnion(n), ps, qs);
            Result balanced = measure(() -> new InstrumentedWeightedQU(n), ps, qs);
            Result real = measure(() -> new UFAdapter(n), ps, qs);

            System.out.printf("%10d %14d %12.3f %14d %12.3f %12.3f%n",
                    n, plain.steps, plain.nanos / 1e6, balanced.steps, balanced.nanos / 1e6,
                    real.nanos / 1e6);
        }
        System.out.println("提示：plainSteps 约按 n^2/2 增长，balancedSteps 约按 2n 增长。");
        System.out.println();
    }

    /** 均匀随机序列，对不带权实现是友好输入。 */
    private static void randomBenchmark() {
        System.out.println("== 均匀随机序列（固定 seed，m = 2n）==");
        System.out.printf("%10s %10s %12s %12s %12s%n", "n", "m", "plain_ms", "balanced_ms", "UF_ms");
        for (int n : new int[]{100_000, 1_000_000}) {
            int m = 2 * n;
            Random random = new Random(SEED);
            int[] ps = new int[m];
            int[] qs = new int[m];
            for (int i = 0; i < m; i++) {
                ps[i] = random.nextInt(n);
                qs[i] = random.nextInt(n);
            }

            Result plain = measure(() -> new PlainQuickUnion(n), ps, qs);
            Result balanced = measure(() -> new InstrumentedWeightedQU(n), ps, qs);
            Result real = measure(() -> new UFAdapter(n), ps, qs);

            System.out.printf("%10d %10d %12.3f %12.3f %12.3f%n",
                    n, m, plain.nanos / 1e6, balanced.nanos / 1e6, real.nanos / 1e6);
        }
        System.out.println("提示：随机输入下三种实现的树都不深，耗时差异不明显。");
    }

    private static Result measure(Supplier<DSU> factory, int[] ps, int[] qs) {
        long best = Long.MAX_VALUE;
        long steps = -1;
        for (int rep = 0; rep < REPEATS; rep++) {
            DSU dsu = factory.get();
            long start = System.nanoTime();
            for (int i = 0; i < ps.length; i++) {
                dsu.union(ps[i], qs[i]);
            }
            long elapsed = System.nanoTime() - start;
            if (elapsed < best) {
                best = elapsed;
            }
            steps = dsu.steps();
        }
        return new Result(best, steps);
    }

    private record Result(long nanos, long steps) {
    }

    private interface DSU {
        void union(int p, int q);

        /** 累计的 find 循环步数；不支持计步时返回 -1。 */
        long steps();
    }

    /** 真实被测实现：只测时间，无法计步。 */
    private static final class UFAdapter implements DSU {
        private final UF uf;

        UFAdapter(int n) {
            uf = new UF(n);
        }

        @Override
        public void union(int p, int q) {
            uf.union(p, q);
        }

        @Override
        public long steps() {
            return -1;
        }
    }

    /** 不带权、无路径压缩，用于展示最坏情况。 */
    private static final class PlainQuickUnion implements DSU {
        private final int[] parent;
        private long steps;

        PlainQuickUnion(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        @Override
        public void union(int p, int q) {
            int pRoot = find(p);
            int qRoot = find(q);
            if (pRoot == qRoot) {
                return;
            }
            parent[qRoot] = pRoot;
        }

        private int find(int p) {
            while (parent[p] != p) {
                p = parent[p];
                steps++;
            }
            return p;
        }

        @Override
        public long steps() {
            return steps;
        }
    }

    /** 按大小合并的计步副本，用于给出带权实现的确定性步数。 */
    private static final class InstrumentedWeightedQU implements DSU {
        private final int[] parent;
        private final int[] size;
        private long steps;

        InstrumentedWeightedQU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        @Override
        public void union(int p, int q) {
            int pRoot = find(p);
            int qRoot = find(q);
            if (pRoot == qRoot) {
                return;
            }
            if (size[pRoot] < size[qRoot]) {
                int swap = pRoot;
                pRoot = qRoot;
                qRoot = swap;
            }
            parent[qRoot] = pRoot;
            size[pRoot] += size[qRoot];
        }

        private int find(int p) {
            while (parent[p] != p) {
                p = parent[p];
                steps++;
            }
            return p;
        }

        @Override
        public long steps() {
            return steps;
        }
    }
}
