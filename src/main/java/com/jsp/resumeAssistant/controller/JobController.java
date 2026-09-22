package com.jsp.resumeAssistant.controller;

import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jsp.resumeAssistant.entity.JobDescription;
import com.jsp.resumeAssistant.service.JobService;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public JobDescription createJob(@Valid @RequestBody JobDescription job) {
        return jobService.saveJob(job);
    }
}