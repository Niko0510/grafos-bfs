package com.mycompany.graph.view;

import com.mycompany.graph.logic.GraphManager;
import com.mycompany.graph.model.Edge;
import com.mycompany.graph.model.Node;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class GraphPanel extends JPanel {

    private final GraphManager graphManager;
    private List<Node> highlightedPath = new ArrayList<>();
    private Node selectedNode = null; // Para crear aristas entre dos nodos

    public GraphPanel(GraphManager graphManager) {
        this.graphManager = graphManager;
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Si clic izquierdo: Crear Nodo
                if (SwingUtilities.isLeftMouseButton(e)) {
                    String name = "N" + (graphManager.getGraph().getNodes().size() + 1);
                    graphManager.addNode(name, e.getX(), e.getY());
                } // Si clic derecho: Seleccionar para arista
                else if (SwingUtilities.isRightMouseButton(e)) {
                    Node clickedNode = findNodeAt(e.getX(), e.getY());
                    if (clickedNode != null) {
                        if (selectedNode == null) {
                            selectedNode = clickedNode;
                        } else {
                            if (!selectedNode.equals(clickedNode)) {
                                graphManager.addEdge(selectedNode, clickedNode);
                            }
                            selectedNode = null;
                        }
                    }
                }
                repaint();
            }
        });
    }

    public void setHighlightedPath(List<Node> path) {
        this.highlightedPath = path;
        repaint();
    }

    private Node findNodeAt(int x, int y) {
        for (Node n : graphManager.getGraph().getNodes()) {
            if (Math.hypot(n.getX() - x, n.getY() - y) < 20) {
                return n;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dibujar Aristas
        g2.setColor(Color.BLACK);
        for (Edge edge : graphManager.getGraph().getEdges()) {
            g2.drawLine(edge.getSource().getX(), edge.getSource().getY(),
                    edge.getDestination().getX(), edge.getDestination().getY());
        }

        // Dibujar Nodos
        for (Node n : graphManager.getGraph().getNodes()) {
            if (highlightedPath.contains(n)) {
                g2.setColor(Color.GREEN); // Resaltar ruta
            } else if (n.equals(selectedNode)) {
                g2.setColor(Color.ORANGE); // Nodo seleccionado para arista
            } else {
                g2.setColor(Color.BLUE);
            }

            g2.fillOval(n.getX() - 15, n.getY() - 15, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawString(n.getLabel(), n.getX() - 10, n.getY() - 20);
        }
    }
}
