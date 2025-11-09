package graph.io;

import graph.model.Graph;
import org.json.simple.*;
import org.json.simple.parser.JSONParser;

import java.io.FileReader;

public class GraphLoader {

    public static Graph load(String path) throws Exception {
        JSONObject root = (JSONObject) new JSONParser().parse(new FileReader(path));

        // number of vertices
        int n = ((Long) root.get("n")).intValue();
        Graph g = new Graph(n);

        JSONArray edges = (JSONArray) root.get("edges");

        for (Object obj : edges) {
            JSONObject e = (JSONObject) obj;

            // Support both formats: (from,to,weight) and (u,v,w)
            int from = toInt(e.get("from"), e.get("u"));
            int to   = toInt(e.get("to"),   e.get("v"));
            int w    = toInt(e.get("weight"), e.get("w"));

            g.addEdge(from, to, w);
        }

        return g;
    }

    private static int toInt(Object primary, Object fallback) {
        Object val = (primary != null ? primary : fallback);
        return ((Long) val).intValue();
    }
}
