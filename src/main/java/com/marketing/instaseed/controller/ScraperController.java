package com.marketing.instaseed.controller;

import com.marketing.instaseed.dto.ScrapeRequest;
import com.marketing.instaseed.model.ScrapingJob;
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

    /**
     * Start scraping Instagram profiles by tags
     *
     * @param request contains tags to scrape and configuration options
     * @return acknowledgement message
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startScraping(@Valid @RequestBody ScrapeRequest request) {
        log.info("Starting scraping for tags: {}", request.getTags());

        for (String tag : request.getTags()) {
            scraperService.scrapeByTag(
                    tag.replace("#", "").trim(),
                    request.getMaxProfilesPerTag(),
                    request.getOnlyBusinessAccounts()
            );
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Scraping jobs started for " + request.getTags().size() + " tags");
        response.put("tags", request.getTags());
        response.put("maxProfilesPerTag", request.getMaxProfilesPerTag());
        response.put("onlyBusinessAccounts", request.getOnlyBusinessAccounts());
        response.put("note", "Check application logs for scraped profile data");

        return ResponseEntity.accepted().body(response);
    }

    /**
     * Start scraping for a single tag
     *
     * @param tag            the hashtag to scrape (without #)
     * @param maxProfiles    maximum number of profiles to scrape
     * @param onlyBusiness   only scrape business accounts
     * @return acknowledgement message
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
        response.put("note", "Check application logs for scraped profile data");

        return ResponseEntity.accepted().body(response);
    }

    /**
     * Get all scraping jobs (in-memory)
     *
     * @return list of all jobs
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<ScrapingJob>> getAllJobs() {
        List<ScrapingJob> jobs = scraperService.getActiveJobs().values()
                .stream()
                .sorted((a, b) -> b.getStartedAt().compareTo(a.getStartedAt()))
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
    public ResponseEntity<ScrapingJob> getJob(@PathVariable String id) {
        return scraperService.getJob(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get running jobs
     *
     * @return list of running jobs
     */
    @GetMapping("/jobs/running")
    public ResponseEntity<List<ScrapingJob>> getRunningJobs() {
        List<ScrapingJob> jobs = scraperService.getActiveJobs().values()
                .stream()
                .filter(job -> job.getStatus() == ScrapingJob.JobStatus.RUNNING)
                .collect(Collectors.toList());
        return ResponseEntity.ok(jobs);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("activeJobs", scraperService.getActiveJobs().size());
        return ResponseEntity.ok(health);
    }
}
