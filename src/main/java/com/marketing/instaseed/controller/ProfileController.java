package com.marketing.instaseed.controller;

import com.marketing.instaseed.dto.ProfileResponse;
import com.marketing.instaseed.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Slf4j
public class ProfileController {

    private final ProfileService profileService;

    /**
     * Get all profiles with pagination
     *
     * @param page    page number (0-indexed)
     * @param size    page size
     * @param sortBy  field to sort by
     * @param sortDir sort direction (asc/desc)
     * @return paginated profiles
     */
    @GetMapping
    public ResponseEntity<Page<ProfileResponse>> getAllProfiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scrapedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(profileService.getAllProfiles(page, size, sortBy, sortDir));
    }

    /**
     * Get profile by ID
     *
     * @param id profile ID
     * @return profile details
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> getProfileById(@PathVariable Long id) {
        return profileService.getProfileById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get profile by username
     *
     * @param username Instagram username
     * @return profile details
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<ProfileResponse> getProfileByUsername(@PathVariable String username) {
        return profileService.getProfileByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get profiles by tag
     *
     * @param tag  source tag
     * @param page page number
     * @param size page size
     * @return paginated profiles for the tag
     */
    @GetMapping("/tag/{tag}")
    public ResponseEntity<Page<ProfileResponse>> getProfilesByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(profileService.getProfilesByTag(tag, page, size));
    }

    /**
     * Get business profiles only
     *
     * @param page page number
     * @param size page size
     * @return paginated business profiles
     */
    @GetMapping("/business")
    public ResponseEntity<Page<ProfileResponse>> getBusinessProfiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(profileService.getBusinessProfiles(page, size));
    }

    /**
     * Get profiles by account type
     *
     * @param type account type (PERSONAL, BUSINESS, CREATOR)
     * @param page page number
     * @param size page size
     * @return paginated profiles
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<Page<ProfileResponse>> getProfilesByAccountType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(profileService.getProfilesByAccountType(type, page, size));
    }

    /**
     * Get business accounts by tag
     *
     * @param tag source tag
     * @return list of business accounts
     */
    @GetMapping("/business/tag/{tag}")
    public ResponseEntity<List<ProfileResponse>> getBusinessAccountsByTag(@PathVariable String tag) {
        return ResponseEntity.ok(profileService.getBusinessAccountsByTag(tag));
    }

    /**
     * Get profiles by follower range
     *
     * @param minFollowers minimum followers
     * @param maxFollowers maximum followers
     * @return list of profiles
     */
    @GetMapping("/followers")
    public ResponseEntity<List<ProfileResponse>> getProfilesByFollowerRange(
            @RequestParam Integer minFollowers,
            @RequestParam Integer maxFollowers) {
        return ResponseEntity.ok(profileService.getProfilesByFollowerRange(minFollowers, maxFollowers));
    }

    /**
     * Get business accounts with email
     *
     * @return list of business accounts with email
     */
    @GetMapping("/business/with-email")
    public ResponseEntity<List<ProfileResponse>> getBusinessAccountsWithEmail() {
        return ResponseEntity.ok(profileService.getBusinessAccountsWithEmail());
    }

    /**
     * Get all available tags
     *
     * @return list of tags
     */
    @GetMapping("/tags")
    public ResponseEntity<List<String>> getAllTags() {
        return ResponseEntity.ok(profileService.getAllTags());
    }

    /**
     * Get statistics
     *
     * @return statistics about scraped profiles
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        return ResponseEntity.ok(profileService.getStatistics());
    }

    /**
     * Delete profile by ID
     *
     * @param id profile ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        profileService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Delete all profiles for a tag
     *
     * @param tag source tag
     * @return no content
     */
    @DeleteMapping("/tag/{tag}")
    public ResponseEntity<Void> deleteProfilesByTag(@PathVariable String tag) {
        profileService.deleteProfilesByTag(tag);
        return ResponseEntity.noContent().build();
    }

    /**
     * Export profiles to CSV
     *
     * @param tag optional tag to filter by
     * @return CSV file
     */
    @GetMapping("/export/csv")
    public ResponseEntity<String> exportToCsv(@RequestParam(required = false) String tag) {
        String csv = profileService.exportToCsv(tag);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        String filename = tag != null ? "instagram_profiles_" + tag + ".csv" : "instagram_profiles.csv";
        headers.setContentDispositionFormData("attachment", filename);

        return ResponseEntity.ok()
                .headers(headers)
                .body(csv);
    }
}
