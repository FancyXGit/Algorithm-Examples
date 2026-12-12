package cn.fancyflow.sort;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

@DisplayName("排序算法通用测试")
class SortTest {

    /**
     * 待测排序类清单。新增排序类时只需要在这里加一行。
     */
    private static final List<Class<?>> SORT_CLASSES = List.of(
            // Selection.class
            // Insertion.class
            // InsertionX.class
            // Shell.class
            // Merge.class
            // MergeBU.class
            // Quick.class
            // QuickThreeWay.class
            // cn.fancyflow.priorqueue.MaxPQ.class
    );

    static Stream<SortCase> naturalSortCases() {
        return SORT_CLASSES.stream().map(SortCase::of);
    }

    static Stream<SortCase> comparatorSortCases() {
        return naturalSortCases().filter(sortCase -> sortCase.comparatorSort() != null);
    }

    // ==================== 自然序契约 ====================

    @DisplayName("教材示例 SORTEXAMPLE")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsTextbookExample(SortCase sorter) {
        String[] input = {"S", "O", "R", "T", "E", "X", "A", "M", "P", "L", "E"};

        sorter.sort(input);

        assertArrayEquals(
                new String[]{"A", "E", "E", "L", "M", "O", "P", "R", "S", "T", "X"},
                input);
    }

    @DisplayName("空数组")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsEmptyArray(SortCase sorter) {
        Integer[] input = {};

        sorter.sort(input);

        assertArrayEquals(new Integer[0], input);
    }

    @DisplayName("单元素")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsSingleElement(SortCase sorter) {
        Integer[] input = {42};

        sorter.sort(input);

        assertArrayEquals(new Integer[]{42}, input);
    }

    @DisplayName("两元素")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsTwoElements(SortCase sorter) {
        Integer[] alreadyAscending = {1, 2};
        Integer[] descending = {2, 1};

        sorter.sort(alreadyAscending);
        sorter.sort(descending);

        assertArrayEquals(new Integer[]{1, 2}, alreadyAscending);
        assertArrayEquals(new Integer[]{1, 2}, descending);
    }

    @DisplayName("已升序")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void keepsAlreadySortedArray(SortCase sorter) {
        Integer[] input = IntStream.range(0, 100).boxed().toArray(Integer[]::new);
        Integer[] expected = input.clone();

        sorter.sort(input);

        assertArrayEquals(expected, input);
    }

    @DisplayName("完全逆序")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsReverseSortedArray(SortCase sorter) {
        Integer[] input = IntStream.range(0, 100)
                .map(i -> 99 - i)
                .boxed()
                .toArray(Integer[]::new);
        Integer[] expected = input.clone();
        Arrays.sort(expected);

        sorter.sort(input);

        assertArrayEquals(expected, input);
    }

    @DisplayName("全部元素相等")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsAllEqualElements(SortCase sorter) {
        Integer[] input = new Integer[100];
        Arrays.fill(input, 7);
        Integer[] expected = input.clone();

        sorter.sort(input);

        assertArrayEquals(expected, input);
    }

    @DisplayName("含重复元素")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsDuplicateElements(SortCase sorter) {
        Integer[] input = {3, 1, 3, 2, 1, 3, 2, 2, 1};
        Integer[] expected = input.clone();
        Arrays.sort(expected);

        sorter.sort(input);

        assertArrayEquals(expected, input);
    }

    @DisplayName("随机整数与参考排序一致")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void matchesReferenceOnRandomIntegers(SortCase sorter) {
        long seed = 20261204L;
        Random random = new Random(seed);
        int[] sizes = {0, 1, 2, 3, 4, 5, 10, 50, 200, 1000};

        for (int size : sizes) {
            for (int round = 0; round < 5; round++) {
                Integer[] input = randomIntegers(random, size);
                Integer[] expected = input.clone();
                Arrays.sort(expected);

                sorter.sort(input);

                assertArrayEquals(expected, input,
                        "seed=" + seed + ", size=" + size + ", round=" + round);
            }
        }
    }

    @DisplayName("字符串按字典序")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsStringsLexicographically(SortCase sorter) {
        String[] input = {"pear", "apple", "orange", "apple", "banana", "pear", "kiwi"};
        String[] expected = input.clone();
        Arrays.sort(expected);

        sorter.sort(input);

        assertArrayEquals(expected, input);
    }

