package com.mycompany.graph.logic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mycompany.graph.model.Edge;
import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class JsonPersistenceImpl implements PersistenceManager {

    private final Gson gson;

    public JsonPersistenceImpl() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void save(Graph g, String path) throws IOException {
        try (Writer writer = new FileWriter(path)) {
            gson.toJson(g, writer);
        }
    }

    @Override
    public Graph load(String path) throws IOException {
        try (Reader reader = new FileReader(path)) {
            Graph graph = gson.fromJson(reader, Graph.class);

            Map<String, Node> nodeMap = new HashMap<>();
            for (Node n : graph.getNodes()) {
                nodeMap.put(n.getId(), n);
            }

            for (Edge e : graph.getEdges()) {
                Node realSource = nodeMap.get(e.getSource().getId());
                Node realDest = nodeMap.get(e.getDestination().getId());

                e.setSource(realSource);
                e.setDestination(realDest);
            }

            return graph;
        }
    }
}
