package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class JobProcessor {
	
	private final JobService jobService;
	private static final Logger log = LoggerFactory.getLogger(JobProcessor.class);
	
	public JobProcessor(JobService service) {
		this.jobService = service;
	}
	
	public void processJob(Job jobTask) throws InterruptedException {
		
		jobTask.setStatus("RUNNING");
		jobService.saveStatus(jobTask);
		log.info("Starting job " + jobTask.getId() + ": " + jobTask.getName());
		
		Thread.sleep(5000);
		
		log.info("Job " + jobTask.getId() + " finished.");
		jobTask.setStatus("COMPLETED");
		jobTask.markCompleted();
		jobService.saveStatus(jobTask);
	}
}
