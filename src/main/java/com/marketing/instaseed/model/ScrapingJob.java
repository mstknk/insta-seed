package com.marketing.instaseed.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class ScrapingJob {

    private String id;
    private String tag;
    private JobStatus status;
    private Integer profilesFound;
    private Integer profilesScraped;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static ScrapingJob create(String tag) {
        return ScrapingJob.builder()
                .id(UUID.randomUUID().toString())
                .tag(tag)
                .status(JobStatus.RUNNING)
                .profilesFound(0)
                .profilesScraped(0)
                .startedAt(LocalDateTime.now())
                .build();
    }

    public enum JobStatus {
        PENDING,
        RUNNING,
        COMPLETED,
        FAILED,
        CANCELLED
    }
}
