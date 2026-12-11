package com.example.demo;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController {
	
	private final JobService jobService;
	private final JobProcessor processor;
	private final ExecutorService threadpool;
	private static final Logger log = LoggerFactory.getLogger(JobController.class);
	
	public JobController(ExecutorService jobExecutor, JobProcessor processor, JobService service) {
		this.threadpool = jobExecutor;
		this.processor = processor;
		this.jobService = service;
	}
	
	@GetMapping("/api/jobs")
	public List<Job> getJobs() {
		return jobService.allJobs();
	}
	
	@PostMapping("/api/jobs")
	public Job postJobs(@RequestBody JobRequest request) {
		
		Job job = jobService.createJob(request.getName());
		
		try {
			threadpool.submit(() -> {
				try {
					processor.processJob(job);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					job.setStatus("FAILED");
					jobService.saveStatus(job);
					
				    log.warn("Job processing was interrupted.");
				} catch (Exception e) {
					job.setStatus("FAILED");
					jobService.saveStatus(job);
					
					log.warn(e.getMessage());
				}
			});
		} catch (RejectedExecutionException e) {
			job.setStatus("REJECTED");
			jobService.saveStatus(job);
			log.warn("Job could not be submitted. Processor busy!");
		}
		
		
		return job;
	}
	
	@GetMapping("/api/jobs/{id}")
	public ResponseEntity<Job> getSingle(@PathVariable Long id) {
		Optional<Job> job = jobService.findJobById(id);
		if (job.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		
		return ResponseEntity.ok(job.get());
	}
}
