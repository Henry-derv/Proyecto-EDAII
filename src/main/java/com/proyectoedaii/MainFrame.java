package com.proyectoedaii;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.JComboBox;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

public final class MainFrame extends JFrame {
    private static final Color BACKGROUND = new Color(12, 19, 33);
    private static final Color SURFACE = new Color(24, 35, 54);
    private static final Color TEXT = new Color(235, 241, 250);
    private static final Color MUTED = new Color(165, 179, 199);
    private static final Color ACCENT = new Color(40, 190, 170);

    private final JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 10));
    private final JPanel processCards = new JPanel(new CardLayout());
    private final GraphPanel graphPanel = new GraphPanel();
    private final JTabbedPane representationTabs = new JTabbedPane();
    private final JTabbedPane traversalResults = new JTabbedPane();
    private final JTabbedPane kruskalResults = new JTabbedPane();
    private final JTabbedPane primResults = new JTabbedPane();
    private final JLabel fileStatus = new JLabel("Sin archivo cargado");
    private final JLabel graphSummary = new JLabel(" ");
    private final JLabel traversalSummary = new JLabel(" ");
    private final JComboBox<String> startVertex = new JComboBox<>();
    private final JComboBox<String> primStartVertex = new JComboBox<>();
    private final JLabel primSummary = new JLabel(" ");
    private final JRadioButton bfsChoice = new JRadioButton("BFS · amplitud");
    private final JRadioButton dfsChoice = new JRadioButton("DFS · profundidad");
    private GraphModel graph;
    private List<String> currentTraversal = List.of();
    private List<GraphModel.Edge> highlightedEdges = List.of();
    private Timer animationTimer;

    public MainFrame() {
        super("GraphLab · Estructuras de datos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1320, 860);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);
        sidebar.setBackground(SURFACE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
        add(sidebar, BorderLayout.WEST);
        add(createWorkspace(), BorderLayout.CENTER);
        buildSidebar();
        buildProcessCards();
        setModule("load");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JButton menu = button("☰", false);
        menu.addActionListener(event -> sidebar.setVisible(!sidebar.isVisible()));
        JLabel title = new JLabel("GraphLab  /  Recorridos y árboles de expansión");
        title.setForeground(TEXT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        fileStatus.setForeground(MUTED);
        header.add(menu, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(fileStatus, BorderLayout.EAST);
        return header;
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(12, 12));
        workspace.setBackground(BACKGROUND);
        workspace.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel visual = panel(new BorderLayout());
        visual.add(graphPanel, BorderLayout.CENTER);
        representationTabs.setBackground(SURFACE);
        representationTabs.setForeground(TEXT);
        styleTabbedPane(representationTabs);
        representationTabs.addTab("Matriz", new JScrollPane(new JTable()));
        representationTabs.addTab("Lista", new JScrollPane(new JTable()));
        JSplitPane top = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, visual, representationTabs);
        top.setResizeWeight(0.52);
        top.setBorder(null);
        top.setBackground(BACKGROUND);
        workspace.add(top, BorderLayout.CENTER);
        processCards.setBackground(SURFACE);
        processCards.setPreferredSize(new Dimension(100, 300));
        workspace.add(processCards, BorderLayout.SOUTH);
        return workspace;
    }

    private void buildSidebar() {
        JLabel heading = new JLabel("MÓDULOS", SwingConstants.CENTER);
        heading.setForeground(MUTED);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 12f));
        sidebar.add(heading);
        addNavigationButton("01  Cargar CSV", "load");
        addNavigationButton("02  Recorridos DFS / BFS", "traversal");
        addNavigationButton("03  Kruskal", "kruskal");
        addNavigationButton("04  Prim", "prim");
        JLabel note = new JLabel("<html><div style='width:150px'>Grafo no dirigido<br>DFS y BFS ignoran pesos<br>Kruskal y Prim usan pesos</div></html>");
        note.setForeground(MUTED);
        note.setBorder(BorderFactory.createEmptyBorder(16, 8, 8, 8));
        sidebar.add(note);
    }

    private void addNavigationButton(String label, String module) {
        JButton navigation = button(label, false);
        navigation.setHorizontalAlignment(SwingConstants.LEFT);
        navigation.addActionListener(event -> setModule(module));
        sidebar.add(navigation);
    }

    private void buildProcessCards() {
        JPanel loadCard = panel(new BorderLayout(12, 12));
        loadCard.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        JLabel loadCopy = new JLabel("<html><b>Importa tu grafo</b><br>Selecciona un CSV de aristas (origen, destino, peso). "
                + "Las aristas son no dirigidas; si se omite el peso se usa 1.</html>");
        loadCopy.setForeground(TEXT);
        JButton selectFile = button("Seleccionar archivo CSV", true);
        selectFile.addActionListener(event -> chooseCsv());
        loadCard.add(loadCopy, BorderLayout.CENTER);
        loadCard.add(selectFile, BorderLayout.EAST);
        processCards.add(loadCard, "load");

        JPanel traversalCard = panel(new BorderLayout(10, 10));
        traversalCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JPanel controls = panel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        ButtonGroup choices = new ButtonGroup();
        choices.add(bfsChoice);
        choices.add(dfsChoice);
        bfsChoice.setSelected(true);
        styleRadio(bfsChoice);
        styleRadio(dfsChoice);
        JLabel startLabel = new JLabel("Inicio:");
        startLabel.setForeground(TEXT);
        controls.add(startLabel);
        startVertex.setBackground(SURFACE);
        startVertex.setForeground(TEXT);
        controls.add(startVertex);
        controls.add(bfsChoice);
        controls.add(dfsChoice);
        JButton runTraversal = button("▶  Recorrer", true);
        runTraversal.addActionListener(event -> runTraversal());
        controls.add(runTraversal);
        traversalSummary.setForeground(MUTED);
        controls.add(traversalSummary);
        styleTabbedPane(traversalResults);
        traversalCard.add(controls, BorderLayout.NORTH);
        traversalCard.add(traversalResults, BorderLayout.CENTER);
        processCards.add(traversalCard, "traversal");

        JPanel kruskalCard = panel(new BorderLayout(10, 10));
        kruskalCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JPanel controlsKruskal = panel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        JButton runKruskal = button("▶  Resolver Kruskal", true);
        runKruskal.addActionListener(event -> runKruskal());
        graphSummary.setForeground(TEXT);
        controlsKruskal.add(runKruskal);
        controlsKruskal.add(graphSummary);
        styleTabbedPane(kruskalResults);
        kruskalCard.add(controlsKruskal, BorderLayout.NORTH);
        kruskalCard.add(kruskalResults, BorderLayout.CENTER);
        processCards.add(kruskalCard, "kruskal");
        
        JPanel primCard = panel(new BorderLayout(10, 10));
        primCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JPanel controlsPrim = panel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        JLabel primStartLabel = new JLabel("Inicio:");
        primStartLabel.setForeground(TEXT);
        JButton runPrim = button("▶  Resolver Prim", true);
        runPrim.addActionListener(event -> runPrim());
        primSummary.setForeground(TEXT);
        primStartVertex.setBackground(SURFACE);
        primStartVertex.setForeground(TEXT);
        controlsPrim.add(primStartLabel);
        controlsPrim.add(primStartVertex);
        controlsPrim.add(runPrim);
        controlsPrim.add(primSummary);
        styleTabbedPane(primResults);
        primCard.add(controlsPrim, BorderLayout.NORTH);
        primCard.add(primResults, BorderLayout.CENTER);
        processCards.add(primCard, "prim");
    }

    private void setModule(String module) {
        stopAnimation();
        ((CardLayout) processCards.getLayout()).show(processCards, module);
        if (graph != null) {
            clearAlgorithmResults();
            updateRepresentations(module.equals("traversal"));
            graphPanel.setGraph(graph, List.of(), List.of(),
                    module.equals("kruskal") || module.equals("prim"));
        }
    }

    private void chooseCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Cargar datos del grafo");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            GraphModel loaded = CsvGraphLoader.load(path);
            stopAnimation();
            graph = loaded;
            fileStatus.setText(path.getFileName() + " · " + graph.vertexCount() + " vértices");
            startVertex.removeAllItems();
            primStartVertex.removeAllItems();
            graph.vertices().forEach(startVertex::addItem);
            graph.vertices().forEach(primStartVertex::addItem);
            clearAlgorithmResults();
            updateRepresentations(false);
            graphPanel.setGraph(graph, List.of(), List.of(), false);
            graphSummary.setText(graph.vertexCount() + " vértices · " + graph.edges().size() + " aristas");
            setModule("load");
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "No se pudo cargar el CSV",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRepresentations(boolean unweighted) {
        if (graph == null) {
            return;
        }
        Object[][] matrix = new Object[graph.vertexCount()][graph.vertexCount() + 1];
        List<String> vertices = graph.vertices();
        Integer[][] weighted = graph.weightMatrix();
        int[][] adjacency = graph.adjacencyMatrix();
        for (int row = 0; row < vertices.size(); row++) {
            matrix[row][0] = vertices.get(row);
            for (int column = 0; column < vertices.size(); column++) {
                if (unweighted) {
                    matrix[row][column + 1] = adjacency[row][column];
                } else {
                    matrix[row][column + 1] = weighted[row][column] == null ? "—" : weighted[row][column];
                }
            }
        }
        String[] matrixColumns = new String[vertices.size() + 1];
        matrixColumns[0] = "Vértice";
        for (int i = 0; i < vertices.size(); i++) {
            matrixColumns[i + 1] = vertices.get(i);
        }
        JTable matrixTable = table(matrix, matrixColumns);
        Object[][] listData = new Object[vertices.size()][2];
        for (int i = 0; i < vertices.size(); i++) {
            List<String> entries = new ArrayList<>();
            for (GraphModel.Edge edge : graph.edges()) {
                if (edge.from().equals(vertices.get(i))) {
                    entries.add(unweighted ? edge.to() : edge.to() + " (" + edge.weight() + ")");
                } else if (edge.to().equals(vertices.get(i))) {
                    entries.add(unweighted ? edge.from() : edge.from() + " (" + edge.weight() + ")");
                }
            }
            listData[i][0] = vertices.get(i);
            listData[i][1] = entries.isEmpty() ? "—" : String.join(", ", entries);
        }
        JTable listTable = table(listData, new String[]{"Vértice", unweighted ? "Adyacentes" : "Adyacentes (peso)"});
        representationTabs.setComponentAt(0, new JScrollPane(matrixTable));
        representationTabs.setTitleAt(0, unweighted ? "Matriz 0/1" : "Matriz de pesos");
        representationTabs.setComponentAt(1, new JScrollPane(listTable));
    }

    private void runTraversal() {
        if (graph == null) {
            showNeedGraph();
            return;
        }
        String start = (String) startVertex.getSelectedItem();
        if (start == null) {
            return;
        }
        currentTraversal = List.of();
        highlightedEdges = List.of();
        if (bfsChoice.isSelected()) {
            GraphAlgorithms.BfsResult result = GraphAlgorithms.breadthFirst(graph, start);
            Object[][] trace = new Object[result.steps().size()][5];
            for (int i = 0; i < result.steps().size(); i++) {
                GraphAlgorithms.BfsStep step = result.steps().get(i);
                trace[i] = new Object[]{step.number(), step.current(), String.join(" → ", step.queue()),
                        String.join(", ", step.discovered()), String.join(", ", step.visited())};
            }
            traversalResults.removeAll();
            traversalResults.addTab("Matriz FIFO · BFS", new JScrollPane(table(trace,
                    new String[]{"Paso", "Sale de FIFO", "Cola después de procesar", "Descubiertos ahora", "Visitados"})));
            traversalResults.addTab("Matriz recorrida · BFS", new JScrollPane(createVisitMatrix(result.order())));
            traversalResults.addTab("Regresiones · BFS", new JScrollPane(createBfsRegressions(result, start)));
            currentTraversal = result.order();
            List<String> unreachable = graph.vertices().stream().filter(vertex -> !result.order().contains(vertex)).toList();
            traversalSummary.setText("Recorrido: " + String.join(" → ", result.order())
                    + (unreachable.isEmpty() ? "" : " · No alcanzables: " + String.join(", ", unreachable)));
        } else {
            GraphAlgorithms.DfsResult result = GraphAlgorithms.depthFirst(graph, start);
            Object[][] events = new Object[result.events().size()][5];
            for (int i = 0; i < result.events().size(); i++) {
                GraphAlgorithms.DfsEvent event = result.events().get(i);
                events[i] = new Object[]{event.number(), event.action(), event.vertex(),
                        String.join(", ", event.discovered()), String.join(", ", event.finished())};
            }
            Object[][] relation = new Object[result.relation().size()][5];
            for (int i = 0; i < result.relation().size(); i++) {
                GraphAlgorithms.DfsRow row = result.relation().get(i);
                relation[i] = new Object[]{row.vertex(), row.parent(), row.discovery(), row.finish(), row.component()};
            }
            traversalResults.removeAll();
            traversalResults.addTab("Matriz DFS completa", new JScrollPane(table(events,
                    new String[]{"Paso", "Evento", "Vértice", "Descubiertos", "Finalizados"})));
            traversalResults.addTab("Matriz de relación DFS", new JScrollPane(table(relation,
                    new String[]{"Vértice", "Padre", "Descubrimiento", "Finalización", "Componente"})));
            currentTraversal = result.order();
            traversalSummary.setText("Orden DFS: " + String.join(" → ", result.order()));
        }
        animateTraversal(currentTraversal);
    }

    private JTable createVisitMatrix(List<String> order) {
        String[] columns = new String[order.size() + 1];
        columns[0] = "Vértice";
        for (int i = 0; i < order.size(); i++) {
            columns[i + 1] = "Paso " + (i + 1);
        }
        Object[][] data = new Object[graph.vertexCount()][columns.length];
        for (int row = 0; row < graph.vertexCount(); row++) {
            String vertex = graph.vertices().get(row);
            data[row][0] = vertex;
            int discoveredAt = order.indexOf(vertex);
            for (int column = 0; column < order.size(); column++) {
                data[row][column + 1] = discoveredAt >= 0 && discoveredAt <= column ? 1 : 0;
            }
        }
        return table(data, columns);
    }
    
    
    private JTable createBfsRegressions(GraphAlgorithms. BfsResult result, String start) {
        // Guardar el padre de cada vertice
        Map<String, String> parents = new HashMap<>();
        // Identificar vertices que tienen hijos
        Set<String> verticesWithChildren = new HashSet<>();
        // Reconstruir las relaciones padre-hijo
        for (GraphAlgorithms.BfsStep step : result.steps()) {
            String current = step.current();
            for (String discovered : step.discovered()) {
                parents.put(discovered, current);
                verticesWithChildren.add(current);
            }
        }
        // Identificar las hojas del arbol BFS
        List<String> leaves = new ArrayList<>();
        for (String vertex : result.order()) {
            if (!verticesWithChildren.contains(vertex)) {
                leaves.add(vertex);
            }
        }
        // Columnas de la tabla
        String[] columns = {
            "Hoja",
            "Distancia",
            "Regresion",
            "Recorrido",
            "Nomenclatura S-G"
        };
        Object[][] data = new Object[leaves.size()][5];
        // Calcular la regresion para cada hoja
        for (int i = 0; i < leaves.size(); i++) {
            String leaf = leaves.get(i);
            List<String> regression = new ArrayList<>();
            String current = leaf;
            // Recorrer desde la hoja hasta el origen
            while (current != null) {
                regression.add(current);
                current = parents.get(current);
            }
            // Obtener el recorrido desde el origen
            List<String> forward = new ArrayList<>(regression);
            Collections.reverse(forward);
            // Distancia en numero de aristas
            int distance = forward.size() - 1;
            // Construir la nomenclatura S-G
            List<String> nomenclature = new ArrayList<>();
            for (int j = 0; j < forward.size(); j++) {
                if (j == 0) {
                    nomenclature.add("S");
                } else if (j == forward.size() - 1) {
                    nomenclature.add("G");
                } else {
                    nomenclature.add(forward.get(j));
                }
            }
            // Caso especial: el origen es el unico vertice alcanzado
            if (forward.size() == 1) {
                nomenclature.clear();
                nomenclature.add("S = G");
            }
            // Notacion de distancia
            String distanceLabel =
                    "d_" + String.join("", forward) + " = " + distance;
            // Guardar resultados
            data[i][0] = leaf;
            data[i][1] = distanceLabel;
            data[i][2] = String.join(" → ", regression);
            data[i][3] = String.join(" → ", forward);
            data[i][4] = String.join(" → ", nomenclature);
        }
        return table(data, columns);
    }
    

    private void runKruskal() {
        if (graph == null) {
            showNeedGraph();
            return;
        }
        GraphAlgorithms.KruskalResult result = GraphAlgorithms.kruskal(graph);
        Object[][] trace = new Object[result.steps().size()][5];
        for (int i = 0; i < result.steps().size(); i++) {
            GraphAlgorithms.KruskalStep step = result.steps().get(i);
            trace[i] = new Object[]{step.number(), step.edge().from() + " — " + step.edge().to(),
                    step.edge().weight(), step.accepted() ? "Aceptada" : "Rechazada · ciclo",
                    step.components()};
        }
        kruskalResults.removeAll();
        kruskalResults.addTab("Resolución · Kruskal", new JScrollPane(table(trace,
                new String[]{"Paso", "Arista", "Peso", "Decisión", "Componentes"})));
        kruskalResults.addTab("Matriz del bosque", new JScrollPane(createForestMatrix(result.selected())));
        highlightedEdges = result.selected();
        currentTraversal = List.of();
        animateEdges(highlightedEdges);
        graphSummary.setText((result.components() == 1 ? "Árbol de expansión mínimo" : "Bosque de expansión mínimo")
                + " · " + result.selected().size() + " aristas · Peso total: " + result.totalWeight());
    }

    private void runPrim() {
        if (graph == null) {
            showNeedGraph();
            return;
        }
        String start = (String) primStartVertex.getSelectedItem();
        if (start == null) {
            return;
        }
        GraphAlgorithms.PrimResult result = GraphAlgorithms.prim(graph, start);
        Object[][] trace = new Object[result.steps().size()][3];
        for (int i = 0; i < result.steps().size(); i++) {
            GraphAlgorithms.PrimStep step = result.steps().get(i);
            trace[i] = new Object[]{step.number(),
                    step.vertex() + (step.startsComponent() ? " (inicio)" : ""),
                    step.edge() == null ? "—"
                            : step.edge().from() + " — " + step.edge().to() + " (" + step.edge().weight() + ")"};
        }
        primResults.removeAll();
        primResults.addTab("Resolución · Prim", new JScrollPane(table(trace,
                new String[]{"Pasos", "Vértices", "Aristas"})));
        primResults.addTab("Matriz del bosque", new JScrollPane(createForestMatrix(result.selected())));
        highlightedEdges = result.selected();
        currentTraversal = List.of();
        animateEdges(highlightedEdges);
        String resultType = result.components() == 1 ? "Árbol de expansión mínimo" : "Bosque de expansión mínimo";
        primSummary.setText(resultType + " · " + result.selected().size()
                + " aristas · Peso total: " + result.totalWeight());
    }

    private JTable createForestMatrix(List<GraphModel.Edge> selected) {
        int count = graph.vertexCount();
        Object[][] data = new Object[count][count + 1];
        for (int i = 0; i < count; i++) {
            data[i][0] = graph.vertices().get(i);
            for (int j = 0; j < count; j++) {
                data[i][j + 1] = i == j ? 0 : "—";
            }
        }
        for (GraphModel.Edge edge : selected) {
            int from = graph.indexOf(edge.from());
            int to = graph.indexOf(edge.to());
            data[from][to + 1] = edge.weight();
            data[to][from + 1] = edge.weight();
        }
        String[] columns = new String[count + 1];
        columns[0] = "Vértice";
        for (int i = 0; i < count; i++) {
            columns[i + 1] = graph.vertices().get(i);
        }
        return table(data, columns);
    }

    private void clearAlgorithmResults() {
        traversalResults.removeAll();
        kruskalResults.removeAll();
        primResults.removeAll();
        graphSummary.setText(" ");
        traversalSummary.setText(" ");
        primSummary.setText(" ");
        currentTraversal = List.of();
        highlightedEdges = List.of();
    }

    private void animateTraversal(List<String> vertices) {
        stopAnimation();
        graphPanel.setGraph(graph, List.of(), List.of(), false);
        int[] visible = {0};
        animationTimer = new Timer(260, event -> {
            visible[0]++;
            graphPanel.setGraph(graph, vertices.subList(0, visible[0]), List.of(), false);
            if (visible[0] >= vertices.size()) {
                stopAnimation();
            }
        });
        if (!vertices.isEmpty()) {
            animationTimer.start();
        }
    }

    private void animateEdges(List<GraphModel.Edge> edges) {
        stopAnimation();
        graphPanel.setGraph(graph, List.of(), List.of(), true);
        int[] visible = {0};
        animationTimer = new Timer(300, event -> {
            visible[0]++;
            graphPanel.setGraph(graph, List.of(), edges.subList(0, visible[0]), true);
            if (visible[0] >= edges.size()) {
                stopAnimation();
            }
        });
        if (!edges.isEmpty()) {
            animationTimer.start();
        }
    }

    private void stopAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
            animationTimer = null;
        }
    }

    private void showNeedGraph() {
        JOptionPane.showMessageDialog(this, "Primero carga un archivo CSV con las aristas del grafo.",
                "Grafo no disponible", JOptionPane.INFORMATION_MESSAGE);
    }

    private JTable table(Object[][] data, String[] columns) {
        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setGridColor(new Color(54, 68, 89));
        table.setSelectionBackground(new Color(43, 74, 98));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setBackground(new Color(33, 48, 70));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setOpaque(true);
        headerRenderer.setBackground(new Color(33, 48, 70));
        headerRenderer.setForeground(TEXT);
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        return table;
    }

    private JPanel panel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(39, 54, 77)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        return panel;
    }

    private JButton button(String label, boolean primary) {
        JButton button = new JButton(label);
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setBackground(primary ? ACCENT : new Color(39, 54, 77));
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return button;
    }

    private void styleTabbedPane(JTabbedPane tabbedPane) {
        tabbedPane.setOpaque(true);
        tabbedPane.setBackground(SURFACE);
        tabbedPane.setForeground(TEXT);
    }

    private void styleRadio(JRadioButton radio) {
        radio.setForeground(TEXT);
        radio.setBackground(SURFACE);
        radio.setFocusPainted(false);
    }
}
