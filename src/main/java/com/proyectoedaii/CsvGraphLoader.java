package com.proyectoedaii;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CsvGraphLoader {
    private CsvGraphLoader() {}

    public static GraphModel load(Path path) throws IOException {
        List<GraphModel.Edge> edges = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            char delimiter = ',';
            boolean delimiterSelected = false;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!delimiterSelected && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    continue;
                }
                if (!delimiterSelected) {
                    delimiter = detectDelimiter(line);
                    delimiterSelected = true;
                }
                List<String> fields = parseLine(line, delimiter, lineNumber);
                if (isHeader(fields)) {
                    continue;
                }
                if (fields.size() < 2 || fields.size() > 3) {
                    throw new IOException("Línea " + lineNumber + ": se esperaban 2 o 3 columnas.");
                }
                String from = fields.get(0).trim();
                String to = fields.get(1).trim();
                if (from.isEmpty() || to.isEmpty()) {
                    throw new IOException("Línea " + lineNumber + ": los dos vértices son obligatorios.");
                }
                int weight = 1;
                if (fields.size() == 3 && !fields.get(2).isBlank()) {
                    try {
                        weight = Integer.parseInt(fields.get(2).trim());
                    } catch (NumberFormatException exception) {
                        throw new IOException("Línea " + lineNumber + ": el peso debe ser un entero.", exception);
                    }
                }
                edges.add(new GraphModel.Edge(from, to, weight));
            }
        }
        if (edges.isEmpty()) {
            throw new IOException("El CSV no contiene aristas.");
        }
        return new GraphModel(edges);
    }

    private static char detectDelimiter(String line) {
        int commas = 0;
        int semicolons = 0;
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (!quoted && current == ',') {
                commas++;
            } else if (!quoted && current == ';') {
                semicolons++;
            }
        }
        return semicolons > commas ? ';' : ',';
    }

    private static boolean isHeader(List<String> fields) {
        if (fields.size() < 2) {
            return false;
        }
        String first = fields.get(0).trim().toLowerCase(Locale.ROOT);
        String second = fields.get(1).trim().toLowerCase(Locale.ROOT);
        return (first.equals("from") || first.equals("source") || first.equals("origen")
                || first.equals("desde") || first.equals("vertex1") || first.equals("vertice1")
                || first.equals("vértice1") || first.equals("u"))
                && (second.equals("to") || second.equals("target") || second.equals("destino")
                || second.equals("hasta") || second.equals("vertex2") || second.equals("vertice2")
                || second.equals("vértice2") || second.equals("v"));
    }

    private static List<String> parseLine(String line, char delimiter, int lineNumber) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (current == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == delimiter && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }
        if (quoted) {
            throw new IOException("Línea " + lineNumber + ": comillas sin cerrar.");
        }
        fields.add(field.toString());
        return fields;
    }
}
