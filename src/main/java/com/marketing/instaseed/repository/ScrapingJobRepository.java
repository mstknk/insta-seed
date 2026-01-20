package com.marketing.instaseed.repository;

import com.marketing.instaseed.entity.ScrapingJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScrapingJobRepository extends JpaRepository<ScrapingJob, Long> {

    List<ScrapingJob> findByStatus(ScrapingJob.JobStatus status);

    List<ScrapingJob> findByTag(String tag);

    List<ScrapingJob> findByStatusIn(List<ScrapingJob.JobStatus> statuses);

    List<ScrapingJob> findAllByOrderByStartedAtDesc();
}
