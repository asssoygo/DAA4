package metrics;

import java.util.HashMap;
import java.util.Map;

public class Metrics {
    public long timeNanos = 0;
    private final Map<String, Long> counters = new HashMap<>();
    public void inc(String name){ counters.merge(name,1L,Long::sum); }
    public void add(String name,long v){ counters.merge(name,v,Long::sum); }
    public long get(String name){ return counters.getOrDefault(name,0L); }
    public Map<String,Long> all(){ return counters; }
}
