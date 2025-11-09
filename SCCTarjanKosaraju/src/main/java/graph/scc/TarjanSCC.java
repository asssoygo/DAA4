package graph.scc;

import graph.model.Graph;
import metrics.Metrics;
import java.util.*;

public class TarjanSCC implements SCCFinder {
    private final Graph g; private final Metrics mt;
    private int idxCounter=0; private int[] idx, low; private boolean[] onStack; private Deque<Integer> st;
    private final List<List<Integer>> res = new ArrayList<>();

    public TarjanSCC(Graph g, Metrics mt){ this.g=g; this.mt=mt; }

    @Override public List<List<Integer>> findSCC(){
        int n=g.n; idx=new int[n]; low=new int[n]; onStack=new boolean[n]; Arrays.fill(idx,-1); st=new ArrayDeque<>();
        for(int v=0; v<n; v++) if(idx[v]==-1) dfs(v);
        return res;
    }

    private void dfs(int v){
        mt.inc("scc.tarjan.dfsCalls");
        idx[v]=low[v]=idxCounter++; st.push(v); onStack[v]=true; mt.inc("scc.tarjan.stackPush");
        for(var e: g.getEdges(v)){
            mt.inc("scc.tarjan.edgesVisited");
            int w=e.to;
            if(idx[w]==-1){ dfs(w); low[v]=Math.min(low[v],low[w]); }
            else if(onStack[w]) low[v]=Math.min(low[v],idx[w]);
        }
        if(low[v]==idx[v]){
            List<Integer> comp=new ArrayList<>();
            int w;
            do{ w=st.pop(); onStack[w]=false; comp.add(w); mt.inc("scc.tarjan.stackPop"); } while(w!=v);
            res.add(comp);
        }
    }
}
