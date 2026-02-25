package com.mycompany.graph.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
        // Eliminar todas las aristas conectadas a este nodo
        edges.removeIf(edge -> edge.getSource().equals(node) || edge.getDestination().equals(node));
    }

    /**
     * Retorna los nodos adyacentes a un nodo dado. En un grafo no dirigido,
     * buscaría en ambos sentidos. Aquí se asume dirigido o se gestiona según la
     * lógica de creación.
     */
    public List<Node> getNeighbors(Node n) {
        return edges.stream()
                .filter(edge -> edge.getSource().equals(n))
                .map(Edge::getDestination)
                .collect(Collectors.toList());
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
