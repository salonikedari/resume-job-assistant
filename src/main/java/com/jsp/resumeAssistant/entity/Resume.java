package com.jsp.resumeAssistant.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;

@Entity
public class Resume {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String fileName;
	private String fileType;
	@Column(columnDefinition = "TEXT")
	private String resumeText;
	
	public Resume() {
		
	
	}

	public Resume(Integer id, String fileName, String fileType,String resumeText) {
	
		this.id = id;
		this.fileName = fileName;
		this.fileType = fileType;
		this.resumeText=resumeText;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}
	public String getResumeText() {
	    return resumeText;
	}

	public void setResumeText(String resumeText) {
	    this.resumeText = resumeText;
	}

	@Override
	public String toString() {
		return "Resume [id=" + id + ", fileName=" + fileName + ", fileType=" + fileType + ", resumeText=" + resumeText + "]";
	}
	

}