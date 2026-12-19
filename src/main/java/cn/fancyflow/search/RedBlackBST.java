package cn.fancyflow.search;

import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * <p>左倾红黑树的实施</p>
 *
 * <p>红黑树本质上是2-3树的另一种表示，红边表示相连节点在2-3树中是一个3-节点，黑边就是2-3树的边</p>
 *
 * <p>因此红黑树具有2-3树的很好的性质，2-3树到每个叶子节点的长度相同，对应红黑树到每个叶子节点的黑边数量相同。因此相较于BST，红黑树是自平衡的，在最坏情况下仍能够保持查找效率，而不会退化为链表</p>
 */
public class RedBlackBST<Key extends Comparable<? super Key>, Value> implements Iterable<Key> {

    private final static boolean RED = true;
    private final static boolean BLACK = false;

    private class Node{
        private Key key;
        private Value val;

        private Node left;
        private Node right;

        private boolean color;  // 表示父边的颜色
        private int size;

        private Node(Key key, Value val, boolean color){
            this.key = key;
            this.val = val;
            this.color = color;
            this.size = 1;
        }
    }

    private Node root;

    public RedBlackBST(){
        root = null;
    }

    private boolean isRed(Node h){
        if (h == null) return false;
        return h.color;
    }

    /**
     * <p>左旋操作</p>
     *
     * <p>对于父节点{@code h}，如果它的右孩子是红的（即右边是红的），需要旋转到左边</p>
     *
     * <p>方法只考虑以{@code h}为根的子树，将根的红右边旋转至左倾</p>
     *
     * <p>要求节点{@code h}的右孩子不为空，且右边是红的</p>
     *
     * @param h 父节点
     * @return 返回左旋以后子树新的根
     */
    private Node rotateLeft(Node h){

        assert h != null && h.right != null;
        assert isRed(h.right);

        Node x = h.right;
        // 左倾
        h.right = x.left;
        x.left = h;
        // 设置颜色
        x.color = h.color; // 子树根节点的颜色应该保持不变，例如之后插入出现的两个连续左倾红边，第二个红边应该右倾，第一个红边暂时不变
        h.color = RED;
        // 重要！！！维护大小
        x.size = h.size;
        h.size = size(h.left) + size(h.right) + 1;

        return x;
    }

    /**
     * <p>右旋操作，左倾操作的逆操作</p>
     *
     * <p>要求子树根节点{@code h}的左孩子不为空，且左边是红的</p>
     *
     * @param h 父节点，只考虑以{@code h}为根的子树
     * @return 返回旋转之后子树新的根
     */
    private Node rotateRight(Node h){

        assert h != null && h.left != null;
        assert isRed(h.left);

        Node x = h.left;

        h.left = x.right;
        x.right = h;

        x.color = h.color;
        h.color = RED;

        x.size = h.size;
        h.size = size(h.left) + size(h.right) + 1;

        return x;
    }

    /**
     * <p>更换颜色</p>
     *
     * <p>当一个节点的左右孩子都是红色的时候，相当于2-3树的3-节点</p>
     *
     * <p>此时2-3树需要分裂，将中间的元素上移到根节点。对应红黑树将两个孩子的颜色都变成黑的，自己变成红的</p>
     *
     * <p>要求左右孩子都不为空，且节点自己入边是黑的，两条出边是红的</p>
     *
     * <p>红黑树形状不会发生变化，仅仅是变了边的颜色</p>
     */
    private void flipColors(Node h){

        assert h != null && h.left != null && h.right != null;
        assert !isRed(h) && isRed(h.left) && isRed(h.right);

        h.left.color = BLACK;
        h.right.color = BLACK;
        h.color = RED;
    }

    public int size(){
        return size(root);
    }

    private int size(Node h){
        return h == null ? 0 : h.size;
    }

