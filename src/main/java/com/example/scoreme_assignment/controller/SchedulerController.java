package com.example.scoreme_assignment.controller;

import com.example.scoreme_assignment.model.Instance;
import com.example.scoreme_assignment.model.Result;
import com.example.scoreme_assignment.scheduler.GreedyScheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/schedule")
public class SchedulerController {

    @Autowired
    private GreedyScheduler scheduler;

    @PostMapping
    public Result schedule(
            @RequestBody Instance instance
    ) {

        return scheduler.schedule(instance);
    }
}