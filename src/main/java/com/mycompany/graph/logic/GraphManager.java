package com.mycompany.graph.logic;

import com.mycompany.graph.model.Edge;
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

    public void applyForceLayoutStep(int width, int height) {
        var nodes = graph.getNodes();
        var edges = graph.getEdges();
        if (nodes.isEmpty()) {
            return;
        }

        double repulsionK = 5000.0;
        double attractionK = 0.05;
        double damping = 0.5;

        for (Node n1 : nodes) {
            double fx = 0, fy = 0;
            for (Node n2 : nodes) {
                if (n1 == n2) {
                    continue;
                }
                double dx = n1.getX() - n2.getX();
                double dy = n1.getY() - n2.getY();
                double distSq = dx * dx + dy * dy + 0.1;
                double f = repulsionK / distSq;
                fx += dx * f;
                fy += dy * f;
            }

            for (Edge edge : edges) {
                if (edge.getSource().equals(n1) || edge.getDestination().equals(n1)) {
                    Node other = edge.getSource().equals(n1) ? edge.getDestination() : edge.getSource();
                    double dx = other.getX() - n1.getX();
                    double dy = other.getY() - n1.getY();
                    fx += dx * attractionK;
                    fy += dy * attractionK;
                }
            }

            int nextX = n1.getX() + (int) (fx * damping);
            int nextY = n1.getY() + (int) (fy * damping);

            n1.setX(Math.max(30, Math.min(width - 30, nextX)));
            n1.setY(Math.max(30, Math.min(height - 30, nextY)));
        }
    }

}
