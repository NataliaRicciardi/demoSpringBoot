package com.example.demo;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name="jobs")
public class Job {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String name;
	@Column(nullable = false)
	private String status;
	
	@CreatedDate
	@Column(nullable = false, updatable = false)
	private LocalDateTime submittedAt;
	
	private LocalDateTime completedAt;
	
	protected Job() {} // required constructor
	
	public Job(String name, String status) {
		this.name = name;
		this.status = status;
	}
	
	public void markCompleted() {
		this.completedAt = LocalDateTime.now();
	}
	
	public Long getId() {
		return this.id;
	}
	
	public String getName() {
		return this.name;
	}
	
	public String getStatus() {
		return this.status;
	}
	
	public void setStatus(String status) {
		this.status = status;
	}
	
	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}

	public LocalDateTime getCompletedAt() {
		return completedAt;
	}
}