    @DisplayName("自定义 Comparable 按自然序")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void sortsCustomComparableByNaturalOrder(SortCase sorter) {
        long seed = 20261205L;
        Random random = new Random(seed);
        Item[] input = new Item[200];
        for (int i = 0; i < input.length; i++) {
            input[i] = new Item(random.nextInt(30));
        }
        Item[] expected = input.clone();
        Arrays.sort(expected);

        sorter.sort(input);

        assertArrayEquals(expected, input, "seed=" + seed);
    }

    // ==================== 比较器重载契约 ====================

    @DisplayName("比较器决定顺序")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("comparatorSortCases")
    void usesGivenComparator(SortCase sorter) {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Integer[] input = {3, 1, 2, 5, 4};

        sorter.sort(input, reverse);

        assertArrayEquals(new Integer[]{5, 4, 3, 2, 1}, input);
    }

    @DisplayName("比较器可排序非 Comparable 元素")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("comparatorSortCases")
    void sortsNonComparableElementsWithComparator(SortCase sorter) {
        Comparator<Box> byValue = Comparator.comparingInt(Box::value);
        Box[] input = {new Box(3), new Box(1), new Box(2)};

        sorter.sort(input, byValue);

        assertArrayEquals(new Box[]{new Box(1), new Box(2), new Box(3)}, input);
    }

    @DisplayName("比较器随机对拍")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("comparatorSortCases")
    void matchesReferenceWithComparatorOnRandomIntegers(SortCase sorter) {
        long seed = 20261207L;
        Random random = new Random(seed);
        Comparator<Integer> reverse = Comparator.reverseOrder();
        int[] sizes = {0, 1, 2, 3, 4, 5, 10, 50, 200, 1000};

        for (int size : sizes) {
            for (int round = 0; round < 5; round++) {
                Integer[] input = randomIntegers(random, size);
                Integer[] expected = input.clone();
                Arrays.sort(expected, reverse);

                sorter.sort(input, reverse);

                assertArrayEquals(expected, input,
                        "seed=" + seed + ", size=" + size + ", round=" + round);
            }
        }
    }

    // ==================== 稳定性 ====================

    @DisplayName("稳定性（自然序，固定样例）")
    @Tag("stability")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void naturalSortKeepsEqualKeysInOriginalOrderOnFixedCase(SortCase sorter) {
        Keyed[] input = {
                new Keyed(4, 0),
                new Keyed(4, 1),
                new Keyed(2, 2),
                new Keyed(1, 3)
        };
        Keyed[] expected = stableOrder(input);

        sorter.sort(input);

        assertArrayEquals(expected, input, "相等键的相对顺序发生了变化");
    }

    @DisplayName("稳定性（自然序，随机）")
    @Tag("stability")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("naturalSortCases")
    void naturalSortKeepsEqualKeysInOriginalOrderOnRandomInputs(SortCase sorter) {
        long seed = 20261208L;
        Random random = new Random(seed);
        int[] sizes = {2, 3, 5, 10, 50, 200};

        for (int size : sizes) {
            for (int round = 0; round < 10; round++) {
                Keyed[] input = randomKeyed(random, size, Math.max(2, size / 3));
                Keyed[] expected = stableOrder(input);

                sorter.sort(input);

                assertArrayEquals(expected, input,
                        "seed=" + seed + ", size=" + size + ", round=" + round);
            }
        }
    }

    @DisplayName("稳定性（比较器，固定样例）")
    @Tag("stability")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("comparatorSortCases")
    void comparatorSortKeepsEqualKeysInOriginalOrderOnFixedCase(SortCase sorter) {
        Comparator<Keyed> byKey = Comparator.comparingInt(Keyed::key);
        Keyed[] input = {
                new Keyed(4, 0),
                new Keyed(4, 1),
                new Keyed(2, 2),
                new Keyed(1, 3)
        };
        Keyed[] expected = stableOrder(input);

        sorter.sort(input, byKey);

        assertArrayEquals(expected, input, "相等键的相对顺序发生了变化");
    }

