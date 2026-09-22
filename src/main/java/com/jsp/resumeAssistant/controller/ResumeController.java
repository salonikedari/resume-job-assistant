package com.jsp.resumeAssistant.controller;

import java.util.List;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jsp.resumeAssistant.Repository.ResumeRepository;
import com.jsp.resumeAssistant.entity.Resume;
import com.jsp.resumeAssistant.service.ResumeService;

import java.io.IOException;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;



@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

	private ResumeService resumeService;
	private ResumeRepository resumeRepository;

	public ResumeController(ResumeRepository resumeRepository,ResumeService resumeService) {
		
		this.resumeRepository = resumeRepository;
		this.resumeService=resumeService;
	}
	@PostMapping
    public Resume saveResume(@RequestBody Resume resume) {
	        return resumeRepository.save(resume);
	    }
	
	@GetMapping
	public List<Resume> getAllResumes() {
	    return resumeRepository.findAll();
	}
	
	@PostMapping("/upload")
	public Resume uploadResume(@RequestParam("file") MultipartFile file) {

	    try {
	        System.out.println("File name: " + file.getOriginalFilename());
	        System.out.println("File size: " + file.getSize());
	        System.out.println("Content type: " + file.getContentType());

	        String text = resumeService.extractText(file);

	        System.out.println("Extracted text length: " + text.length());

	        Resume resume = new Resume();
	        resume.setFileName(file.getOriginalFilename());
	        resume.setFileType(file.getContentType());
	        resume.setResumeText(text);

	        return resumeRepository.save(resume);

	    } catch (IOException e) {
	        throw new RuntimeException("Error reading PDF", e);
	    }
	}
	
}
