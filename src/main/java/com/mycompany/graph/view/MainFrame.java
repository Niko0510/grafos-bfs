package com.mycompany.graph.view;

import com.mycompany.graph.logic.GraphManager;
import com.mycompany.graph.logic.JsonPersistenceImpl;
import com.mycompany.graph.model.Node;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class MainFrame extends JFrame {

    private final GraphManager graphManager = new GraphManager();
    private final GraphPanel graphPanel;
    private final JsonPersistenceImpl persistence = new JsonPersistenceImpl();

    public MainFrame() {
        setTitle("Sistema de Gestión de Grafos (BFS)");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        graphPanel = new GraphPanel(graphManager);
        add(graphPanel, BorderLayout.CENTER);

        // Panel de Control
        JPanel controlPanel = new JPanel();
        JButton btnBFS = new JButton("Ejecutar BFS");
        JButton btnSave = new JButton("Guardar");
        JButton btnLoad = new JButton("Cargar");

        controlPanel.add(btnBFS);
        controlPanel.add(btnSave);
        controlPanel.add(btnLoad);
        add(controlPanel, BorderLayout.SOUTH);

        // Lógica del botón BFS
        btnBFS.addActionListener(e -> {
            String startLabel = JOptionPane.showInputDialog(this, "Nombre del Nodo de Inicio (ej. N1):");
            String targetLabel = JOptionPane.showInputDialog(this, "Nombre del Nodo Destino (ej. N2):");

            Node start = null;
            Node target = null;

            // Buscar los nodos por su etiqueta (label)
            for (Node n : graphManager.getGraph().getNodes()) {
                if (n.getLabel().equalsIgnoreCase(startLabel)) {
                    start = n;
                }
                if (n.getLabel().equalsIgnoreCase(targetLabel)) {
                    target = n;
                }
            }

            if (start != null && target != null) {
                List<Node> path = graphManager.calculateBFS(start, target);
                if (path.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No existe un camino entre " + startLabel + " y " + targetLabel);
                    graphPanel.setHighlightedPath(new ArrayList<>()); // Limpiar ruta previa
                } else {
                    graphPanel.setHighlightedPath(path);
                    JOptionPane.showMessageDialog(this, "¡Camino encontrado!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "No se encontraron los nodos con esos nombres.");
            }
        });
        // Lógica Guardar/Cargar
        btnSave.addActionListener(e -> {
            try {
                persistence.save(graphManager.getGraph(), "grafo.json");
                JOptionPane.showMessageDialog(this, "Guardado con éxito.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnLoad.addActionListener(e -> {
            try {
                graphManager.setGraph(persistence.load("grafo.json"));
                graphPanel.repaint();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
