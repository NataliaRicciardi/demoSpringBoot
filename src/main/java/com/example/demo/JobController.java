package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController {
	
	private final JobService jobService;
	
	public JobController(JobService service) {
		this.jobService = service;
	}
	
	@GetMapping("/api/jobs")
	public List<Job> getJobs() {
		return jobService.allJobs();
	}
	
	@PostMapping("/api/jobs")
	public Job postJobs(@RequestBody JobRequest request) {
		
		Job job = jobService.createAndSubmitJob(request.getName());
		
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
