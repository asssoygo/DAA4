package basic;

import graph.model.Graph;
import graph.scc.TarjanSCC;
import graph.scc.SCCFinder;
import metrics.Metrics;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SmokeTests {
    @Test
    void lineDAG_has_n_singletonSCC(){
        Graph g=new Graph(4);
        g.addEdge(0,1,1); g.addEdge(1,2,1); g.addEdge(2,3,1);
        SCCFinder f=new TarjanSCC(g,new Metrics());
        List<List<Integer>> scc=f.findSCC();
        assertEquals(4, scc.size());
    }
}
