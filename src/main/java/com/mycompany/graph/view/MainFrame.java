package com.mycompany.graph.view;

import com.mycompany.graph.logic.GraphManager;
import com.mycompany.graph.logic.JsonPersistenceImpl;
import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class MainFrame extends JFrame {

    private final GraphManager graphManager = new GraphManager();
    private final GraphPanel graphPanel;
    private final JsonPersistenceImpl persistence = new JsonPersistenceImpl();
    private Node lastStartNode = null;
    private Node lastTargetNode = null;
    private JLabel lblTotalNodes;
    private JLabel lblTotalEdges;
    private JLabel lblBfsTime;
    private JLabel lblPathLength;

    public MainFrame() {

        // 1. Configuración de la Ventana
        setTitle("Sistema de Gestión de Grafos (BFS)");
        setSize(900, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        graphPanel = new GraphPanel(graphManager, () -> updateGraphStats());

        add(graphPanel, BorderLayout.CENTER);
        JLabel lblInstructions = new JLabel(" IZQUIERDO: Crear/Conectar Nodos | DERECHO sobre nodo: Eliminar");
        lblInstructions.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInstructions.setForeground(Color.GRAY);
        add(lblInstructions, BorderLayout.NORTH);
        // 3. Creación del Panel Inferior (Contenedor de Controles)
        JPanel southContainer = new JPanel(new GridLayout(2, 1));

        // --- Sub-panel: Generador Aleatorio ---
        JPanel randomPanel = new JPanel();
        randomPanel.setBorder(new TitledBorder("Generador Aleatorio"));
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBorder(new TitledBorder("Dashboard / Rendimiento"));
        sidePanel.setPreferredSize(new Dimension(220, 0));

        lblTotalNodes = new JLabel("Nodos: 0");
        lblTotalEdges = new JLabel("Aristas: 0");
        lblBfsTime = new JLabel("Tiempo BFS: 0 ms");
        lblPathLength = new JLabel("Longitud Ruta: 0");

        // Estilo para que se vea más profesional
        Font infoFont = new Font("Monospaced", Font.BOLD, 13);
        lblTotalNodes.setFont(infoFont);
        lblTotalEdges.setFont(infoFont);
        lblBfsTime.setFont(infoFont);
        lblBfsTime.setForeground(new Color(192, 57, 43)); // Rojo para resaltar tiempo
        lblPathLength.setFont(infoFont);

        sidePanel.add(lblTotalNodes);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 10))); // Espaciador
        sidePanel.add(lblTotalEdges);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidePanel.add(new JSeparator());
        sidePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidePanel.add(lblBfsTime);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidePanel.add(lblPathLength);

        // Lo añadimos a la derecha (EAST)
        add(sidePanel, BorderLayout.EAST);
        JTextField txtNumNodes = new JTextField("10", 5);
        JSlider sldDensity = new JSlider(0, 100, 20);
        sldDensity.setToolTipText("Densidad de conexiones");
        JButton btnGenerate = new JButton("Generar Grafo");
        JButton btnAnimate = new JButton("Animar Ruta");

        randomPanel.add(new JLabel("Nodos:"));
        randomPanel.add(txtNumNodes);
        randomPanel.add(new JLabel("Densidad:"));
        randomPanel.add(sldDensity);
        randomPanel.add(btnGenerate);

        // --- Sub-panel: Gestión y BFS ---
        JPanel controlPanel = new JPanel();
        JButton btnBFS = new JButton("Ejecutar BFS");
        JButton btnSave = new JButton("Guardar");
        JButton btnLoad = new JButton("Cargar");

        controlPanel.add(btnBFS);
        controlPanel.add(btnSave);
        controlPanel.add(btnLoad);
        controlPanel.add(btnAnimate);
        // Agregar sub-paneles al contenedor sur
        southContainer.add(randomPanel);
        southContainer.add(controlPanel);
        add(southContainer, BorderLayout.SOUTH);

        // 4. Lógica de los Botones (Action Listeners)
        // Botón: Generar Grafo
        btnGenerate.addActionListener(e -> {
            try {
                int numNodes = Integer.parseInt(txtNumNodes.getText());
                if (numNodes <= 0) {
                    throw new NumberFormatException();
                }

                if (numNodes > 100) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Generar más de 100 nodos puede ralentizar la visualización. ¿Continuar?");
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                graphManager.generateRandom(numNodes, sldDensity.getValue(), graphPanel.getWidth(), graphPanel.getHeight());

                lastStartNode = null;
                lastTargetNode = null;
                graphPanel.setHighlightedPath(new ArrayList<>());
                graphPanel.repaint();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa un número de nodos válido (entero > 0).",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Botón: Ejecutar BFS
        btnBFS.addActionListener(e -> {
            // Pedir datos
            String startInput = JOptionPane.showInputDialog(this, "Número del Nodo de Inicio:");
            String targetInput = JOptionPane.showInputDialog(this, "Número del Nodo Destino:");

            if (startInput == null || targetInput == null) {
                return;
            }

            if (!startInput.trim().matches("\\d+") || !targetInput.trim().matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Solo números positivos.");
                return;
            }

            // Buscar y asignar a las variables globales de la clase
            lastStartNode = null;
            lastTargetNode = null;
            String startLabel = "N" + startInput.trim();
            String targetLabel = "N" + targetInput.trim();

            for (Node n : graphManager.getGraph().getNodes()) {
                if (n.getLabel().equalsIgnoreCase(startLabel)) {
                    lastStartNode = n;
                }
                if (n.getLabel().equalsIgnoreCase(targetLabel)) {
                    lastTargetNode = n;
                }
            }

            if (lastStartNode != null && lastTargetNode != null) {
                long startTime = System.nanoTime();

                List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);

                long endTime = System.nanoTime();

                double durationMs = (endTime - startTime) / 1_000_000.0;

                if (path.isEmpty()) {
                    lblBfsTime.setText("Tiempo BFS: " + String.format("%.4f", durationMs) + " ms");
                    lblPathLength.setText("Longitud Ruta: 0");
                    JOptionPane.showMessageDialog(this, "Destino inalcanzable.");
                } else {
                    graphPanel.setHighlightedPath(path);

                    lblBfsTime.setText("Tiempo BFS: " + String.format("%.4f", durationMs) + " ms");
                    lblPathLength.setText("Longitud Ruta: " + (path.size() - 1) + " saltos");
                }
            }
            updateGraphStats();
        });
        // Botón: Guardar
        btnSave.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Grafo");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos JSON", "json"));

            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    String path = fileChooser.getSelectedFile().getAbsolutePath();
                    if (!path.toLowerCase().endsWith(".json")) {
                        path += ".json";
                    }
                    persistence.save(graphManager.getGraph(), path);
                    JOptionPane.showMessageDialog(this, "Grafo guardado exitosamente en:\n" + path);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

