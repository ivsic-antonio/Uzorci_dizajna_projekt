package edu.unizg.foi.uzdiz.aivsic;

import edu.unizg.foi.uzdiz.aivsic.composite.StationLeaf;

import java.util.*;

public class Graph {

    private Map<String, StationLeaf> stations = new HashMap<>();
    private Map<StationLeaf, List<Connection>> adjacencyList = new HashMap<>();

    public static Graph buildGraph(Map<String, List<StationLeaf>> railroadMap) {
        Graph graph = new Graph();

        for (List<StationLeaf> stations : railroadMap.values()) {
            for (StationLeaf station : stations) {
                graph.addStation(station);
            }
        }

        for (List<StationLeaf> stations : railroadMap.values()) {
            for (int i = 0; i < stations.size() - 1; i++) {
                StationLeaf current = stations.get(i);
                StationLeaf next = stations.get(i + 1);
                double weight = current.getRailroadLength();
                graph.addEdge(current, next, weight);
            }
        }

        Set<String> visited = new HashSet<>();
        for (String railroadMark : railroadMap.keySet()) {
            List<StationLeaf> stations = railroadMap.get(railroadMark);
            for (int i = 0; i < stations.size(); i++) {
                StationLeaf current = stations.get(i);
                if (!visited.contains(current.getStationName())) {
                    visited.add(current.getStationName());
                    for (String otherRailroadMark : railroadMap.keySet()) {
                        if (!railroadMark.equals(otherRailroadMark)) {
                            List<StationLeaf> otherRailroadStations = railroadMap.get(otherRailroadMark);
                            for (StationLeaf otherStation : otherRailroadStations) {
                                if (current.getStationName().equals(otherStation.getStationName())) {
                                    double weight = current.getRailroadLength();
                                    graph.addEdge(current, otherStation, weight);
                                }
                            }
                        }
                    }
                }
            }
        }

        return graph;
    }

    public void addStation(StationLeaf station) {
        stations.put(station.getStationName(), station);
        adjacencyList.putIfAbsent(station, new ArrayList<>());
    }

    public StationLeaf getStation(String stationName) {
        return stations.get(stationName);
    }

    public void addEdge(StationLeaf station1, StationLeaf station2, double weight) {
        adjacencyList.get(station1).add(new Connection(station2, weight));
        adjacencyList.get(station2).add(new Connection(station1, weight)); // bidirectional
    }

    public List<Connection> getNeighbors(StationLeaf station) {
        return adjacencyList.get(station);
    }

    class Connection {
        StationLeaf neighbor;
        double weight;

        public Connection(StationLeaf neighbor, double weight) {
            this.neighbor = neighbor;
            this.weight = weight;
        }
    }

}
