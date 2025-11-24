import java.util.*;

class Graph {
    private Map<Integer, List<Edge>> adjList;
    private List<int[]> customLinks;

    static class Edge {
        int dest;
        int weight;

        Edge(int dest, int weight) {
            this.dest = dest;
            this.weight = weight;
        }
    }

    public Graph() {
        adjList = new HashMap<>();
        customLinks = new ArrayList<>();

        for (int i = 1; i <= 64; i++) {
            adjList.put(i, new ArrayList<>());
        }

        for (int i = 1; i < 64; i++) {
            addEdge(i, i + 1, 1);
            addEdge(i + 1, i, 1);
        }

        addCustomLink(3, 22);
        addCustomLink(10, 35);
        addCustomLink(15, 44);
        addCustomLink(28, 52);
        addCustomLink(40, 60);
    }

    private void addEdge(int src, int dest, int weight) {
        adjList.get(src).add(new Edge(dest, weight));
    }

    private void addCustomLink(int from, int to) {
        customLinks.add(new int[]{from, to});
        addEdge(from, to, 1);
        addEdge(to, from, 1);
    }

    public List<int[]> getCustomLinks() {
        return customLinks;
    }

    public List<Integer> dijkstra(int start, int end) {
        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> prev = new HashMap<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));

        for (int i = 1; i <= 64; i++) {
            dist.put(i, Integer.MAX_VALUE);
        }
        dist.put(start, 0);
        pq.offer(new int[]{start, 0});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0];
            int d = curr[1];

            if (d > dist.get(u)) continue;

            for (Edge edge : adjList.get(u)) {
                int v = edge.dest;
                int newDist = dist.get(u) + edge.weight;

                if (newDist < dist.get(v)) {
                    dist.put(v, newDist);
                    prev.put(v, u);
                    pq.offer(new int[]{v, newDist});
                }
            }
        }

        List<Integer> path = new ArrayList<>();
        for (Integer at = end; at != null; at = prev.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);

        return path.isEmpty() || path.get(0) != start ? new ArrayList<>() : path;
    }

    public boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
