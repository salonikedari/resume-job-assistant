package com.jsp.resumeAssistant.service;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsp.resumeAssistant.entity.AnalysisHistory;
import com.jsp.resumeAssistant.entity.AnalysisHistoryResponse;
import com.jsp.resumeAssistant.entity.AnalysisResult;
import com.jsp.resumeAssistant.entity.AnalysisHistoryResponse;
import com.jsp.resumeAssistant.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.util.List;

import com.jsp.resumeAssistant.Repository.AnalysisHistoryRepository;
import com.jsp.resumeAssistant.Repository.JobRepository;
import com.jsp.resumeAssistant.Repository.ResumeRepository;
import com.jsp.resumeAssistant.entity.AnalysisResult;
import com.jsp.resumeAssistant.entity.JobDescription;
import com.jsp.resumeAssistant.entity.Resume;


@Service
public class AnalysisService {

    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final GeminiService geminiService;
    private final AnalysisHistoryRepository analysisHistoryRepository;
    
    public AnalysisService(ResumeRepository resumeRepository,
            JobRepository jobRepository,
            GeminiService geminiService,
            AnalysisHistoryRepository analysisHistoryRepository) {

             this.resumeRepository = resumeRepository;
             this.jobRepository = jobRepository;
             this.geminiService = geminiService;
             this.analysisHistoryRepository = analysisHistoryRepository;
    }
    public String prepareAnalysis(int resumeId, int jobId) {
    	

        Resume resume = resumeRepository.findById(resumeId)
        		.orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));

        JobDescription job = jobRepository.findById(jobId)
        		.orElseThrow(() -> new ResourceNotFoundException(
        			    "Job not found with id: " + jobId));

        return "RESUME:\n"
                + resume.getResumeText()
                + "\n\nJOB DESCRIPTION:\n"
                + job.getDescriptionText();
    }
    public AnalysisResult analyzeWithAI(int resumeId, int jobId) {

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                 new ResourceNotFoundException("Resume not found with id: " + resumeId));

        JobDescription job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                 new ResourceNotFoundException("Job not found with id: " + jobId));

        AnalysisResult result = geminiService.analyzeResume(
                resume.getResumeText(),
                job.getDescriptionText()
        );

        try {
            ObjectMapper mapper = new ObjectMapper();

            AnalysisHistory history = new AnalysisHistory();

            history.setResumeId(resumeId);
            history.setJobId(jobId);
            history.setMatchPercentage(result.getMatchPercentage());

            history.setMatchingSkills(
                    mapper.writeValueAsString(result.getMatchingSkills()));

            history.setMissingSkills(
                    mapper.writeValueAsString(result.getMissingSkills()));

            history.setStrengths(
                    mapper.writeValueAsString(result.getStrengths()));

            history.setSuggestions(
                    mapper.writeValueAsString(result.getSuggestions()));

            history.setAnalyzedAt(LocalDateTime.now());

            analysisHistoryRepository.save(history);

        } catch (Exception e) {
            throw new RuntimeException("Failed to save analysis history", e);
        }

        return result;
    }
    public List<AnalysisHistoryResponse> getAllAnalysisHistory() {

        ObjectMapper mapper = new ObjectMapper();

        return analysisHistoryRepository.findAll()
                .stream()
                .map(history -> {

                    try {
                        AnalysisHistoryResponse response = new AnalysisHistoryResponse();

                        response.setId(history.getId());
                        response.setResumeId(history.getResumeId());
                        response.setJobId(history.getJobId());
                        response.setMatchPercentage(history.getMatchPercentage());
                        response.setAnalyzedAt(history.getAnalyzedAt());

                        response.setMatchingSkills(
                                mapper.readValue(
                                        history.getMatchingSkills(),
                                        mapper.getTypeFactory()
                                                .constructCollectionType(List.class, String.class)
                                )
                        );

                        response.setMissingSkills(
                                mapper.readValue(
                                        history.getMissingSkills(),
                                        mapper.getTypeFactory()
                                                .constructCollectionType(List.class, String.class)
                                )
                        );

                        response.setStrengths(
                                mapper.readValue(
                                        history.getStrengths(),
                                        mapper.getTypeFactory()
                                                .constructCollectionType(List.class, String.class)
                                )
                        );

                        response.setSuggestions(
                                mapper.readValue(
                                        history.getSuggestions(),
                                        mapper.getTypeFactory()
                                                .constructCollectionType(List.class, String.class)
                                )
                        );

                        return response;

                    } catch (Exception e) {
                        throw new RuntimeException(
                                "Failed to convert analysis history", e);
                    }
                })
                .toList();
    }
    public AnalysisHistoryResponse getAnalysisHistoryById(int id) {

        AnalysisHistory history = analysisHistoryRepository.findById(id)
                .orElseThrow(() ->
                 new ResourceNotFoundException("Analysis not found with id: " + id));

        try {
            ObjectMapper mapper = new ObjectMapper();

            AnalysisHistoryResponse response = new AnalysisHistoryResponse();

            response.setId(history.getId());
            response.setResumeId(history.getResumeId());
            response.setJobId(history.getJobId());
            response.setMatchPercentage(history.getMatchPercentage());
            response.setAnalyzedAt(history.getAnalyzedAt());

            response.setMatchingSkills(
                    mapper.readValue(history.getMatchingSkills(),
                            mapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setMissingSkills(
                    mapper.readValue(history.getMissingSkills(),
                            mapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setStrengths(
                    mapper.readValue(history.getStrengths(),
                            mapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setSuggestions(
                    mapper.readValue(history.getSuggestions(),
                            mapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert analysis history", e);
        }
    }
}