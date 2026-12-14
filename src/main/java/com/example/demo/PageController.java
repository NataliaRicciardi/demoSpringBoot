package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PageController {
	
	private final JobService jobService;
	
	public PageController(JobService service) {
		this.jobService = service;
	}
	
	@GetMapping("/")
	public String indexPage(Model model) {
		model.addAttribute("jobs", jobService.allJobs());
		model.addAttribute("pageTitle", "Job Progress");
		return "index";
	}
	
	@PostMapping("/")
	public String submitJob(@RequestParam String jobName, RedirectAttributes redirectAttributes) {
		
		if (jobName != null && !jobName.isBlank()) {
			jobService.createAndSubmitJob(jobName);
			
			redirectAttributes.addFlashAttribute("importantMessage", "Job added successfully!");
			return "redirect:/";
		}
		
		
		redirectAttributes.addFlashAttribute("importantMessage", "No job title given!");
		return "redirect:/";
		
	}
}
