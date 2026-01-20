package com.marketing.instaseed.controller;

import com.marketing.instaseed.dto.JobResponse;
import com.marketing.instaseed.dto.ScrapeRequest;
import com.marketing.instaseed.entity.ScrapingJob;
import com.marketing.instaseed.repository.ScrapingJobRepository;
import com.marketing.instaseed.service.InstagramScraperService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scraper")
@RequiredArgsConstructor
@Slf4j
public class ScraperController {

    private final InstagramScraperService scraperService;
    private final ScrapingJobRepository jobRepository;

    /**
     * Start scraping Instagram profiles by tags
     *
     * @param request contains tags to scrape and configuration options
     * @return list of created job IDs
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startScraping(@Valid @RequestBody ScrapeRequest request) {
        log.info("Starting scraping for tags: {}", request.getTags());

        List<Long> jobIds = request.getTags().stream()
                .map(tag -> {
                    scraperService.scrapeByTag(
                            tag.replace("#", "").trim(),
                            request.getMaxProfilesPerTag(),
                            request.getOnlyBusinessAccounts()
                    );
                    // Return placeholder for async job
                    return -1L;
                })
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Scraping jobs started for " + request.getTags().size() + " tags");
        response.put("tags", request.getTags());
        response.put("maxProfilesPerTag", request.getMaxProfilesPerTag());
        response.put("onlyBusinessAccounts", request.getOnlyBusinessAccounts());

        return ResponseEntity.accepted().body(response);
    }

    /**
     * Start scraping for a single tag
     *
     * @param tag            the hashtag to scrape (without #)
     * @param maxProfiles    maximum number of profiles to scrape
     * @param onlyBusiness   only scrape business accounts
     * @return job information
     */
    @PostMapping("/tag/{tag}")
    public ResponseEntity<Map<String, Object>> scrapeTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "50") int maxProfiles,
            @RequestParam(defaultValue = "false") boolean onlyBusiness) {

        log.info("Starting scraping for tag: #{}, maxProfiles: {}, onlyBusiness: {}", tag, maxProfiles, onlyBusiness);

        scraperService.scrapeByTag(tag, maxProfiles, onlyBusiness);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Scraping job started for tag #" + tag);
        response.put("tag", tag);
        response.put("maxProfiles", maxProfiles);
        response.put("onlyBusiness", onlyBusiness);

        return ResponseEntity.accepted().body(response);
    }

    /**
     * Get all scraping jobs
     *
     * @return list of all jobs
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        List<JobResponse> jobs = jobRepository.findAllByOrderByStartedAtDesc()
                .stream()
                .map(JobResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(jobs);
    }

    /**
     * Get job by ID
     *
     * @param id job ID
     * @return job details
     */
    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        return jobRepository.findById(id)
                .map(job -> ResponseEntity.ok(JobResponse.fromEntity(job)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get running jobs
     *
     * @return list of running jobs
     */
    @GetMapping("/jobs/running")
    public ResponseEntity<List<JobResponse>> getRunningJobs() {
        List<JobResponse> jobs = jobRepository.findByStatus(ScrapingJob.JobStatus.RUNNING)
                .stream()
                .map(JobResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(jobs);
    }

    /**
     * Cancel a running job
     *
     * @param id job ID to cancel
     * @return updated job
     */
    @PostMapping("/jobs/{id}/cancel")
    public ResponseEntity<JobResponse> cancelJob(@PathVariable Long id) {
        return jobRepository.findById(id)
                .map(job -> {
                    if (job.getStatus() == ScrapingJob.JobStatus.RUNNING ||
                            job.getStatus() == ScrapingJob.JobStatus.PENDING) {
                        job.setStatus(ScrapingJob.JobStatus.CANCELLED);
                        jobRepository.save(job);
                    }
                    return ResponseEntity.ok(JobResponse.fromEntity(job));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
