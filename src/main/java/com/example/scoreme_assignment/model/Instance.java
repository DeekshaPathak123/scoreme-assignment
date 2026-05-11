package com.example.scoreme_assignment.model;

import java.util.List;

public class Instance {

    private List<String> tasks;

    private List<int[]> conflicts;

    private List<double[]> resources;

    private List<double[]> capacities;

    private List<int[]> windows;

    private List<Double> weights;

    private int K;

    public List<String> getTasks() {
        return tasks;
    }

    public void setTasks(List<String> tasks) {
        this.tasks = tasks;
    }

    public List<int[]> getConflicts() {
        return conflicts;
    }

    public void setConflicts(List<int[]> conflicts) {
        this.conflicts = conflicts;
    }

    public List<double[]> getResources() {
        return resources;
    }

    public void setResources(List<double[]> resources) {
        this.resources = resources;
    }

    public List<double[]> getCapacities() {
        return capacities;
    }

    public void setCapacities(List<double[]> capacities) {
        this.capacities = capacities;
    }

    public List<int[]> getWindows() {
        return windows;
    }

    public void setWindows(List<int[]> windows) {
        this.windows = windows;
    }

    public List<Double> getWeights() {
        return weights;
    }

    public void setWeights(List<Double> weights) {
        this.weights = weights;
    }

    public int getK() {
        return K;
    }

    public void setK(int k) {
        K = k;
    }
}