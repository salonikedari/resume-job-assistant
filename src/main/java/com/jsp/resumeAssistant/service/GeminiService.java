package com.jsp.resumeAssistant.service;

import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jsp.resumeAssistant.entity.AnalysisResult;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class GeminiService {

    private final Client client;

    public GeminiService() {
        client = new Client();
    }

    public String testAI() {

        GenerateContentResponse response = client.models.generateContent(
                "gemini-3.6-flash",
                "Say: Resume Assistant Gemini AI connection is working.",
                null
        );

        return response.text();
    }
    public AnalysisResult analyzeResume(String resumeText, String jobDescription) {

        String prompt = """
                Analyze the following resume against the job description.

                RESUME:
                %s

                JOB DESCRIPTION:
                %s

                Return ONLY valid JSON. Do not use markdown or ```.

                Use exactly this structure:

                {
                  "matchPercentage": 0,
                  "matchingSkills": [],
                  "missingSkills": [],
                  "strengths": [],
                  "suggestions": []
                }

                Rules:
                - matchPercentage must be a number from 0 to 100.
                - matchingSkills must contain skills found in both the resume and job description.
                - missingSkills must contain important job skills missing from the resume.
                - strengths must contain concise resume strengths relevant to the job.
                - suggestions must contain concise improvements for the resume.
                """.formatted(resumeText, jobDescription);

        try {
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-3.6-flash",
                    prompt,
                    null
            );

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.text(), AnalysisResult.class);

        }  catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "AI service is temporarily unavailable. Please try again."
            );
        }
    }
}