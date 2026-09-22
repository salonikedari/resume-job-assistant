package com.jsp.resumeAssistant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.jsp.resumeAssistant.entity.AnalysisHistoryResponse;
import com.jsp.resumeAssistant.entity.AnalysisResult;
import com.jsp.resumeAssistant.service.GeminiService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jsp.resumeAssistant.service.AnalysisService;


@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

	
    private final AnalysisService analysisService;
    private final GeminiService geminiService;
  
    

    public AnalysisController(AnalysisService analysisService,GeminiService geminiService) {
        this.analysisService = analysisService;
        this.geminiService =geminiService;
      
    }

    @GetMapping
    public String analyze(
            @RequestParam int resumeId,
            @RequestParam int jobId) {

        return analysisService.prepareAnalysis(resumeId, jobId);
    }
  
    @GetMapping("/test-gemini")
    public String testGemini() {
        return geminiService.testAI();
    }
    @GetMapping("/ai")
    public AnalysisResult  analyzeWithAI(@RequestParam int resumeId,
                                @RequestParam int jobId) {
        return analysisService.analyzeWithAI(resumeId, jobId);
    }
    @GetMapping("/history")
    public List<AnalysisHistoryResponse> getAnalysisHistory() {
        return analysisService.getAllAnalysisHistory();
    }
    @GetMapping("/history/{id}")
    public AnalysisHistoryResponse getAnalysisHistoryById(@PathVariable int id) {
        return analysisService.getAnalysisHistoryById(id);
    }
}