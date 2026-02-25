package com.mycompany.graph.view;

import com.mycompany.graph.logic.GraphManager;
import com.mycompany.graph.logic.JsonPersistenceImpl;
import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class MainFrame extends JFrame {

    private final GraphManager graphManager = new GraphManager();
    private GraphPanel graphPanel;
    private final JsonPersistenceImpl persistence = new JsonPersistenceImpl();
    private Node lastStartNode = null;
    private Node lastTargetNode = null;
    private JLabel lblTotalNodes;
    private JLabel lblTotalEdges;
    private JLabel lblBfsTime;
    private JLabel lblPathLength;

    public MainFrame() {
        setupWindow();
        initGraphPanel();
        initDashboard();
        initControlPanels();
        setupActionListeners();
        updateGraphStats();
    }

    private void setupWindow() {
        setTitle("Sistema de Gestión de Grafos (BFS)");
        setSize(1000, 750); // Un poco más ancho para el dashboard
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Instrucciones en el tope
        JLabel lblInstructions = new JLabel(" IZQUIERDO: Crear/Conectar | DERECHO: Menú | CTRL + DERECHO: Mover | Doble Click: Renombrar");
        lblInstructions.setFont(new Font("Arial", Font.ITALIC, 11));
        lblInstructions.setBorder(new EmptyBorder(5, 10, 5, 10));
        add(lblInstructions, BorderLayout.NORTH);
    }

    private void initGraphPanel() {
        graphPanel = new GraphPanel(graphManager, () -> updateGraphStats());
        add(graphPanel, BorderLayout.CENTER);
    }

    private JTextField txtStartNode, txtEndNode;

    private void initDashboard() {
        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setPreferredSize(new Dimension(260, 0));
        sidePanel.setBorder(new CompoundBorder(
                new TitledBorder("Dashboard / Rendimiento"),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // 1. Inicializar Labels
        lblTotalNodes = new JLabel("Nodos: 0");
        lblTotalEdges = new JLabel("Aristas: 0");
        lblBfsTime = new JLabel("Tiempo BFS: 0.0000 ms");
        lblBfsTime.setForeground(new Color(192, 57, 43));
        lblPathLength = new JLabel("Longitud Ruta: 0 nodos");

        // Estilo común
        Font infoFont = new Font("Monospaced", Font.BOLD, 13);
        for (JLabel lbl : new JLabel[]{lblTotalNodes, lblTotalEdges, lblBfsTime, lblPathLength}) {
            lbl.setFont(infoFont);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JPanel inputPanel = new JPanel(new GridLayout(4, 1, 2, 2));
        inputPanel.setMaximumSize(new Dimension(230, 100));
        inputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtStartNode = new JTextField();
        txtEndNode = new JTextField();
        inputPanel.add(new JLabel("Nodo Inicio (ej: 1):"));
        inputPanel.add(txtStartNode);
        inputPanel.add(new JLabel("Nodo Destino (ej: 5):"));
        inputPanel.add(txtEndNode);

        sidePanel.add(lblTotalNodes);
        sidePanel.add(lblTotalEdges);

        sidePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        sidePanel.add(new JSeparator(JSeparator.HORIZONTAL));
        sidePanel.add(Box.createRigidArea(new Dimension(0, 15)));

        sidePanel.add(inputPanel);

        sidePanel.add(Box.createRigidArea(new Dimension(0, 15)));
        sidePanel.add(new JSeparator(JSeparator.HORIZONTAL));
        sidePanel.add(Box.createRigidArea(new Dimension(0, 15)));

        sidePanel.add(lblBfsTime);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidePanel.add(lblPathLength);

        sidePanel.add(Box.createVerticalGlue());

        add(sidePanel, BorderLayout.EAST);
    }
    private JButton btnGenerate, btnBFS, btnSave, btnLoad, btnAnimate, btnLayout, btnClear;
    private JTextField txtNumNodes;
    private JSlider sldDensity;

    private void initControlPanels() {
        JPanel southContainer = new JPanel(new GridLayout(2, 1));

        // Generador Aleatorio
        JPanel randomPanel = new JPanel();
        randomPanel.setBorder(new TitledBorder("Generador Aleatorio"));
        btnLayout = new JButton("Ordenar Grafo");
        txtNumNodes = new JTextField("10", 4);
        sldDensity = new JSlider(0, 100, 20);
        btnGenerate = new JButton("Generar Grafo");

        randomPanel.add(btnLayout);
        randomPanel.add(new JLabel("Nodos:"));
        randomPanel.add(txtNumNodes);
        randomPanel.add(new JLabel("Densidad:"));
        randomPanel.add(sldDensity);
        randomPanel.add(btnGenerate);

        // Acciones Principales
        JPanel controlPanel = new JPanel();
        btnBFS = new JButton("Ejecutar BFS");
        btnAnimate = new JButton("Animar Ruta");
        btnSave = new JButton("Guardar");
        btnLoad = new JButton("Cargar");
        btnClear = new JButton("Limpiar Todo");

        controlPanel.add(btnBFS);
        controlPanel.add(btnAnimate);
        controlPanel.add(btnSave);
        controlPanel.add(btnLoad);
        controlPanel.add(btnClear);

        southContainer.add(randomPanel);
        southContainer.add(controlPanel);
        add(southContainer, BorderLayout.SOUTH);
    }

    private void setupActionListeners() {

        // --- BOTÓN: GENERAR GRAFO ALEATORIO ---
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

                // Generar y limpiar estados
                graphManager.generateRandom(numNodes, sldDensity.getValue(), graphPanel.getWidth(), graphPanel.getHeight());
                lastStartNode = null;
                lastTargetNode = null;
                graphPanel.setHighlightedPath(new ArrayList<>());

                updateGraphStats();
                graphPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Número de nodos inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // --- BOTÓN: EJECUTAR BFS (Desde campos fijos) ---
        btnBFS.addActionListener(e -> {
            String startInput = txtStartNode.getText().trim();
            String targetInput = txtEndNode.getText().trim();

            if (startInput.isEmpty() || targetInput.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, ingresa inicio y fin en el panel derecho.");
                return;
            }

            lastStartNode = null;
            lastTargetNode = null;

            for (Node n : graphManager.getGraph().getNodes()) {
                if (n.getLabel().equalsIgnoreCase(startInput) || n.getLabel().equalsIgnoreCase("N" + startInput)) {
                    lastStartNode = n;
                }
                if (n.getLabel().equalsIgnoreCase(targetInput) || n.getLabel().equalsIgnoreCase("N" + targetInput)) {
                    lastTargetNode = n;
                }
            }

            if (lastStartNode != null && lastTargetNode != null) {
                // Medición de rendimiento
                long startTime = System.nanoTime();
                List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);
                long endTime = System.nanoTime();

                double durationMs = (endTime - startTime) / 1_000_000.0;

                if (path.isEmpty()) {
                    lblBfsTime.setText("Tiempo BFS: " + String.format("%.4f", durationMs) + " ms");
                    lblPathLength.setText("Longitud: Inalcanzable");
                    graphPanel.setHighlightedPath(new ArrayList<>());
                } else {
                    lblBfsTime.setText("Tiempo BFS: " + String.format("%.4f", durationMs) + " ms");

                    lblPathLength.setText("Ruta: " + path.size() + " nodos");
                    graphPanel.setHighlightedPath(path);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nodos no encontrados. Verifica los nombres/números.");
            }
            graphPanel.repaint();
        });

        // --- BOTÓN: ANIMAR RUTA (Usa la memoria del último BFS) ---
        btnAnimate.addActionListener(e -> {
            if (lastStartNode == null || lastTargetNode == null) {
                JOptionPane.showMessageDialog(this, "Primero ejecuta un BFS para definir la ruta.");
                return;
            }
            List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);
            if (!path.isEmpty()) {
                graphPanel.animatePath(path);
            }
        });

        // --- BOTÓN: ORDENAR GRAFO (Layout Animado) ---
        btnLayout.addActionListener(e -> {
            Timer layoutTimer = new Timer(20, new java.awt.event.ActionListener() {
                int iterations = 0;

                @Override
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    graphManager.applyForceLayoutStep(graphPanel.getWidth(), graphPanel.getHeight());
                    graphPanel.repaint();
                    iterations++;
                    if (iterations > 60) {
                        ((Timer) evt.getSource()).stop();
                    }
                }
            });
            layoutTimer.start();
        });

        // --- BOTÓN: GUARDAR ---
        btnSave.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    String path = fileChooser.getSelectedFile().getAbsolutePath();
                    if (!path.toLowerCase().endsWith(".json")) {
                        path += ".json";
                    }
                    persistence.save(graphManager.getGraph(), path);
                    JOptionPane.showMessageDialog(this, "Grafo guardado.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
                }
            }
        });

        // --- BOTÓN: CARGAR ---
        btnLoad.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    Graph loadedGraph = persistence.load(fileChooser.getSelectedFile().getAbsolutePath());
                    graphManager.setGraph(loadedGraph);

                    // Resetear estado visual
                    lastStartNode = null;
                    lastTargetNode = null;
                    txtStartNode.setText("");
                    txtEndNode.setText("");
                    graphPanel.setHighlightedPath(new ArrayList<>());

                    updateGraphStats();
                    graphPanel.repaint();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Archivo inválido.");
                }
            }
        });

        btnClear.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "¿Borrar todo?") == JOptionPane.YES_OPTION) {
                graphManager.clearGraph();
                lastStartNode = null;
                lastTargetNode = null;
                txtStartNode.setText("");
                txtEndNode.setText("");
                lblBfsTime.setText("Tiempo BFS: 0 ms");
                lblPathLength.setText("Longitud Ruta: 0");
                graphPanel.setHighlightedPath(new ArrayList<>());
                updateGraphStats();
                graphPanel.repaint();
            }
        });
    }

    /*public MainFrame() {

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
        JButton btnLayout = new JButton("Ordenar Grafo");
        randomPanel.add(btnLayout);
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
            String startInputRaw = JOptionPane.showInputDialog(this, "Inicio (Nombre o número):");
            String targetInputRaw = JOptionPane.showInputDialog(this, "Destino (Nombre o número):");

            if (startInputRaw == null || targetInputRaw == null) {
                return;
            }

            // 1. Limpiamos las variables previas para buscar de nuevo
            lastStartNode = null;
            lastTargetNode = null;

            String startInput = startInputRaw.trim();
            String targetInput = targetInputRaw.trim();

            // 2. Búsqueda flexible en la lista de nodos
            for (Node n : graphManager.getGraph().getNodes()) {
                // Comprobar coincidencia exacta o con prefijo "N"
                if (n.getLabel().equalsIgnoreCase(startInput) || n.getLabel().equalsIgnoreCase("N" + startInput)) {
                    lastStartNode = n;
                }
                if (n.getLabel().equalsIgnoreCase(targetInput) || n.getLabel().equalsIgnoreCase("N" + targetInput)) {
                    lastTargetNode = n;
                }
            }

            // 3. Ejecución si se encontraron
            if (lastStartNode != null && lastTargetNode != null) {
                long startTime = System.nanoTime();
                List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);
                long endTime = System.nanoTime();

                double durationMs = (endTime - startTime) / 1_000_000.0;

                if (path.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Inalcanzable.");
                    graphPanel.setHighlightedPath(new ArrayList<>());
                } else {
                    graphPanel.setHighlightedPath(path);
                    // Actualizar Dashboard (si lo tienes)
                    lblBfsTime.setText("Tiempo BFS: " + String.format("%.4f", durationMs) + " ms");
                    lblPathLength.setText("Longitud Ruta: " + (path.size() - 1));
                }
            } else {
                JOptionPane.showMessageDialog(this, "Nodos no encontrados. Verifica los nombres.");
            }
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
            // Si no hay nodos guardados en memoria, forzamos al usuario a definirlos usando btnBFS
            if (lastStartNode == null || lastTargetNode == null) {
                JOptionPane.showMessageDialog(this, "No hay una ruta definida. Indica el inicio y fin primero.");
                btnBFS.doClick(); // Simula presionar el botón BFS
                return;
            }

            // Volvemos a calcular la ruta por si el grafo cambió 
            List<Node> path = graphManager.calculateBFS(lastStartNode, lastTargetNode);

            if (!path.isEmpty()) {
                graphPanel.animatePath(path);
            } else {
                JOptionPane.showMessageDialog(this, "La ruta ya no es válida o el destino es inalcanzable.");
            }
        });

        btnLayout.addActionListener(e -> {
            Timer layoutTimer = new Timer(20, new java.awt.event.ActionListener() {
                int iterations = 0;

                @Override
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    graphManager.applyForceLayoutStep(graphPanel.getWidth(), graphPanel.getHeight());
                    graphPanel.repaint();

                    iterations++;
                    if (iterations > 60) { // Se detiene tras 60 pasos
                        ((Timer) evt.getSource()).stop();
                    }
                }
            });
            layoutTimer.start();
        });

        JButton btnClear = new JButton("Limpiar Todo");
        controlPanel.add(btnClear);

        btnClear.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "¿Borrar todo el grafo actual?");
            if (confirm == JOptionPane.YES_OPTION) {
                graphManager.clearGraph();
                lastStartNode = null;
                lastTargetNode = null;
                graphPanel.setHighlightedPath(new ArrayList<>());
                graphPanel.repaint();
                updateGraphStats(); // Si tienes el Dashboard
            }
        });
    }*/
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
