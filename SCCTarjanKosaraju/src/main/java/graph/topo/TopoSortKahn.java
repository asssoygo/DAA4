package graph.topo;

import metrics.Metrics;
import java.util.*;

public class TopoSortKahn {
    public static List<Integer> sort(int n, List<Set<Integer>> adj, Metrics mt){
        int[] indeg = new int[n];
        for(int u=0; u<n; u++) for(int v: adj.get(u)) indeg[v]++;
        Deque<Integer> q=new ArrayDeque<>();
        for(int i=0;i<n;i++) if(indeg[i]==0){ q.add(i); mt.inc("topo.queuePush"); }
        List<Integer> order=new ArrayList<>();
        while(!q.isEmpty()){
            int u=q.removeFirst(); mt.inc("topo.queuePop");
            order.add(u);
            for(int v: adj.get(u)) if(--indeg[v]==0){ q.addLast(v); mt.inc("topo.queuePush"); }
        }
        return order;
    }
}
