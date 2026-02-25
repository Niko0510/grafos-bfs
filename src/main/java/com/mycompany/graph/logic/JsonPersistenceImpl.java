package com.mycompany.graph.logic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mycompany.graph.model.Graph;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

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
        String json = new String(Files.readAllBytes(Paths.get(path)));
        return gson.fromJson(json, Graph.class);
    }
}
