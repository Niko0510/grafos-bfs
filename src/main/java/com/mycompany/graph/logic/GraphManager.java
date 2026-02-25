package com.mycompany.graph.logic;

import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.util.List;
import java.util.UUID;

public class GraphManager {

    private Graph graph;

    public GraphManager() {
        this.graph = new Graph();
    }

    public Node addNode(String label, int x, int y) {
        String id = UUID.randomUUID().toString(); // Generar ID único automáticamente
        Node newNode = new Node(id, label, x, y);
        graph.addNode(newNode);
        return newNode;
    }

    public void addEdge(Node source, Node destination) {
        graph.addEdge(source, destination);
    }

    public void removeNode(Node node) {
        graph.removeNode(node);
    }

    public List<Node> calculateBFS(Node start, Node target) {
        return BFSExecutor.findPath(graph, start, target);
    }

    public Graph getGraph() {
        return graph;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }
}