    /**
     * {@code get()}与BST的{@code get()}完全一致
     */
    public Value get(Key key){
        Node node = getRecursive(root, key);
        return node == null ? null : node.val;
    }
    private Node getRecursive(Node node, Key key){
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) return getRecursive(node.left, key);
        else if (cmp > 0) return getRecursive(node.right, key);
        else return node;
    }

    public void put(Key key, Value val){
        if (val == null){
            delete(key);
            return;
        }
        root = putRecursive(root, key, val);
        root.color = BLACK;
        assert validate();
        // printTree();
    }

    /**
     * <p>契约：将{@code key-value}插入到以{@code h}为根的子树中，同时返回经过变换之后合法的红黑树</p>
     * @param h 根节点
     * @param key 键
     * @param val 值
     * @return 插入完成之后新的根节点
     */
    private Node putRecursive(Node h, Key key, Value val){
        // 基态：空树，直接返回新建的红节点
        if (h == null) return new Node(key, val, RED);

        // 中间态
        int cmp = key.compareTo(h.key);
        if (cmp > 0) h.right = putRecursive(h.right, key, val);
        else if (cmp < 0) h.left = putRecursive(h.left, key, val);
        else{
            h.val = val;
            return h;
        }

        // 变换颜色
        // 子树插入返回之后，根节点只会有三种不合法的状态
        // 1. 从根节点开始左边黑右边红 : 将根节点的右孩子左旋
        // 2. 从根节点开始左边红，右边黑，且左孩子的左边红，右边黑 : 将根节点右旋，变为情况3
        // 3. 根节点的两个边都是红的 : 反转颜色之后合法
        // isRed(null)返回false，因此不会发生空指针问题
        if (isRed(h.right) && !isRed(h.left)) h = rotateLeft(h);
        if (isRed(h.left) && isRed(h.left.left)) h = rotateRight(h);
        if (isRed(h.left) && isRed(h.right)) flipColors(h);

        h.size = size(h.left) + size(h.right) + 1;
        return h;
    }

    public void delete(Key key){
        throw new UnsupportedOperationException("delete() not implemented");
    }

    /**
     * 迭代器与BST完全一致
     */
    @Override
    public Iterator<Key> iterator() {
        return new RedBlackBSTIterator();
    }

    private class RedBlackBSTIterator implements Iterator<Key>{

        private final ArrayDeque<Node> stack;

        public RedBlackBSTIterator(){
            stack = new ArrayDeque<>();
            pushLeft(root);
        }

        private void pushLeft(Node node){
            if (node == null) return;
            stack.push(node);
            pushLeft(node.left);
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public Key next() {
            Node pop = stack.pop();
            if (pop.right != null) pushLeft(pop.right);
            return pop.key;
        }
    }

    /**
     * <p>检查以{@code h}为底的树是否为合法的红黑树</p>
     *
     * <p>要求<br>
     * 1. 到任何叶子节点的黑边数量都相同<br>
     * 2. 不得有两个或者多个红边相连，也就是说如果一个节点入边是红色，那么它的两个子边一定是黑色的<br>
     * 3. 所有红边必须是左倾的<br>
     * 4. 根必须是黑色</p>
     */
    boolean validate(){
        return !isRed(root) && validateRecursive(root).valid;
    }

    private validAndDepth validateRecursive(Node h){
        if (h == null) return new validAndDepth(true, 0);

        validAndDepth vdl = validateRecursive(h.left);
        validAndDepth vdr = validateRecursive(h.right);

        // 左右子树必须合法
        if (!vdl.valid || !vdr.valid) return new validAndDepth(false, 0);
        // 在左右子树合法的情况下

        // 判断是否为左倾
        // 因为左右子树都合法，所以只要判断当前根节点的右边即可
        if (isRed(h.right)) return new validAndDepth(false, 0);
        // 判断是否有多个红边相连
        // 如果自己入边是红边，检查左边是否为红
        if (isRed(h) && isRed(h.left)) return new validAndDepth(false, 0);
        // 判断到叶子节点黑边数量是否相同
        int leftDepth = vdl.depth + (isRed(h.left) ? 0 : 1);
        int rightDepth = vdr.depth + (isRed(h.right) ? 0 : 1);
        if (leftDepth != rightDepth) return new validAndDepth(false, 0);
        // 全部通过，返回true以及当前叶子节点深度
        return new validAndDepth(true, leftDepth);
    }

    private record validAndDepth(boolean valid, int depth){}

    private void printTree(){
        printTreeRecursive(root, 0);
        System.out.println();
    }

    private String mapColors(Node h){
        return isRed(h) ? "(R)" : "(B)";
    }

    private void printTreeRecursive(Node h, int depth){
        if (h == null){
            return;
        };

        String blank = "    ".repeat(depth);
        System.out.print(blank + "∟" + mapColors(h));
        System.out.println(h.key);

        printTreeRecursive(h.left, depth + 1);
        printTreeRecursive(h.right, depth + 1);
    }
}
