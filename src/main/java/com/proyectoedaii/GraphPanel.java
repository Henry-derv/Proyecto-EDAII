package com.proyectoedaii;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GraphPanel extends JPanel {
    private static final Color BACKGROUND = new Color(17, 26, 43);
    private static final Color EDGE = new Color(104, 124, 151);
    private static final Color NODE = new Color(40, 190, 170);
    private static final Color VISITED = new Color(246, 180, 77);
    private static final Color TEXT = new Color(235, 241, 250);
    private GraphModel graph;
    private List<String> traversal = List.of();
    private List<GraphModel.Edge> highlightedEdges = List.of();
    private boolean showWeights;

    public GraphPanel() {
        setBackground(BACKGROUND);
        setPreferredSize(new java.awt.Dimension(480, 360));
    }

    public void setGraph(GraphModel graph, List<String> traversal,
                         List<GraphModel.Edge> highlightedEdges, boolean showWeights) {
        this.graph = graph;
        this.traversal = List.copyOf(traversal);
        this.highlightedEdges = List.copyOf(highlightedEdges);
        this.showWeights = showWeights;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(235, 241, 250));
        g.setFont(getFont().deriveFont(Font.BOLD, 15f));
        g.drawString("Visualización del grafo", 18, 26);
        if (graph == null || graph.vertexCount() == 0) {
            g.setColor(new Color(150, 164, 184));
            g.setFont(getFont().deriveFont(14f));
            g.drawString("Carga un archivo CSV para comenzar.", 18, 62);
            g.dispose();
            return;
        }

        int count = graph.vertexCount();
        int centerX = getWidth() / 2;
        int centerY = Math.max(100, getHeight() / 2 + 10);
        int radius = Math.max(45, Math.min(getWidth(), getHeight()) / 2 - 62);
        int nodeRadius = count > 20 ? 13 : 18;
        int[] x = new int[count];
        int[] y = new int[count];
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + 2 * Math.PI * i / count;
            x[i] = centerX + (int) (radius * Math.cos(angle));
            y[i] = centerY + (int) (radius * Math.sin(angle));
        }
        Set<String> emphasized = new HashSet<>();
        for (GraphModel.Edge edge : highlightedEdges) {
            emphasized.add(edgeKey(edge));
        }
        for (int pass = 0; pass < 2; pass++) {
            for (GraphModel.Edge edge : graph.edges()) {
                int from = graph.indexOf(edge.from());
                int to = graph.indexOf(edge.to());
                boolean highlighted = emphasized.contains(edgeKey(edge));
                if (highlighted != (pass == 1)) {
                    continue;
                }
                g.setColor(highlighted ? VISITED : EDGE);
                g.setStroke(new BasicStroke(highlighted ? 3f : 1.5f));
                g.drawLine(x[from], y[from], x[to], y[to]);
                if (showWeights) {
                    g.setColor(TEXT);
                    g.setFont(getFont().deriveFont(Font.BOLD, 12f));
                    g.drawString(Integer.toString(edge.weight()), (x[from] + x[to]) / 2 + 3,
                            (y[from] + y[to]) / 2 - 3);
                }
            }
        }
        for (int i = 0; i < count; i++) {
            String name = graph.vertices().get(i);
            boolean visited = traversal.contains(name);
            g.setColor(visited ? VISITED : NODE);
            g.fillOval(x[i] - nodeRadius, y[i] - nodeRadius, nodeRadius * 2, nodeRadius * 2);
            g.setColor(BACKGROUND);
            g.setFont(getFont().deriveFont(Font.BOLD, count > 20 ? 9f : 11f));
            String label = name.length() > 9 ? name.substring(0, 8) + "…" : name;
            int labelWidth = g.getFontMetrics().stringWidth(label);
            g.drawString(label, x[i] - labelWidth / 2, y[i] + 4);
        }
        g.dispose();
    }

    private static String edgeKey(GraphModel.Edge edge) {
        String endpoints = edge.from().compareTo(edge.to()) <= 0
                ? edge.from() + "\u0000" + edge.to()
                : edge.to() + "\u0000" + edge.from();
        return endpoints + "\u0000" + edge.weight();
    }
}
