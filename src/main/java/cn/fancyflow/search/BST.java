package cn.fancyflow.search;

import java.util.ArrayDeque;
import java.util.Iterator;

public class BST<Key extends Comparable<? super Key>, Value> implements Iterable<Key>{

    private class Node{
        private Key key;
        private Value val;

        private Node left;
        private Node right;

        // 以该Node为根的子树大小
        private int size;

        public Node(Key key, Value val){
            this.key = key;
            this.val = val;
            this.size = 1;
        }
    }

    private Node root;

    public BST(){
        root = null;
    }

    public int size(){
        return size(root);
    }

    private int size(Node node){
        return node == null ? 0 : node.size;
    }

    public Value get(Key key){
        Node node = getRecursive(root, key);
        return node == null ? null : node.val;
    }

    private Node getRecursive(Node node, Key key){
        // 契约：返回以node为根的子树中为key的节点
        // 没有则返回null

        // 基态：空树
        if (node == null){
            return null;
        }

        // 中间态
        // 左右子树某个返回找到的值，契约成立
        int cmp = key.compareTo(node.key);
        if (cmp < 0) return getRecursive(node.left, key);
        else if (cmp > 0) return getRecursive(node.right, key);
        else return node;
    }

    public void put(Key key, Value val){
        if (key == null) throw new IllegalArgumentException("put(): key can't be null");
        if (val == null){
            delete(key);
            return;
        }
        root = putRecursive(root, key, val);
    }

    private Node putRecursive(Node node, Key key, Value val){
        // 契约：将key-val插入到以node为根的子树中
        // 返回插入之后子树的根节点

        // 基态1：空树
        if (node == null){
            return new Node(key, val);
        }

        int cmp = key.compareTo(node.key); // cmp > 0 <==> key > node

        // 中间态
        // 根据大小分别放入左右子树
        // 根据契约返回插入好了的左右子树，契约成立
        if (cmp < 0) node.left = putRecursive(node.left, key, val);
        else if (cmp > 0) node.right = putRecursive(node.right, key, val);
        else node.val = val; // 相等更新

        node.size = 1 + size(node.left) + size(node.right);
        return node;
    }

    public Key min(){
        if (root == null) return null;
        return minRecursive(root).key;
    }

    private Node minRecursive(Node node){
        if (node == null) return null;
        if (node.left == null) return node;
        return minRecursive(node.left);
    }

    // 小于等于key的最大键
    public Key floor(Key key){
        Node node = floorRecursive(root, key);
        if (node == null) return null;
        else return node.key;
    }

    private Node floorRecursive(Node node, Key key){
        // 契约：返回node为根的子树中小于等于key的最大键

        // 基态：为空返回null
        if (node == null) return null;

        int cmp = key.compareTo(node.key);
        if (cmp == 0) return node; // 等于直接返回
        else if (cmp < 0) return floorRecursive(node.left, key); // key比node小，只可能在左子树
        else{ // key比node大，node可以作为候选，看右子树有没有
            Node right = floorRecursive(node.right, key);
            if (right == null) return node;
            else return right;
        }
    }

    public Key select(int k){
        return selectRecursive(root, k).key;
    }

    private Node selectRecursive(Node node, int k){
        // 契约：返回子树中排序为k的node(即正好有k个元素小于它，k从0开始)

        // 基态1：空树
        if (node == null) return null;

        int leftSize = size(node.left);
        // 基态2：左子树大小正好为k
        if (leftSize == k) return node;
        // 中间态，左子树大小比k大，等价于去左子树找排序为k的node
        else if (leftSize > k) return selectRecursive(node.left, k);
        // 左子树比k小，等价于去右子树找排序为k - 1 - leftSize的node
        else return selectRecursive(node.right, k - 1 - leftSize);
    }

    public int rank(Key key){
        return rankRecursive(root, key);
    }

    private int rankRecursive(Node node, Key key){
        // 契约：返回以node为根的树里面小于key的节点数

        if (node == null) return 0;
        int cmp = key.compareTo(node.key);
        if (cmp == 0) return size(node.left);
        else if (cmp < 0) return rankRecursive(node.left, key);
        else return size(node.left) + 1 + rankRecursive(node.right, key);
    }

    public void deleteMin(){
        root = deleteMinRecursive(root);
    }

    private Node deleteMinRecursive(Node node){
        // 契约：删除以node为根的子树中的最小节点，并返回删除后的子树根节点
        if (node == null) return null;

        if (node.left == null) return node.right; // 剔除自己，根现在为右孩子

        node.left = deleteMinRecursive(node.left);
        node.size = 1 + size(node.left) + size(node.right);
        return node;
    }

    public void delete(Key key){
        // 将待删除的节点与该节点为根的子树的右子树中最小的节点交换
        // 然后删除交换后的节点
        // 实际做法是找到右子树最小的节点之后删除，再将待删除节点换为该节点
        if (key == null) throw new IllegalArgumentException("delete(): can't delete a null key");
        root = deleteRecursive(root, key);
    }

    private Node deleteRecursive(Node node, Key key){
        // 返回删除key之后的根节点
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) node.left = deleteRecursive(node.left, key);
        else if (cmp > 0) node.right = deleteRecursive(node.right, key);
        else{
            // 左右孩子不全
            if (node.left == null) return node.right;
            else if (node.right == null) return node.left;
            else{
                Node rightMin = minRecursive(node.right);
                Node rightRoot = deleteMinRecursive(node.right);
                rightMin.left = node.left;
                rightMin.right = rightRoot;
                node = rightMin;
            }
        }
        node.size = 1 + size(node.left) + size(node.right);
        return node;
    }

    @Override
    public Iterator<Key> iterator() {
        return new BSTIterator();
    }

    private class BSTIterator implements Iterator<Key>{

        private final ArrayDeque<Node> stack;

        public BSTIterator(){
            stack = new ArrayDeque<>();
            pushLeft(root);
        }

        private void pushLeft(Node node){
            // 一直向左走，将所有路过的节点加入stack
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
            // 栈弹出节点
            // 弹出时将右孩子加到栈顶，同时从右孩子为根一直往左走
            Node pop = stack.pop();
            if (pop.right != null){
                pushLeft(pop.right);
            }
            return pop.key;
        }
    }
}
