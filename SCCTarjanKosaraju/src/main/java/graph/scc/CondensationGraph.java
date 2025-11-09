package graph.scc;

import graph.model.Graph;
import java.util.*;

public class CondensationGraph {
    public final int[] compId;
    public final List<List<Integer>> comps;
    public final List<Set<Integer>> adj;

    public CondensationGraph(Graph g, List<List<Integer>> scc){
        comps = scc;
        compId = new int[g.n];
        for(int cid=0; cid<scc.size(); cid++) for(int v: scc.get(cid)) compId[v]=cid;
        adj = new ArrayList<>(); for(int i=0;i<scc.size();i++) adj.add(new HashSet<>());
        for(int v=0; v<g.n; v++){
            int from=compId[v];
            for(var e: g.getEdges(v)){
                int to=compId[e.to];
                if(from!=to) adj.get(from).add(to);
            }
        }
    }
}