// Botón: Cargar con Selector de Archivos
        btnLoad.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Abrir Grafo");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos JSON", "json"));

            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    String path = fileChooser.getSelectedFile().getAbsolutePath();
                    Graph loadedGraph = persistence.load(path);

                    graphManager.setGraph(loadedGraph);
                    graphPanel.setHighlightedPath(new java.util.ArrayList<>()); // Limpiar rutas previas
                    graphPanel.repaint();
                    lastStartNode = null;
                    lastTargetNode = null;

                    JOptionPane.showMessageDialog(this, "Grafo cargado correctamente.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al cargar: El archivo no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        });

        btnAnimate.addActionListener(e -> {
            if (lastStartNode == null || lastTargetNode == null) {
                JOptionPane.showMessageDialog(this, "No hay una ruta previa. Por favor, define el inicio y fin.");
                btnBFS.doClick();
                return;
            }

            List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);

            if (!path.isEmpty()) {
                graphPanel.animatePath(path); // Ejecuta la animación en el panel
            } else {
                JOptionPane.showMessageDialog(this, "La ruta guardada ya no es válida o es inalcanzable.");
            }
        });
    }

    private void updateGraphStats() {
        int nodes = graphManager.getGraph().getNodes().size();
        int edges = graphManager.getGraph().getEdges().size();
        lblTotalNodes.setText("Nodos: " + nodes);
        lblTotalEdges.setText("Aristas: " + edges);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
