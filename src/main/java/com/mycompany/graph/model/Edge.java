package com.mycompany.graph.model;

public class Edge {

    private Node source;
    private Node destination;

    public Edge(Node source, Node destination) {
        this.source = source;
        this.destination = destination;
    }

    public Node getSource() {
        return source;
    }

    public Node getDestination() {
        return destination;
    }

    @Override
    public String toString() {
        return source.getLabel() + " -> " + destination.getLabel();
    }

    public void setSource(Node s) {
        this.source = s;
    }

    public void setDestination(Node d) {
        this.destination = d;
    }
}
