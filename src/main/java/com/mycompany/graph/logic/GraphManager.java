package com.mycompany.graph.logic;

import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class GraphManager {

    private Graph graph;
    private final Random random = new Random();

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

    public void clearGraph() {
        this.graph = new Graph();
    }

    public void generateRandom(int numNodes, int density, int width, int height) {
        clearGraph();

        // 1. Crear Nodos en posiciones aleatorias
        for (int i = 1; i <= numNodes; i++) {
            int x = random.nextInt(width - 60) + 30;
            int y = random.nextInt(height - 60) + 30;
            addNode("N" + i, x, y);
        }

        var nodes = graph.getNodes();
        double probability = density / 100.0;

        for (int i = 0; i < nodes.size(); i++) {
            for (int j = i + 1; j < nodes.size(); j++) {
                // Si el número aleatorio es menor a la probabilidad, conectamos
                if (random.nextDouble() < probability) {
                    addEdge(nodes.get(i), nodes.get(j));
                }
            }
        }
    }

}
