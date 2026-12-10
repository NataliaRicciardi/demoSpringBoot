package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class JobService {
	private final JobRepository jobRepository;
	
	public JobService(JobRepository jobRepository) {
		this.jobRepository = jobRepository;
	}
	
	public Job createJob(String name) {
		Job newJob = new Job(name, "QUEUED");
		return jobRepository.save(newJob);
	}
	
	public Optional<Job> findJobById(Long id) {
		return jobRepository.findById(id);
	}
	
	public List<Job> allJobs() {
		return jobRepository.findAll();
	}
	
	public Job saveStatus(Job job) {
		return jobRepository.save(job);
	}
}
