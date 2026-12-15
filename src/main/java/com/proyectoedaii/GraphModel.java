package com.proyectoedaii;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GraphModel {
    public record Edge(String from, String to, int weight) {
        public Edge {
            if (from == null || from.isBlank() || to == null || to.isBlank()) {
                throw new IllegalArgumentException("Los extremos de una arista deben ser vértices no vacíos.");
            }
        }
    }
//comment
    private final List<String> vertices;
    private final List<Edge> edges;
    private final Map<String, Integer> indices;
    private final List<List<Integer>> neighbors;

    public GraphModel(List<Edge> edges) {
        this.edges = List.copyOf(edges);
        Map<String, Integer> vertexIndices = new LinkedHashMap<>();
        for (Edge edge : edges) {
            vertexIndices.computeIfAbsent(edge.from(), ignored -> vertexIndices.size());
            vertexIndices.computeIfAbsent(edge.to(), ignored -> vertexIndices.size());
        }
        this.indices = Collections.unmodifiableMap(vertexIndices);
        this.vertices = List.copyOf(vertexIndices.keySet());
        List<List<Integer>> adjacent = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            adjacent.add(new ArrayList<>());
        }
        for (Edge edge : edges) {
            int from = indices.get(edge.from());
            int to = indices.get(edge.to());
            if (!adjacent.get(from).contains(to)) {
                adjacent.get(from).add(to);
            }
            if (!adjacent.get(to).contains(from)) {
                adjacent.get(to).add(from);
            }
        }
        for (List<Integer> neighborsForVertex : adjacent) {
            neighborsForVertex.sort(Integer::compareTo);
        }
        this.neighbors = adjacent.stream().map(List::copyOf).toList();
    }

    public List<String> vertices() {
        return vertices;
    }

    public List<Edge> edges() {
        return edges;
    }

    public int vertexCount() {
        return vertices.size();
    }

    public int indexOf(String vertex) {
        Integer index = indices.get(vertex);
        if (index == null) {
            throw new IllegalArgumentException("Vértice desconocido: " + vertex);
        }
        return index;
    }

    public List<String> neighborsOf(String vertex) {
        return neighbors.get(indexOf(vertex)).stream().map(vertices::get).toList();
    }

    public int[][] adjacencyMatrix() {
        int[][] matrix = new int[vertexCount()][vertexCount()];
        for (int i = 0; i < vertexCount(); i++) {
            for (int neighbor : neighbors.get(i)) {
                matrix[i][neighbor] = 1;
            }
        }
        return matrix;
    }

    public Integer[][] weightMatrix() {
        Integer[][] matrix = new Integer[vertexCount()][vertexCount()];
        for (int i = 0; i < vertexCount(); i++) {
            matrix[i][i] = 0;
        }
        for (Edge edge : edges) {
            int from = indexOf(edge.from());
            int to = indexOf(edge.to());
            if (from == to) {
                continue;
            }
            if (matrix[from][to] == null || edge.weight() < matrix[from][to]) {
                matrix[from][to] = edge.weight();
                matrix[to][from] = edge.weight();
            }
        }
        return matrix;
    }
}
