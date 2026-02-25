package com.mycompany.graph.logic;

import com.mycompany.graph.model.Graph;
import java.io.IOException;

public interface PersistenceManager {

    void save(Graph g, String path) throws IOException;

    Graph load(String path) throws IOException;
}
