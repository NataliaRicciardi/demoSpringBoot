package com.example.demo;

import org.springframework.stereotype.Component;

@Component
public class JobProcessor {
	
	private final JobService jobService;
	
	public JobProcessor(JobService service) {
		this.jobService = service;
	}
	
	public void processJob(Job jobTask) throws InterruptedException {
		
		jobTask.setStatus("RUNNING");
		jobService.saveStatus(jobTask);
		System.out.println("Starting job " + jobTask.getId() + ": " + jobTask.getName());
		
		Thread.sleep(5000);
		
		System.out.println("Job " + jobTask.getId() + " finished.");
		jobTask.setStatus("COMPLETED");
		jobService.saveStatus(jobTask);
	}
}
