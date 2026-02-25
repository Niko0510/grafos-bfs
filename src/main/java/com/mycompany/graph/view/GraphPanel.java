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
    private Node selectedNode = null;
    private Node draggingNode = null;
    private Timer animationTimer;

    private Runnable onUpdate;

    public GraphPanel(GraphManager gm, Runnable onUpdate) {
        this.graphManager = gm;
        this.onUpdate = onUpdate;
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isControlDown() && SwingUtilities.isRightMouseButton(e)) {
                    draggingNode = findNodeAt(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // Finalizar arrastre
                draggingNode = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                // Si estamos usando Ctrl, ignoramos
                if (e.isControlDown()) {
                    return;
                }

                Node clickedNode = findNodeAt(e.getX(), e.getY());

                if (e.getClickCount() == 2 && clickedNode != null) {
                    String newName = JOptionPane.showInputDialog(GraphPanel.this,
                            "Renombrar nodo:",
                            clickedNode.getLabel());

                    if (newName != null && !newName.trim().isEmpty()) {
                        clickedNode.setLabel(newName.trim());
                        repaint();
                        if (onUpdate != null) {
                            onUpdate.run();
                        }
                    }
                    return;
                }

                if (SwingUtilities.isLeftMouseButton(e)) {
                    if (clickedNode == null) {
                        // Crear nuevo nodo...
                        String name = "N" + (graphManager.getGraph().getNodes().size() + 1);
                        graphManager.addNode(name, e.getX(), e.getY());
                    } else {
                        // Lógica de Selección y Conexión...
                        if (selectedNode == null) {
                            selectedNode = clickedNode;
                        } else if (selectedNode.equals(clickedNode)) {
                            selectedNode = null;
                        } else {
                            graphManager.addEdge(selectedNode, clickedNode);
                            selectedNode = null;
                        }
                    }
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (clickedNode != null) {
                        showPopupMenu(e, clickedNode);
                    }
                }
                repaint();
                if (onUpdate != null) {
                    onUpdate.run(); // Actualizar dashboard
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggingNode != null) {
                    int newX = Math.max(15, Math.min(getWidth() - 15, e.getX()));
                    int newY = Math.max(15, Math.min(getHeight() - 15, e.getY()));

                    draggingNode.setX(newX);
                    draggingNode.setY(newY);

                    repaint();
                }
            }
        });
    }

    public void animatePath(List<Node> fullPath) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        this.highlightedPath = new ArrayList<>();
        repaint();

        animationTimer = new Timer(500, new java.awt.event.ActionListener() {
            int index = 0;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (index < fullPath.size()) {
                    highlightedPath.add(fullPath.get(index));
                    index++;
                    repaint();
                } else {
                    ((Timer) e.getSource()).stop();
                }
            }
        });

        animationTimer.start();
    }

    private void handleNormalClicks(MouseEvent e) {
        Node clickedNode = findNodeAt(e.getX(), e.getY());
        if (SwingUtilities.isLeftMouseButton(e)) {
            if (clickedNode == null) {
                String name = "N" + (graphManager.getGraph().getNodes().size() + 1);
                graphManager.addNode(name, e.getX(), e.getY());
            } else {
                if (selectedNode == null) {
                    selectedNode = clickedNode;
                } else if (selectedNode.equals(clickedNode)) {
                    selectedNode = null;
                } else {
                    graphManager.addEdge(selectedNode, clickedNode);
                    selectedNode = null;
                }
            }
        } else if (SwingUtilities.isRightMouseButton(e)) {
            if (clickedNode != null) {
                showPopupMenu(e, clickedNode);
            }
        }
        repaint();
    }

    private void showPopupMenu(MouseEvent e, Node node) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem deleteNode = new JMenuItem("Eliminar Nodo " + node.getLabel());
        deleteNode.addActionListener(al -> {
            graphManager.removeNode(node);
            highlightedPath.clear(); // Limpiar ruta si se borra un nodo
            repaint();
        });

        JMenuItem deleteEdges = new JMenuItem("Limpiar conexiones");
        deleteEdges.addActionListener(al -> {
            graphManager.getGraph().getEdges().removeIf(edge
                    -> edge.getSource().equals(node) || edge.getDestination().equals(node));
            repaint();
        });

        if (selectedNode != null && !selectedNode.equals(node)) {
            JMenuItem deleteSpecificEdge = new JMenuItem("Eliminar conexión con " + selectedNode.getLabel());
            deleteSpecificEdge.addActionListener(al -> {
                graphManager.getGraph().removeEdge(selectedNode, node);
                selectedNode = null;
                repaint();
            });
            menu.add(deleteSpecificEdge);
            menu.addSeparator();
        }

        menu.add(deleteNode);
        menu.add(deleteEdges);
        menu.show(this, e.getX(), e.getY());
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

        // 1. Dibujar Aristas (Conexiones)
        g2.setStroke(new BasicStroke(2)); // Líneas un poco más gruesas
        g2.setColor(Color.LIGHT_GRAY);
        for (Edge edge : graphManager.getGraph().getEdges()) {
            if (highlightedPath.contains(edge.getSource()) && highlightedPath.contains(edge.getDestination())) {
                int idx1 = highlightedPath.indexOf(edge.getSource());
                int idx2 = highlightedPath.indexOf(edge.getDestination());

                if (Math.abs(idx1 - idx2) == 1) {
                    g2.setColor(new Color(46, 204, 113));
                    g2.setStroke(new BasicStroke(4));
                } else {
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.setStroke(new BasicStroke(1));
                }
            } else {
                g2.setColor(Color.LIGHT_GRAY);
                g2.setStroke(new BasicStroke(1));
            }
            g2.drawLine(edge.getSource().getX(), edge.getSource().getY(),
                    edge.getDestination().getX(), edge.getDestination().getY());
        }

        // 2. Dibujar Nodos
        for (Node n : graphManager.getGraph().getNodes()) {
            int x = n.getX();
            int y = n.getY();

            // Determinar color del nodo
            if (n.equals(selectedNode)) {
                g2.setColor(Color.ORANGE);
            } else if (highlightedPath.contains(n)) {
                g2.setColor(new Color(46, 204, 113)); // Un verde más bonito
            } else {
                g2.setColor(new Color(52, 152, 219)); // Un azul más bonito
            }

            // Dibujar el círculo del nodo
            g2.fillOval(x - 15, y - 15, 30, 30);
            g2.setColor(Color.BLACK);
            g2.drawOval(x - 15, y - 15, 30, 30);

            // Dibujar la etiqueta del nodo (N1, N2...)
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(n.getLabel(), x - 10, y - 20);

            if (highlightedPath.contains(n)) {
                int orden = highlightedPath.indexOf(n) + 1;

                g2.setColor(Color.BLACK);
                g2.fillOval(x + 8, y - 25, 18, 18);

                // Dibujar el número en blanco
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                int offset = (orden >= 10) ? 3 : 6;
                g2.drawString(String.valueOf(orden), x + offset + 8, y - 13);
            }
        }
    }
}
