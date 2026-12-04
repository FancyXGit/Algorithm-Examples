package cn.fancyflow.unionfind;

public class UF {

    private final int[] data;
    private final int[] weight;
    private int cnt;
    private final int size;

    public UF(int n){
        if (n <= 0){
            throw new IllegalArgumentException("n must be greater than 0");
        }

        data = new int[n];
        weight = new int[n];
        for (int i = 0; i < n; i++){
            data[i] = i;
            weight[i] = 1;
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
        int q_weight = weight[q_root];
        int p_weight = weight[p_root];
        if (q_weight > p_weight){
            data[p_root] = q_root;
            weight[q_root] += p_weight;
        }
        else{
            data[q_root] = p_root;
            weight[p_root] += q_weight;
        }

        cnt--;
    }

    public int find(int p){
        validate(p);

        while (data[p] != p){
            // 展平操作，直接指向祖父节点
            // 这样不必在循环结束找到根之后，再一次循环把路上所有节点指向根
            data[p] = data[data[p]];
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

    // TEST
    int weightOf(int p){
        return weight[find(p)];
    }
}
