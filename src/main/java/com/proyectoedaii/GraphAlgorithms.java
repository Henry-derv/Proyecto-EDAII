package com.proyectoedaii;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public final class GraphAlgorithms {
    public record BfsStep(int number, String current, List<String> queue, List<String> discovered,
                          List<String> visited) {}
    public record BfsResult(List<String> order, List<BfsStep> steps) {}
    public record DfsEvent(int number, String action, String vertex, List<String> discovered,
                           List<String> finished) {}
    public record DfsRow(String vertex, String parent, int discovery, int finish, int component) {}
    public record DfsResult(List<String> order, List<DfsEvent> events, List<DfsRow> relation) {}
    public record KruskalStep(int number, GraphModel.Edge edge, boolean accepted, int components) {}
    public record KruskalResult(List<GraphModel.Edge> selected, List<KruskalStep> steps,
                                long totalWeight, int components) {}
    public record PrimStep(int number, String vertex, GraphModel.Edge edge, boolean startsComponent) {}
    public record PrimResult(List<GraphModel.Edge> selected, List<PrimStep> steps,
                             long totalWeight, int components) {}

    private GraphAlgorithms() {}

    public static BfsResult breadthFirst(GraphModel graph, String start) {
        int startIndex = graph.indexOf(start);
        boolean[] visited = new boolean[graph.vertexCount()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        List<String> order = new ArrayList<>();
        List<BfsStep> steps = new ArrayList<>();
        visited[startIndex] = true;
        queue.add(startIndex);
        while (!queue.isEmpty()) {
            int current = queue.remove();
            String currentName = graph.vertices().get(current);
            order.add(currentName);
            List<String> discoveredNow = new ArrayList<>();
            for (String neighborName : graph.neighborsOf(currentName)) {
                int neighbor = graph.indexOf(neighborName);
                if (!visited[neighbor]) {
                    visited[neighbor] = true;
                    queue.add(neighbor);
                    discoveredNow.add(neighborName);
                }
            }
            steps.add(new BfsStep(steps.size() + 1, currentName,
                    queue.stream().map(graph.vertices()::get).toList(), List.copyOf(discoveredNow),
                    visitedNames(graph, visited)));
        }
        return new BfsResult(List.copyOf(order), List.copyOf(steps));
    }

    public static DfsResult depthFirst(GraphModel graph, String start) {
        int count = graph.vertexCount();
        boolean[] discovered = new boolean[count];
        boolean[] finished = new boolean[count];
        int[] discoveryTime = new int[count];
        int[] finishTime = new int[count];
        int[] parent = new int[count];
        int[] component = new int[count];
        java.util.Arrays.fill(parent, -1);
        List<String> order = new ArrayList<>();
        List<DfsEvent> events = new ArrayList<>();
        List<Integer> roots = new ArrayList<>();
        roots.add(graph.indexOf(start));
        for (int i = 0; i < count; i++) {
            if (i != roots.get(0)) {
                roots.add(i);
            }
        }
        int time = 0;
        int componentNumber = 0;
        for (int root : roots) {
            if (discovered[root]) {
                continue;
            }
            componentNumber++;
            ArrayDeque<DfsFrame> stack = new ArrayDeque<>();
            discovered[root] = true;
            discoveryTime[root] = ++time;
            component[root] = componentNumber;
            order.add(graph.vertices().get(root));
            events.add(dfsEvent(events.size() + 1, "Descubre", root, graph, discovered, finished));
            stack.push(new DfsFrame(root, graph.neighborsOf(graph.vertices().get(root))));
            while (!stack.isEmpty()) {
                DfsFrame frame = stack.peek();
                if (frame.nextNeighbor < frame.neighbors.size()) {
                    int next = graph.indexOf(frame.neighbors.get(frame.nextNeighbor++));
                    if (!discovered[next]) {
                        parent[next] = frame.vertex;
                        component[next] = componentNumber;
                        discovered[next] = true;
                        discoveryTime[next] = ++time;
                        order.add(graph.vertices().get(next));
                        events.add(dfsEvent(events.size() + 1, "Descubre", next, graph, discovered, finished));
                        stack.push(new DfsFrame(next, graph.neighborsOf(graph.vertices().get(next))));
                    }
                } else {
                    stack.pop();
                    finished[frame.vertex] = true;
                    finishTime[frame.vertex] = ++time;
                    events.add(dfsEvent(events.size() + 1, "Finaliza", frame.vertex, graph, discovered, finished));
                }
            }
        }
        List<DfsRow> relation = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            relation.add(new DfsRow(graph.vertices().get(i),
                    parent[i] < 0 ? "—" : graph.vertices().get(parent[i]),
                    discoveryTime[i], finishTime[i], component[i]));
        }
        return new DfsResult(List.copyOf(order), List.copyOf(events), List.copyOf(relation));
    }

    public static KruskalResult kruskal(GraphModel graph) {
        List<GraphModel.Edge> sortedEdges = new ArrayList<>(graph.edges());
        sortedEdges.sort(Comparator.comparingInt(GraphModel.Edge::weight)
                .thenComparing(edge -> edge.from().compareTo(edge.to()) <= 0 ? edge.from() : edge.to())
                .thenComparing(edge -> edge.from().compareTo(edge.to()) <= 0 ? edge.to() : edge.from()));
        DisjointSet sets = new DisjointSet(graph.vertexCount());
        List<GraphModel.Edge> selected = new ArrayList<>();
        List<KruskalStep> steps = new ArrayList<>();
        long total = 0;
        for (GraphModel.Edge edge : sortedEdges) {
            boolean accepted = sets.union(graph.indexOf(edge.from()), graph.indexOf(edge.to()));
            if (accepted) {
                selected.add(edge);
                total += edge.weight();
            }
            steps.add(new KruskalStep(steps.size() + 1, edge, accepted, sets.components()));
        }
        return new KruskalResult(List.copyOf(selected), List.copyOf(steps), total, sets.components());
    }

    public static PrimResult prim(GraphModel graph, String start) {
        int startIndex = graph.indexOf(start);
        int count = graph.vertexCount();
        boolean[] included = new boolean[count];
        List<List<GraphModel.Edge>> incidentEdges = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            incidentEdges.add(new ArrayList<>());
        }
        for (GraphModel.Edge edge : graph.edges()) {
            int from = graph.indexOf(edge.from());
            int to = graph.indexOf(edge.to());
            if (from != to) {
                incidentEdges.get(from).add(edge);
                incidentEdges.get(to).add(edge);
            }
        }

        Comparator<GraphModel.Edge> edgeOrder = Comparator.comparingInt(GraphModel.Edge::weight)
                .thenComparing(edge -> edge.from().compareTo(edge.to()) <= 0 ? edge.from() : edge.to())
                .thenComparing(edge -> edge.from().compareTo(edge.to()) <= 0 ? edge.to() : edge.from());
        PriorityQueue<GraphModel.Edge> candidates = new PriorityQueue<>(edgeOrder);
        List<GraphModel.Edge> selected = new ArrayList<>();
        List<PrimStep> steps = new ArrayList<>();
        long total = 0;
        int components = 0;

        for (int offset = 0; offset < count; offset++) {
            int root = offset == 0 ? startIndex : (offset <= startIndex ? offset - 1 : offset);
            if (included[root]) {
                continue;
            }
            components++;
            included[root] = true;
            steps.add(new PrimStep(steps.size() + 1, graph.vertices().get(root), null, true));
            addIncidentEdges(root, incidentEdges, candidates);

            while (!candidates.isEmpty()) {
                GraphModel.Edge edge = candidates.remove();
                int from = graph.indexOf(edge.from());
                int to = graph.indexOf(edge.to());
                if (included[from] == included[to]) {
                    continue;
                }
                int next = included[from] ? to : from;
                included[next] = true;
                selected.add(edge);
                total += edge.weight();
                steps.add(new PrimStep(steps.size() + 1, graph.vertices().get(next), edge, false));
                addIncidentEdges(next, incidentEdges, candidates);
            }
        }
        return new PrimResult(List.copyOf(selected), List.copyOf(steps), total, components);
    }

    private static void addIncidentEdges(int vertex, List<List<GraphModel.Edge>> incidentEdges,
                                         PriorityQueue<GraphModel.Edge> candidates) {
        candidates.addAll(incidentEdges.get(vertex));
    }

    private static DfsEvent dfsEvent(int number, String action, int vertex, GraphModel graph,
                                     boolean[] discovered, boolean[] finished) {
        return new DfsEvent(number, action, graph.vertices().get(vertex),
                visitedNames(graph, discovered), visitedNames(graph, finished));
    }

    private static List<String> visitedNames(GraphModel graph, boolean[] states) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < states.length; i++) {
            if (states[i]) {
                names.add(graph.vertices().get(i));
            }
        }
        return List.copyOf(names);
    }

    private static final class DfsFrame {
        private final int vertex;
        private final List<String> neighbors;
        private int nextNeighbor;

        private DfsFrame(int vertex, List<String> neighbors) {
            this.vertex = vertex;
            this.neighbors = neighbors;
        }
    }

    private static final class DisjointSet {
        private final int[] parent;
        private final int[] rank;
        private int components;

        private DisjointSet(int size) {
            parent = new int[size];
            rank = new int[size];
            components = size;
            for (int i = 0; i < size; i++) {
                parent[i] = i;
            }
        }

        private int find(int value) {
            if (parent[value] != value) {
                parent[value] = find(parent[value]);
            }
            return parent[value];
        }

        private boolean union(int left, int right) {
            int leftRoot = find(left);
            int rightRoot = find(right);
            if (leftRoot == rightRoot) {
                return false;
            }
            if (rank[leftRoot] < rank[rightRoot]) {
                parent[leftRoot] = rightRoot;
            } else if (rank[leftRoot] > rank[rightRoot]) {
                parent[rightRoot] = leftRoot;
            } else {
                parent[rightRoot] = leftRoot;
                rank[leftRoot]++;
            }
            components--;
            return true;
        }

        private int components() {
            return components;
        }
    }
}
