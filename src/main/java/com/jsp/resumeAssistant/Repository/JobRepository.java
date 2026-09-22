package com.jsp.resumeAssistant.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jsp.resumeAssistant.entity.JobDescription;

@Repository
public interface JobRepository extends JpaRepository<JobDescription, Integer> {

}
