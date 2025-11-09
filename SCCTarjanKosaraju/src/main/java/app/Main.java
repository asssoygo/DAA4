package app;

import graph.io.GraphLoader;
import graph.model.Graph;
import graph.scc.*;
import graph.topo.TopoSortKahn;
import graph.dagsp.*;
import metrics.*;

import java.io.File;
import java.util.*;

public class Main {

    static int chooseSource(CondensationGraph cg){
        // источник: любой компонент с indegree=0 (берём наименьший id)
        int n=cg.adj.size(); int[] indeg=new int[n];
        for(int u=0; u<n; u++) for(int v: cg.adj.get(u)) indeg[v]++;
        for(int i=0;i<n;i++) if(indeg[i]==0) return i;
        return 0;
    }
    static int chooseTarget(CondensationGraph cg){
        // сток: любой компонент с outdegree=0 (берём наибольший id)
        for(int i=cg.adj.size()-1; i>=0; --i) if(cg.adj.get(i).isEmpty()) return i;
        return cg.adj.size()-1;
    }
    static List<Integer> rebuildPath(int target, int[] parent){
        ArrayList<Integer> path=new ArrayList<>();
        for(int v=target; v!=-1; v=parent[v]) path.add(v);
        Collections.reverse(path); return path;
    }

    public static void main(String[] args) throws Exception {
        String dataDir = (args.length>0)? args[0] : "src/main/data";
        File dir = new File(dataDir);
        if(!dir.exists()) throw new RuntimeException("No data dir: "+dataDir);

        System.out.println("Weight model: EDGE WEIGHTS; single-source from component with indegree=0\n");

        // Итоговая сводка в табличном виде
        System.out.println("Dataset; n; m; #SCC; Tarjan(ms); Kosaraju(ms); TopoOps; RelaxShort; RelaxLong; ShortestLen; LongestLen");

        for(File f: Objects.requireNonNull(dir.listFiles((d,name)->name.endsWith(".json")))){
            Graph g = GraphLoader.load(f.getPath());
            int m = 0; for(int v=0; v<g.n; v++) m += g.getEdges(v).size();

            // Tarjan
            Metrics mtTarjan = new Metrics();
            List<List<Integer>> sccTarjan;
            try(Stopwatch sw = new Stopwatch(mtTarjan)){
                sccTarjan = new TarjanSCC(g, mtTarjan).findSCC();
            }

            // Kosaraju
            Metrics mtKosaraju = new Metrics();
            List<List<Integer>> sccKosa;
            try(Stopwatch sw = new Stopwatch(mtKosaraju)){
                sccKosa = new KosarajuSCC(g, mtKosaraju).findSCC();
            }

            // Берём SCC из Tarjan (эквивалентны)
            CondensationGraph cg = new CondensationGraph(g, sccTarjan);

            // Topo
            Metrics mtTopo = new Metrics();
            List<Integer> topo = TopoSortKahn.sort(cg.adj.size(), cg.adj, mtTopo);

            // Выбор source/target компонент
            int srcComp = chooseSource(cg);
            int trgComp = chooseTarget(cg);

            // Считаем пути на конденсации (вес ребра = 1 по умолчанию? нет — берём суммой рёбер между компонентами как 1)
            // Для простоты считаем веса рёбер конденсированного графа = 1.
            // Тогда длина — число компонент/шагов. Это соответствует формулировке задания на DAG.
            // Для демонстрации путей внутри исходного графа можно дополнить позже.

            // Строим фиктивный DAG-граф из конденсации с весом 1
            Graph dag = new Graph(cg.adj.size());
            for(int u=0; u<cg.adj.size(); u++) for(int v: cg.adj.get(u)) dag.addEdge(u,v,1);

            // Shortest / Longest на DAG
            int[] pS = new int[dag.n], pL = new int[dag.n];
            Metrics mtSP = new Metrics(), mtLP = new Metrics();
            int[] distS, distL;
            try(Stopwatch sw = new Stopwatch(mtSP)){ distS = ShortestPathDAG.run(dag, srcComp, topo, pS, mtSP); }
            try(Stopwatch sw = new Stopwatch(mtLP)){ distL = LongestPathDAG.run(dag, srcComp, topo, pL, mtLP); }

            List<Integer> sp = rebuildPath(trgComp, pS);
            List<Integer> lp = rebuildPath(trgComp, pL);

            System.out.printf(Locale.US,
                    "%s; %d; %d; %d; %.3f; %.3f; %d; %d; %d; %s; %s%n",
                    f.getName(), g.n, m, sccTarjan.size(),
                    mtTarjan.timeNanos/1e6, mtKosaraju.timeNanos/1e6,
                    mtTopo.get("topo.queuePush")+mtTopo.get("topo.queuePop"),
                    mtSP.get("dagsp.relax.shortest"), mtLP.get("dagsp.relax.longest"),
                    (distS[trgComp]==Integer.MAX_VALUE? "INF" : String.valueOf(distS[trgComp])),
                    (distL[trgComp]==Integer.MIN_VALUE? "-INF" : String.valueOf(distL[trgComp]))
            );

            // При желании печатаем сами порядки/пути
            // System.out.println("Topo: "+topo);
            // System.out.println("Shortest path comps: "+sp);
            // System.out.println("Longest  path comps: "+lp);
        }
    }
}
