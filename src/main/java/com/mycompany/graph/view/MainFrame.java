package com.mycompany.graph.view;

import com.mycompany.graph.logic.GraphManager;
import com.mycompany.graph.logic.JsonPersistenceImpl;
import com.mycompany.graph.model.Node;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class MainFrame extends JFrame {

    private final GraphManager graphManager = new GraphManager();
    private final GraphPanel graphPanel;
    private final JsonPersistenceImpl persistence = new JsonPersistenceImpl();

    public MainFrame() {
        // 1. Configuración de la Ventana
        setTitle("Sistema de Gestión de Grafos (BFS)");
        setSize(900, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 2. Inicialización del Panel de Dibujo (Centro)
        graphPanel = new GraphPanel(graphManager);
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

        JTextField txtNumNodes = new JTextField("10", 5);
        JSlider sldDensity = new JSlider(0, 100, 20);
        sldDensity.setToolTipText("Densidad de conexiones");
        JButton btnGenerate = new JButton("Generar Grafo");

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

                if (numNodes > 500) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Generar más de 500 nodos puede ralentizar la visualización. ¿Continuar?");
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                graphManager.generateRandom(numNodes, sldDensity.getValue(), graphPanel.getWidth(), graphPanel.getHeight());
                graphPanel.setHighlightedPath(new java.util.ArrayList<>()); // Limpiar ruta previa
                graphPanel.repaint();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa un número de nodos válido (entero > 0).",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Botón: Ejecutar BFS
        btnBFS.addActionListener(e -> {
            String startInput = JOptionPane.showInputDialog(this, "Número del Nodo de Inicio (ej. 1):");
            if (startInput == null) {
                return;
            }
            String targetInput = JOptionPane.showInputDialog(this, "Número del Nodo Destino (ej. 5):");
            if (targetInput == null) {
                return;
            }

            if (!startInput.trim().matches("\\d+") || !targetInput.trim().matches("\\d+")) {
                JOptionPane.showMessageDialog(this,
                        "Entrada inválida. Por favor, ingrese solo números enteros positivos.",
                        "Error de formato",
                        JOptionPane.ERROR_MESSAGE);
                return; // Detiene la ejecución si hay letras o símbolos
            }

            Node start = null;
            Node target = null;
            String startLabel = "N" + startInput.trim();
            String targetLabel = "N" + targetInput.trim();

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
                    graphPanel.setHighlightedPath(new java.util.ArrayList<>());
                } else {
                    graphPanel.setHighlightedPath(path);
                    JOptionPane.showMessageDialog(this, "¡Ruta encontrada! Pasos: " + path.size());
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Uno o ambos nodos no existen en el grafo actual.\n"
                        + "Asegúrate de que existan los nodos " + startLabel + " y " + targetLabel,
                        "Nodos no encontrados",
                        JOptionPane.WARNING_MESSAGE);
            }
        });
        // Botón: Guardar
        btnSave.addActionListener(e -> {
            try {
                persistence.save(graphManager.getGraph(), "grafo.json");
                JOptionPane.showMessageDialog(this, "Grafo guardado en 'grafo.json'.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
            }
        });

        // Botón: Cargar
        btnLoad.addActionListener(e -> {
            try {
                graphManager.setGraph(persistence.load("grafo.json"));
                graphPanel.setHighlightedPath(new java.util.ArrayList<>()); // Limpiar ruta al cargar
                graphPanel.repaint();
                JOptionPane.showMessageDialog(this, "Grafo cargado correctamente.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
