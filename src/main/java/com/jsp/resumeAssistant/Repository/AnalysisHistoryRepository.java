package com.jsp.resumeAssistant.Repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jsp.resumeAssistant.entity.AnalysisHistory;

@Repository
public interface AnalysisHistoryRepository extends JpaRepository<AnalysisHistory, Integer> {

}