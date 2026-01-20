package com.marketing.instaseed.service;

import com.marketing.instaseed.dto.ProfileResponse;
import com.marketing.instaseed.entity.InstagramProfile;
import com.marketing.instaseed.repository.InstagramProfileRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

    private final InstagramProfileRepository profileRepository;

    public Page<ProfileResponse> getAllProfiles(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return profileRepository.findAll(pageable).map(ProfileResponse::fromEntity);
    }

    public Optional<ProfileResponse> getProfileById(Long id) {
        return profileRepository.findById(id).map(ProfileResponse::fromEntity);
    }

    public Optional<ProfileResponse> getProfileByUsername(String username) {
        return profileRepository.findByUsername(username).map(ProfileResponse::fromEntity);
    }

    public Page<ProfileResponse> getProfilesByTag(String tag, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("scrapedAt").descending());
        return profileRepository.findBySourceTag(tag, pageable).map(ProfileResponse::fromEntity);
    }

    public Page<ProfileResponse> getBusinessProfiles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("followersCount").descending());
        return profileRepository.findByIsBusinessAccountTrue(pageable).map(ProfileResponse::fromEntity);
    }

    public Page<ProfileResponse> getProfilesByAccountType(String type, int page, int size) {
        InstagramProfile.AccountType accountType = InstagramProfile.AccountType.valueOf(type.toUpperCase());
        Pageable pageable = PageRequest.of(page, size, Sort.by("followersCount").descending());
        return profileRepository.findByAccountType(accountType, pageable).map(ProfileResponse::fromEntity);
    }

    public List<ProfileResponse> getBusinessAccountsByTag(String tag) {
        return profileRepository.findBusinessAccountsByTag(tag)
                .stream()
                .map(ProfileResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ProfileResponse> getProfilesByFollowerRange(Integer minFollowers, Integer maxFollowers) {
        return profileRepository.findByFollowerRange(minFollowers, maxFollowers)
                .stream()
                .map(ProfileResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<ProfileResponse> getBusinessAccountsWithEmail() {
        return profileRepository.findBusinessAccountsWithEmail()
                .stream()
                .map(ProfileResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<String> getAllTags() {
        return profileRepository.findAllTags();
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProfiles", profileRepository.count());
        stats.put("businessAccounts", profileRepository.countBusinessAccounts());
        stats.put("tags", profileRepository.findAllTags());

        Map<String, Long> profilesByTag = new HashMap<>();
        for (String tag : profileRepository.findAllTags()) {
            profilesByTag.put(tag, profileRepository.countByTag(tag));
        }
        stats.put("profilesByTag", profilesByTag);

        return stats;
    }

    public void deleteProfile(Long id) {
        profileRepository.deleteById(id);
    }

    public void deleteProfilesByTag(String tag) {
        List<InstagramProfile> profiles = profileRepository.findBySourceTag(tag);
        profileRepository.deleteAll(profiles);
    }

    public String exportToCsv(String tag) {
        List<InstagramProfile> profiles;
        if (tag != null && !tag.isEmpty()) {
            profiles = profileRepository.findBySourceTag(tag);
        } else {
            profiles = profileRepository.findAll();
        }

        StringWriter stringWriter = new StringWriter();
        try (CSVWriter csvWriter = new CSVWriter(stringWriter)) {
            // Write header
            String[] header = {
                    "Username", "Full Name", "Bio", "Profile URL", "External URL",
                    "Followers", "Following", "Posts", "Account Type", "Is Verified",
                    "Is Business", "Business Category", "Contact Email", "Contact Phone",
                    "Business Address", "Source Tag", "Scraped At"
            };
            csvWriter.writeNext(header);

            // Write data
            for (InstagramProfile profile : profiles) {
                String[] row = {
                        profile.getUsername(),
                        profile.getFullName(),
                        profile.getBio(),
                        "https://instagram.com/" + profile.getUsername(),
                        profile.getExternalUrl(),
                        profile.getFollowersCount() != null ? profile.getFollowersCount().toString() : "",
                        profile.getFollowingCount() != null ? profile.getFollowingCount().toString() : "",
                        profile.getPostsCount() != null ? profile.getPostsCount().toString() : "",
                        profile.getAccountType() != null ? profile.getAccountType().name() : "",
                        profile.getIsVerified() != null ? profile.getIsVerified().toString() : "",
                        profile.getIsBusinessAccount() != null ? profile.getIsBusinessAccount().toString() : "",
                        profile.getBusinessCategory(),
                        profile.getContactEmail(),
                        profile.getContactPhone(),
                        profile.getBusinessAddress(),
                        profile.getSourceTag(),
                        profile.getScrapedAt() != null ? profile.getScrapedAt().toString() : ""
                };
                csvWriter.writeNext(row);
            }
        } catch (Exception e) {
            log.error("Error exporting to CSV: {}", e.getMessage());
            throw new RuntimeException("Failed to export CSV", e);
        }

        return stringWriter.toString();
    }
}
