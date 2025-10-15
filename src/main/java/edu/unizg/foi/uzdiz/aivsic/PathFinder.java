package edu.unizg.foi.uzdiz.aivsic;

import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;

import java.util.*;

public class PathFinder {
    public static void findPath(Graph graph, String startStationName, String endStationName) {
        StationLeaf start = graph.getStation(startStationName);
        StationLeaf end = graph.getStation(endStationName);

        PriorityQueue<StationLeaf> queue = new PriorityQueue<>(Comparator.comparingDouble(station -> station.getRailroadLength()));
        Map<StationLeaf, Double> distances = new HashMap<>();
        Map<StationLeaf, StationLeaf> previousStations = new HashMap<>();
        Set<StationLeaf> visited = new HashSet<>();

        distances.put(start, 0.0);
        queue.add(start);

        while (!queue.isEmpty()) {
            StationLeaf current = queue.poll();
            if (current.equals(end)) break;

            visited.add(current);

            for (Graph.Connection connection : graph.getNeighbors(current)) {
                StationLeaf neighbor = connection.neighbor;
                if (visited.contains(neighbor)) continue;
                double newDist = distances.getOrDefault(current, Double.MAX_VALUE) + connection.weight;

                if (newDist < distances.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    distances.put(neighbor, newDist);
                    previousStations.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        List<StationLeaf> path = new ArrayList<>();
        for (StationLeaf at = end; at != null; at = previousStations.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);

        printTable(path, distances);
    }

    public static void printTable(List<StationLeaf> path, Map<StationLeaf, Double> distances) {
        String leftAlignFormat = "| %-30s | %-15s | %30s |%n";

        System.out.format("+--------------------------------+-----------------+--------------------------------+%n");
        System.out.format("| Naziv stanice                  | Vrsta stanice   | Broj kilometara od početne     |%n");
        System.out.format("+--------------------------------+-----------------+--------------------------------+%n");

        for (StationLeaf station : path) {
            System.out.format(leftAlignFormat, station.getStationName(), station.getStationType(), distances.get(station));
        }
        System.out.format("+--------------------------------+-----------------+--------------------------------+%n");
    }
}
