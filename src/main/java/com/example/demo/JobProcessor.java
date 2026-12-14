package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JobProcessor {
	
	private final JobRepository jobRepository;
	private static final Logger log = LoggerFactory.getLogger(JobProcessor.class);
	
	public JobProcessor(JobRepository jobRepository) {
		this.jobRepository = jobRepository;
	}
	
	public void processJob(Job jobTask) throws InterruptedException {
		
		jobTask.setStatus("RUNNING");
		jobRepository.save(jobTask);
		log.info("Starting job " + jobTask.getId() + ": " + jobTask.getName());
		
		Thread.sleep(5000);
		
		log.info("Job " + jobTask.getId() + " finished.");
		jobTask.setStatus("COMPLETED");
		jobTask.markCompleted();
		jobRepository.save(jobTask);
	}
}
