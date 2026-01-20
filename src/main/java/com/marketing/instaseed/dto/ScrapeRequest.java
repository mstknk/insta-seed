package com.marketing.instaseed.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScrapeRequest {

    @NotEmpty(message = "At least one tag is required")
    private List<String> tags;

    @Size(max = 100, message = "Maximum profiles per tag is 100")
    private Integer maxProfilesPerTag;

    private Boolean includePersonalAccounts;

    private Boolean onlyBusinessAccounts;

    public Integer getMaxProfilesPerTag() {
        return maxProfilesPerTag != null ? maxProfilesPerTag : 50;
    }

    public Boolean getIncludePersonalAccounts() {
        return includePersonalAccounts != null ? includePersonalAccounts : true;
    }

    public Boolean getOnlyBusinessAccounts() {
        return onlyBusinessAccounts != null ? onlyBusinessAccounts : false;
    }
}
