package com.metro.demo.config;

import com.metro.demo.model.Edge;
import com.metro.demo.model.Route;
import com.metro.demo.model.Station;
import com.metro.demo.model.enums.LineEnum;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class MetroGraph {

    private static final int TRANSFER_MINUTES = 5;

    public Map<String, List<Edge>> build(List<Station> stations) {
        Map<String, List<Edge>> graph = new HashMap<>();

        Map<LineEnum, List<Station>> byLine = stations.stream()
                .collect(Collectors.groupingBy(Station::line));
        for (List<Station> line : byLine.values()) {
            List<Station> sorted = line.stream()
                    .sorted(Comparator.comparingInt(Station::position))
                    .toList();
            for (int i = 0; i < sorted.size() - 1; i++) {
                Station current = sorted.get(i);
                Station next = sorted.get(i + 1);
                connect(graph, current.id(), next.id(), minutes(current, next));
            }
        }

        Map<String, List<Station>> byName = stations.stream()
                .collect(Collectors.groupingBy(Station::name));
        for (List<Station> group : byName.values()) {
            for (int i = 0; i < group.size(); i++) {
                for (int j = i + 1; j < group.size(); j++) {
                    connect(graph, group.get(i).id(), group.get(j).id(), TRANSFER_MINUTES);
                }
            }
        }

        connect(graph, "green-consolacao", "yellow-paulista", TRANSFER_MINUTES);

        return graph;
    }

    private void connect(Map<String, List<Edge>> graph, String a, String b, int minutes) {
        graph.computeIfAbsent(a, k -> new ArrayList<>()).add(new Edge(b, minutes));
        graph.computeIfAbsent(b, k -> new ArrayList<>()).add(new Edge(a, minutes));
    }

    private int minutes(Station a, Station b) {
        double km = distanceKm(a.latitude(), a.longitude(), b.latitude(), b.longitude());
        return (int) Math.max(2, Math.round(km * 2));
    }

    public double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lng2 - lng1);
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 6371 * 2 * Math.asin(Math.sqrt(h));
    }

    public Route shortestPath(Map<String, List<Edge>> graph, String from, String to, Map<String, Integer> penalties) {
        Map<String, Integer> cost = new HashMap<>();
        Map<String, String> previous = new HashMap<>();

        PriorityQueue<Edge> queue = new PriorityQueue<>(Comparator.comparingInt(Edge::minutes));

        cost.put(from, 0);
        queue.add(new Edge(from, 0));

        while (!queue.isEmpty()) {
            Edge current = queue.poll();
            if (current.to().equals(to)) {
                break;
            }
            if (current.minutes() > cost.get(current.to())) {
                continue;
            }
            for (Edge next : graph.getOrDefault(current.to(), List.of())) {
                int newCost = current.minutes() + next.minutes() + penalties.getOrDefault(next.to(), 0);
                if (newCost < cost.getOrDefault(next.to(), Integer.MAX_VALUE)) {
                    cost.put(next.to(), newCost);
                    previous.put(next.to(), current.to());
                    queue.add(new Edge(next.to(), newCost));
                }
            }
        }

        List<String> path = new ArrayList<>();
        for (String at = to; at != null; at = previous.get(at)) {
            path.add(0, at);
        }
        return new Route(cost.getOrDefault(to, -1), 0, path);
    }

    public int walkMinutes(double km) {
        return (int) Math.round(km * 12);
    }

    public List<Station> nearest(List<Station> stations, double lat, double lng, int limit) {
        return stations.stream()
                .sorted(Comparator.comparingDouble(s -> distanceKm(lat, lng, s.latitude(), s.longitude())))
                .limit(limit)
                .toList();
    }
}
