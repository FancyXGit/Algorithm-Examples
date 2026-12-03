package UnionFind;

public class UF {

    private final int[] data;
    private int cnt;
    private final int size;

    public UF(int n){
        if (n <= 0){
            throw new IllegalArgumentException("n must be greater than 0");
        }

        data = new int[n];
        for (int i = 0; i < n; i++){
            data[i] = i;
        }
        cnt = n;
        size = n;
    }

    private void validate(int p){
        if (p < 0 || p >= size){
            throw new IllegalArgumentException("argument must be in [0, n)");
        }
    }

    public void union(int p, int q){
        validate(p);
        validate(q);

        int q_root = find(q);
        int p_root = find(p);
        if (q_root == p_root){
            return;
        }
        data[q_root] = p_root;
        cnt--;
    }

    public int find(int p){
        validate(p);

        while (data[p] != p){
            p = data[p];
        }
        return p;
    }

    public boolean connected(int p, int q){
        validate(p);
        validate(q);

        return find(p) == find(q);
    }

    public int count(){
        return cnt;
    }
}
