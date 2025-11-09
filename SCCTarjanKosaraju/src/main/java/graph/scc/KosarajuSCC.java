package graph.scc;

import graph.model.Graph;
import metrics.Metrics;
import java.util.*;

public class KosarajuSCC implements SCCFinder {
    private final Graph g; private final Metrics mt;
    public KosarajuSCC(Graph g, Metrics mt){ this.g=g; this.mt=mt; }

    @Override public List<List<Integer>> findSCC(){
        int n=g.n; boolean[] vis=new boolean[n]; List<Integer> order=new ArrayList<>();
        for(int v=0; v<n; v++) if(!vis[v]) dfs1(v,vis,order);
        Graph gr = reverse();
        Arrays.fill(vis,false);
        List<List<Integer>> out = new ArrayList<>();
        Collections.reverse(order);
        for(int v: order) if(!vis[v]){ List<Integer> comp=new ArrayList<>(); dfs2(gr,v,vis,comp); out.add(comp); }
        return out;
    }

    private void dfs1(int v, boolean[] vis, List<Integer> order){
        if(vis[v]) return; vis[v]=true; mt.inc("scc.kosaraju.dfs1");
        for(var e: g.getEdges(v)){ mt.inc("scc.kosaraju.edgesVisited"); dfs1(e.to,vis,order); }
        order.add(v);
    }
    private void dfs2(Graph gr, int v, boolean[] vis, List<Integer> comp){
        if(vis[v]) return; vis[v]=true; mt.inc("scc.kosaraju.dfs2"); comp.add(v);
        for(var e: gr.getEdges(v)){ mt.inc("scc.kosaraju.edgesVisitedT"); dfs2(gr,e.to,vis,comp); }
    }
    private Graph reverse(){
        Graph r=new Graph(g.n);
        for(int v=0; v<g.n; v++) for(var e: g.getEdges(v)) r.addEdge(e.to,e.from,e.weight);
        return r;
    }
}
