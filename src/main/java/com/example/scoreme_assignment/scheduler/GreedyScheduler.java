package com.example.scoreme_assignment.scheduler;

import com.example.scoreme_assignment.model.Instance;
import com.example.scoreme_assignment.model.Result;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GreedyScheduler {

    public Result schedule(Instance instance) {

        long start = System.currentTimeMillis();

        int K = instance.getK();

        Map<String, Integer> assignment = new HashMap<>();

        double[][] usedResources = new double[K][4];

        List<Integer> order = buildTaskOrder(instance);

        for (int taskIndex : order) {

            String taskId =
                    instance.getTasks().get(taskIndex);

            int[] window =
                    instance.getWindows().get(taskIndex);

            int bestSlot = -1;

            double bestPenalty = Double.MAX_VALUE;

            for (int slot = window[0];
                 slot <= window[1];
                 slot++) {

                if (hasConflict(
                        taskIndex,
                        slot,
                        assignment,
                        instance
                )) {
                    continue;
                }

                if (!fitsCapacity(
                        taskIndex,
                        slot,
                        usedResources,
                        instance
                )) {
                    continue;
                }

                double penalty =
                        computePenalty(
                                taskIndex,
                                slot,
                                usedResources,
                                instance
                        );

                if (penalty < bestPenalty) {

                    bestPenalty = penalty;
                    bestSlot = slot;
                }
            }

            if (bestSlot == -1) {

                Result result = new Result();

                result.setFeasible(false);

                result.setViolationReason(
                        "No feasible slot for task "
                                + taskId
                );

                return result;
            }

            assignment.put(taskId, bestSlot);

            double[] resource =
                    instance.getResources().get(taskIndex);

            for (int d = 0; d < 4; d++) {

                usedResources[bestSlot][d]
                        += resource[d];
            }
        }

        Result result = new Result();

        result.setAssignment(assignment);

        result.setPenalty(
                calculateTotalPenalty(
                        instance,
                        assignment
                )
        );

        result.setRuntimeMs(
                System.currentTimeMillis() - start
        );

        result.setFeasible(true);

        return result;
    }

    private List<Integer> buildTaskOrder(
            Instance instance
    ) {

        List<Integer> indices = new ArrayList<>();

        for (int i = 0;
             i < instance.getTasks().size();
             i++) {

            indices.add(i);
        }

        indices.sort((a, b) -> {

            int degreeA =
                    conflictDegree(a, instance);

            int degreeB =
                    conflictDegree(b, instance);

            if (degreeA != degreeB) {

                return Integer.compare(
                        degreeB,
                        degreeA
                );
            }

            return Double.compare(
                    instance.getWeights().get(b),
                    instance.getWeights().get(a)
            );
        });

        return indices;
    }

    private int conflictDegree(
            int task,
            Instance instance
    ) {

        int count = 0;

        for (int[] edge :
                instance.getConflicts()) {

            if (edge[0] == task
                    || edge[1] == task) {

                count++;
            }
        }

        return count;
    }

    private boolean hasConflict(
            int task,
            int slot,
            Map<String, Integer> assignment,
            Instance instance
    ) {

        String taskId =
                instance.getTasks().get(task);

        for (int[] edge :
                instance.getConflicts()) {

            int u = edge[0];
            int v = edge[1];

            String uId =
                    instance.getTasks().get(u);

            String vId =
                    instance.getTasks().get(v);

            if (uId.equals(taskId)
                    && assignment.containsKey(vId)
                    && assignment.get(vId) == slot) {

                return true;
            }

            if (vId.equals(taskId)
                    && assignment.containsKey(uId)
                    && assignment.get(uId) == slot) {

                return true;
            }
        }

        return false;
    }

    private boolean fitsCapacity(
            int task,
            int slot,
            double[][] usedResources,
            Instance instance
    ) {

        double[] taskRes =
                instance.getResources().get(task);

        double[] capacity =
                instance.getCapacities().get(slot);

        for (int d = 0; d < 4; d++) {

            if (usedResources[slot][d]
                    + taskRes[d]
                    > capacity[d]) {

                return false;
            }
        }

        return true;
    }

    private double computePenalty(
            int task,
            int slot,
            double[][] usedResources,
            Instance instance
    ) {

        double weight =
                instance.getWeights().get(task);

        double penalty =
                weight * (slot + 1);

        double cpuLoad =
                usedResources[slot][0];

        penalty += 0.5 * cpuLoad * cpuLoad;

        return penalty;
    }

    private double calculateTotalPenalty(
            Instance instance,
            Map<String, Integer> assignment
    ) {

        double total = 0;

        for (int i = 0;
             i < instance.getTasks().size();
             i++) {

            String taskId =
                    instance.getTasks().get(i);

            int slot =
                    assignment.get(taskId);

            total +=
                    instance.getWeights().get(i)
                            * (slot + 1);
        }

        return total;
    }
}