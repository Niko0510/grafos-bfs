package com.mycompany.graph.model;

import java.util.Objects;

public class Node {

    private String id;
    private String label;
    private int x;
    private int y;

    // Atributos para BFS
    private boolean visited;
    private Node parent; // Para reconstruir el camino más corto

    public Node(String id, String label, int x, int y) {
        this.id = id;
        this.label = label;
        this.x = x;
        this.y = y;
        this.visited = false;
        this.parent = null;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public Node getParent() {
        return parent;
    }

    public void setParent(Node parent) {
        this.parent = parent;
    }

    /**
     * Reinicia el estado del nodo para una nueva ejecución de BFS
     */
    public void resetState() {
        this.visited = false;
        this.parent = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Node node = (Node) o;
        return Objects.equals(id, node.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return label;
    }
}