    @DisplayName("稳定性（比较器，随机）")
    @Tag("stability")
    @ParameterizedTest(name = "{0}：{displayName}")
    @MethodSource("comparatorSortCases")
    void comparatorSortKeepsEqualKeysInOriginalOrderOnRandomInputs(SortCase sorter) {
        long seed = 20261209L;
        Random random = new Random(seed);
        Comparator<Keyed> byKey = Comparator.comparingInt(Keyed::key);
        int[] sizes = {2, 3, 5, 10, 50, 200};

        for (int size : sizes) {
            for (int round = 0; round < 10; round++) {
                Keyed[] input = randomKeyed(random, size, Math.max(2, size / 3));
                Keyed[] expected = stableOrder(input);

                sorter.sort(input, byKey);

                assertArrayEquals(expected, input,
                        "seed=" + seed + ", size=" + size + ", round=" + round);
            }
        }
    }

    // ==================== 辅助方法 ====================

    private static Integer[] randomIntegers(Random random, int size) {
        Integer[] array = new Integer[size];
        int bound = Math.max(1, 2 * size + 1);
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(bound) - size;
        }
        return array;
    }

    private static Keyed[] randomKeyed(Random random, int size, int keyRange) {
        Keyed[] array = new Keyed[size];
        for (int i = 0; i < size; i++) {
            array[i] = new Keyed(random.nextInt(keyRange), i);
        }
        return array;
    }

    private static Keyed[] stableOrder(Keyed[] input) {
        Integer[] indices = IntStream.range(0, input.length).boxed().toArray(Integer[]::new);
        Arrays.sort(indices, Comparator
                .comparingInt((Integer index) -> input[index].key())
                .thenComparingInt(index -> index));

        Keyed[] expected = new Keyed[input.length];
        for (int i = 0; i < input.length; i++) {
            expected[i] = input[indices[i]];
        }
        return expected;
    }

    private record Item(int key) implements Comparable<Item> {
        @Override
        public int compareTo(Item other) {
            return Integer.compare(key, other.key);
        }
    }

    private record Keyed(int key, int seq) implements Comparable<Keyed> {
        @Override
        public int compareTo(Keyed other) {
            return Integer.compare(key, other.key);
        }
    }

    private record Box(int value) {
    }

    record SortCase(Class<?> type, Method naturalSort, Method comparatorSort) {

        static SortCase of(Class<?> type) {
            Method natural = findSortMethod(type, 1);
            if (natural == null) {
                throw new IllegalArgumentException(type.getName()
                        + " 缺少 public void sort(X[] array) 方法");
            }
            return new SortCase(type, natural, findSortMethod(type, 2));
        }

        @Override
        public String toString() {
            return type.getSimpleName();
        }

        void sort(Object[] array) {
            invoke(naturalSort, array);
        }

        void sort(Object[] array, Comparator<?> comparator) {
            if (comparatorSort == null) {
                throw new IllegalStateException(type.getSimpleName()
                        + " 没有 sort(X[], Comparator) 重载");
            }
            invoke(comparatorSort, array, comparator);
        }

        private void invoke(Method method, Object[] array, Object... extraArguments) {
            Object[] arguments = new Object[extraArguments.length + 1];
            arguments[0] = array;
            System.arraycopy(extraArguments, 0, arguments, 1, extraArguments.length);

            try {
                method.invoke(target(method), arguments);
            } catch (ReflectiveOperationException exception) {
                Throwable cause = exception instanceof InvocationTargetException
                        ? exception.getCause()
                        : exception;
                throw new AssertionError(type.getSimpleName() + ".sort 调用失败", cause);
            }
        }

        private Object target(Method method) throws ReflectiveOperationException {
            if (Modifier.isStatic(method.getModifiers())) {
                return null;
            }
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        }

        private static Method findSortMethod(Class<?> type, int parameterCount) {
            List<Method> candidates = Arrays.stream(type.getMethods())
                    .filter(method -> method.getName().equals("sort"))
                    .filter(method -> !method.isBridge() && !method.isSynthetic())
                    .filter(method -> method.getReturnType() == void.class)
                    .filter(method -> method.getParameterCount() == parameterCount)
                    .filter(method -> method.getParameterTypes()[0].isArray())
                    .filter(method -> parameterCount == 1
                            || Comparator.class.isAssignableFrom(method.getParameterTypes()[1]))
                    .toList();

            if (candidates.size() > 1) {
                throw new IllegalArgumentException(type.getName()
                        + " 存在多个候选 sort 重载：" + candidates);
            }
            return candidates.isEmpty() ? null : candidates.get(0);
        }
    }
}
