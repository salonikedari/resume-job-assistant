package com.jsp.resumeAssistant.service;

import org.springframework.stereotype.Service;

import com.jsp.resumeAssistant.Repository.JobRepository;
import com.jsp.resumeAssistant.entity.JobDescription;


@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobDescription saveJob(JobDescription job) {
        return jobRepository.save(job);
    }
}