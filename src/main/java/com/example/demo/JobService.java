package com.example.demo;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class JobService {
	private final JobRepository jobRepository;
	private final ExecutorService threadpool;
	private final JobProcessor processor;
	private static final Logger log = LoggerFactory.getLogger(JobService.class);
	
	public JobService(JobRepository jobRepository, ExecutorService jobExecutor, JobProcessor processor) {
		this.threadpool = jobExecutor;
		this.processor = processor;
		this.jobRepository = jobRepository;
	}
	
	public Job createAndSubmitJob(String name) {
		Job newJob = new Job(name, "QUEUED");
		jobRepository.save(newJob);
		
		try {
			threadpool.submit(() -> {
				try {
					processor.processJob(newJob);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					newJob.setStatus("FAILED");
					saveStatus(newJob);
					
				    log.warn("Job processing was interrupted.");
				} catch (Exception e) {
					newJob.setStatus("FAILED");
					saveStatus(newJob);
					
					log.warn(e.getMessage());
				}
			});
		} catch (RejectedExecutionException e) {
			newJob.setStatus("REJECTED");
			saveStatus(newJob);
			log.warn("Job could not be submitted. Processor busy!");
		}
		
		return newJob;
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
