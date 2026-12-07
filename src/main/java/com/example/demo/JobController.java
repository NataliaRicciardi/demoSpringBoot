package com.example.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController {
	
	private final Map<Integer, Job> jobs = new ConcurrentHashMap<Integer, Job>(Map.of(
			1, new Job(1, "Process customer records", "QUEUED"),
			2, new Job(2, "Generate report", "QUEUED"),
			3, new Job(3, "Send email notifications", "QUEUED")
		));
	private final AtomicInteger nextJobId = new AtomicInteger(4);
	private final JobProcessor processor;
	private final ExecutorService threadpool;
	
	public JobController(ExecutorService jobExecutor, JobProcessor processor) {
		this.threadpool = jobExecutor;
		this.processor = processor;
	}
	
	@GetMapping("/api/jobs")
	public Map<Integer, Job> getJobs() {
		return jobs;
	}
	
	@PostMapping("/api/jobs")
	public Job postJobs(@RequestBody JobRequest request) {
		
		int nextId = nextJobId.getAndIncrement();
		
		Job job = new Job(nextId, request.getName(), "QUEUED");
		
		jobs.put(nextId, job);
		
		try {
			threadpool.submit(() -> {
				try {
					processor.processJob(job);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					job.setStatus("FAILED");
				    System.out.println("Job processing was interrupted.");
				} catch (Exception e) {
					job.setStatus("FAILED");
					System.out.println(e);
				}
			});
		} catch (RejectedExecutionException e) {
			job.setStatus("REJECTED");
			System.out.println("Job could not be submitted. Processor busy!");
		}
		
		
		return job;
	}
	
	@GetMapping("/api/jobs/{id}")
	public ResponseEntity<Job> getSingle(@PathVariable int id) {
		Job job = jobs.get(id);
		if (job == null) {
			return ResponseEntity.notFound().build();
		}
		
		return ResponseEntity.ok(job);
	}
}
