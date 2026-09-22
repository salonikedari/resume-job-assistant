package com.jsp.resumeAssistant.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jsp.resumeAssistant.entity.Resume;
@Repository
public interface ResumeRepository extends JpaRepository<Resume, Integer> {

}
