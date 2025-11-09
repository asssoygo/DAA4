package graph.dagsp;

import graph.model.Graph;
import metrics.Metrics;
import java.util.*;

public class LongestPathDAG {
    public static int[] run(Graph g, int s, List<Integer> topo, int[] parent, Metrics mt){
        int n=g.n; int[] dist=new int[n]; Arrays.fill(dist,Integer.MIN_VALUE); Arrays.fill(parent,-1); dist[s]=0;
        for(int u: topo)
            for(var e: g.getEdges(u))
                if(dist[u]!=Integer.MIN_VALUE && dist[e.to] < dist[u]+e.weight){
                    dist[e.to] = dist[u]+e.weight; parent[e.to]=u; mt.inc("dagsp.relax.longest");
                }
        return dist;
    }
}
