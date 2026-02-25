package com.mycompany.graph.logic;

import com.mycompany.graph.model.Graph;
import com.mycompany.graph.model.Node;
import java.util.*;

public class BFSExecutor {

    public static List<Node> findPath(Graph graph, Node start, Node target) {
        if (start == null || target == null) {
            return Collections.emptyList();
        }

        // 1. Limpiar estados previos (visited y parent)
        graph.resetAllNodes();

        // 2. Cola para BFS
        Queue<Node> queue = new LinkedList<>();

        start.setVisited(true);
        queue.add(start);

        boolean found = false;

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.equals(target)) {
                found = true;
                break;
            }

            for (Node neighbor : graph.getNeighbors(current)) {
                if (!neighbor.isVisited()) {
                    neighbor.setVisited(true);
                    neighbor.setParent(current); // Guardamos de dónde venimos
                    queue.add(neighbor);
                }
            }
        }

        // 3. Reconstruir el camino si se encontró el destino
        if (found) {
            return reconstructPath(target);
        }

        return Collections.emptyList(); // Camino no encontrado
    }

    private static List<Node> reconstructPath(Node target) {
        List<Node> path = new ArrayList<>();
        Node step = target;
        while (step != null) {
            path.add(0, step); // Agregar al inicio para que el orden sea Start -> Target
            step = step.getParent();
        }
        return path;
    }
}
