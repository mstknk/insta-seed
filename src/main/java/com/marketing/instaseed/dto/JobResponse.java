package com.marketing.instaseed.dto;

import com.marketing.instaseed.entity.ScrapingJob;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {

    private Long id;
    private String tag;
    private String status;
    private Integer profilesFound;
    private Integer profilesScraped;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static JobResponse fromEntity(ScrapingJob job) {
        return JobResponse.builder()
                .id(job.getId())
                .tag(job.getTag())
                .status(job.getStatus().name())
                .profilesFound(job.getProfilesFound())
                .profilesScraped(job.getProfilesScraped())
                .errorMessage(job.getErrorMessage())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }
}
