package com.mycompany.graph.model;

import java.util.ArrayList;
import java.util.List;

public class Graph {

    private List<Node> nodes;
    private List<Edge> edges;

    public Graph() {
        this.nodes = new ArrayList<>();
        this.edges = new ArrayList<>();
    }

    public void addNode(Node node) {
        if (!nodes.contains(node)) {
            nodes.add(node);
        }
    }

    public void addEdge(Node source, Node destination) {
        // Evitar duplicados y asegurar que los nodos existan
        if (nodes.contains(source) && nodes.contains(destination)) {
            Edge edge = new Edge(source, destination);
            edges.add(edge);
        }
    }

    public void removeNode(Node node) {
        // Eliminar el nodo
        nodes.remove(node);
        edges.removeIf(edge -> edge.getSource().equals(node) || edge.getDestination().equals(node));
    }

    public void removeEdge(Node source, Node destination) {
        edges.removeIf(e
                -> (e.getSource().equals(source) && e.getDestination().equals(destination))
                || (e.getSource().equals(destination) && e.getDestination().equals(source))
        );
    }

    /**
     * Retorna los nodos adyacentes a un nodo dado. En un grafo no dirigido,
     * buscaría en ambos sentidos. Aquí se asume dirigido o se gestiona según la
     * lógica de creación.
     */
    public List<Node> getNeighbors(Node n) {
        List<Node> neighbors = new ArrayList<>();
        for (Edge edge : edges) {
            if (edge.getSource().getId().equals(n.getId())) {
                neighbors.add(findActualNode(edge.getDestination()));
            } else if (edge.getDestination().getId().equals(n.getId())) {
                neighbors.add(findActualNode(edge.getSource()));
            }
        }
        return neighbors;
    }

    private Node findActualNode(Node proxy) {
        return nodes.stream()
                .filter(n -> n.getId().equals(proxy.getId()))
                .findFirst()
                .orElse(proxy);
    }

    /**
     * Limpia el estado de todos los nodos antes de ejecutar BFS
     */
    public void resetAllNodes() {
        for (Node node : nodes) {
            node.resetState();
        }
    }

    // Getters para la vista
    public List<Node> getNodes() {
        return nodes;
    }

    public List<Edge> getEdges() {
        return edges;
    }
}
