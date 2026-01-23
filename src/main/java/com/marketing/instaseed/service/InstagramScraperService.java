package com.marketing.instaseed.service;

import com.marketing.instaseed.model.InstagramProfile;
import com.marketing.instaseed.model.ScrapingJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstagramScraperService {

    private final ObjectProvider<WebDriver> webDriverProvider;

    // In-memory storage for jobs (for tracking purposes)
    private final Map<String, ScrapingJob> activeJobs = new ConcurrentHashMap<>();

    @Value("${instagram.base-url:https://www.instagram.com}")
    private String instagramBaseUrl;

    @Value("${scraper.delay.between-profiles:3000}")
    private long delayBetweenProfiles;

    @Value("${scraper.delay.scroll:2000}")
    private long scrollDelay;

    @Value("${scraper.max-scroll-attempts:10}")
    private int maxScrollAttempts;

    private static final String HASHTAG_URL = "/explore/tags/%s/";
    private static final String PROFILE_URL = "/%s/";

    public Map<String, ScrapingJob> getActiveJobs() {
        return activeJobs;
    }

    public Optional<ScrapingJob> getJob(String jobId) {
        return Optional.ofNullable(activeJobs.get(jobId));
    }

    @Async("scraperExecutor")
    public CompletableFuture<ScrapingJob> scrapeByTag(String tag, int maxProfiles, boolean onlyBusiness) {
        ScrapingJob job = ScrapingJob.create(tag);
        activeJobs.put(job.getId(), job);

        log.info("========================================");
        log.info("SCRAPING JOB STARTED");
        log.info("Job ID: {}", job.getId());
        log.info("Tag: #{}", tag);
        log.info("Max Profiles: {}", maxProfiles);
        log.info("Only Business: {}", onlyBusiness);
        log.info("========================================");

        WebDriver driver = null;
        try {
            driver = webDriverProvider.getObject();

            // Navigate to hashtag page
            String hashtagUrl = instagramBaseUrl + String.format(HASHTAG_URL, tag);
            log.info("Navigating to: {}", hashtagUrl);
            driver.get(hashtagUrl);
            sleep(3000);

            // Collect profile usernames from posts
            Set<String> usernames = collectUsernamesFromHashtagPage(driver, maxProfiles);
            job.setProfilesFound(usernames.size());

            log.info("Found {} unique profiles for tag #{}", usernames.size(), tag);

            // Scrape each profile
            int scraped = 0;
            Set<String> processedUsernames = new HashSet<>();

            for (String username : usernames) {
                try {
                    if (processedUsernames.contains(username)) {
                        continue;
                    }

                    InstagramProfile profile = scrapeProfile(driver, username, tag);
                    if (profile != null) {
                        if (onlyBusiness && !Boolean.TRUE.equals(profile.getIsBusinessAccount())) {
                            log.debug("Skipping non-business account: {}", username);
                            continue;
                        }

                        // LOG THE PROFILE DATA
                        logProfile(profile, scraped + 1);

                        processedUsernames.add(username);
                        scraped++;
                        job.setProfilesScraped(scraped);
                    }

                    sleep(delayBetweenProfiles);
                } catch (Exception e) {
                    log.error("Error scraping profile {}: {}", username, e.getMessage());
                }
            }

            job.setStatus(ScrapingJob.JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());

            log.info("========================================");
            log.info("SCRAPING JOB COMPLETED");
            log.info("Job ID: {}", job.getId());
            log.info("Tag: #{}", tag);
            log.info("Profiles Found: {}", job.getProfilesFound());
            log.info("Profiles Scraped: {}", scraped);
            log.info("========================================");

        } catch (Exception e) {
            log.error("Error during scraping job for tag {}: {}", tag, e.getMessage(), e);
            job.setStatus(ScrapingJob.JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception e) {
                    log.warn("Error closing driver: {}", e.getMessage());
                }
            }
        }

        return CompletableFuture.completedFuture(job);
    }

    private void logProfile(InstagramProfile profile, int index) {
        log.info("----------------------------------------");
        log.info("PROFILE #{}", index);
        log.info("Username: @{}", profile.getUsername());
        log.info("Full Name: {}", profile.getFullName());
        log.info("Bio: {}", profile.getBio());
        log.info("Followers: {}", profile.getFollowersCount());
        log.info("Following: {}", profile.getFollowingCount());
        log.info("Posts: {}", profile.getPostsCount());
        log.info("Account Type: {}", profile.getAccountType());
        log.info("Is Business: {}", profile.getIsBusinessAccount());
        log.info("Is Verified: {}", profile.getIsVerified());
        log.info("Business Category: {}", profile.getBusinessCategory());
        log.info("Contact Email: {}", profile.getContactEmail());
        log.info("Contact Phone: {}", profile.getContactPhone());
        log.info("External URL: {}", profile.getExternalUrl());
        log.info("Source Tag: #{}", profile.getSourceTag());
        log.info("Profile URL: https://instagram.com/{}", profile.getUsername());
        log.info("----------------------------------------");
    }

    private Set<String> collectUsernamesFromHashtagPage(WebDriver driver, int maxProfiles) {
        Set<String> usernames = new LinkedHashSet<>();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            // Wait for posts to load
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("article")));

            int scrollAttempts = 0;
            int previousCount = 0;

            while (usernames.size() < maxProfiles && scrollAttempts < maxScrollAttempts) {
                // Find all links that look like profile links in the posts
                List<WebElement> postLinks = driver.findElements(By.cssSelector("article a[href^='/']"));

                for (WebElement link : postLinks) {
                    try {
                        String href = link.getAttribute("href");
                        if (href != null && isProfileLink(href)) {
                            String username = extractUsername(href);
                            if (username != null && !username.isEmpty()) {
                                usernames.add(username);
                            }
                        }
                    } catch (StaleElementReferenceException e) {
                        // Element became stale, skip it
                    }

                    if (usernames.size() >= maxProfiles) {
                        break;
                    }
                }

                // Check if we found new profiles
                if (usernames.size() == previousCount) {
                    scrollAttempts++;
                } else {
                    scrollAttempts = 0;
                    previousCount = usernames.size();
                }

                // Scroll down to load more
                ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 1000);");
                sleep(scrollDelay);
            }

        } catch (TimeoutException e) {
            log.warn("Timeout waiting for hashtag page to load");
        }

        return usernames;
    }

    private boolean isProfileLink(String href) {
        // Profile links are like /username/ but not /p/, /explore/, /reels/, etc.
        String[] excludedPaths = {"/p/", "/explore/", "/reels/", "/stories/", "/direct/", "/accounts/"};
        for (String excluded : excludedPaths) {
            if (href.contains(excluded)) {
                return false;
            }
        }
        return href.matches("https?://[^/]+/[^/]+/?") || href.matches("/[^/]+/?");
    }

    private String extractUsername(String href) {
        // Extract username from URL like /username/ or https://instagram.com/username/
        Pattern pattern = Pattern.compile("/([a-zA-Z0-9._]+)/?$");
        Matcher matcher = pattern.matcher(href);
        if (matcher.find()) {
            String username = matcher.group(1);
            // Filter out non-profile pages
            if (!username.equals("p") && !username.equals("explore") &&
                    !username.equals("reels") && !username.equals("stories") &&
                    !username.equals("direct") && !username.equals("accounts")) {
                return username;
            }
        }
        return null;
    }

    private InstagramProfile scrapeProfile(WebDriver driver, String username, String sourceTag) {
        try {
            String profileUrl = instagramBaseUrl + String.format(PROFILE_URL, username);
            driver.get(profileUrl);
            sleep(2000);

            InstagramProfile.InstagramProfileBuilder builder = InstagramProfile.builder()
                    .username(username)
                    .sourceTag(sourceTag)
                    .scrapedAt(LocalDateTime.now());

            // Try to extract profile info from meta tags and page content
            try {
                // Get page source for parsing
                String pageSource = driver.getPageSource();

                // Extract from meta tags
                extractFromMetaTags(driver, builder);

                // Try to extract stats (followers, following, posts)
                extractStats(driver, builder);

                // Check if it's a business account
                checkBusinessAccount(driver, pageSource, builder);

                // Extract bio and external URL
                extractBioAndLinks(driver, builder);

            } catch (Exception e) {
                log.debug("Error extracting some profile data for {}: {}", username, e.getMessage());
            }

            return builder.build();

        } catch (Exception e) {
            log.error("Error scraping profile {}: {}", username, e.getMessage());
            return null;
        }
    }

    private void extractFromMetaTags(WebDriver driver, InstagramProfile.InstagramProfileBuilder builder) {
        try {
            // Try to get description meta tag which often contains follower info
            List<WebElement> metaTags = driver.findElements(By.cssSelector("meta[property='og:description']"));
            if (!metaTags.isEmpty()) {
                String description = metaTags.get(0).getAttribute("content");
                if (description != null) {
                    parseMetaDescription(description, builder);
                }
            }

            // Get title for full name
            List<WebElement> titleTags = driver.findElements(By.cssSelector("meta[property='og:title']"));
            if (!titleTags.isEmpty()) {
                String title = titleTags.get(0).getAttribute("content");
                if (title != null && title.contains("@")) {
                    String fullName = title.split("@")[0].trim();
                    if (fullName.startsWith("(") && fullName.endsWith(")")) {
                        fullName = fullName.substring(1, fullName.length() - 1);
                    }
                    builder.fullName(fullName);
                }
            }

            // Get profile picture
            List<WebElement> imageTags = driver.findElements(By.cssSelector("meta[property='og:image']"));
            if (!imageTags.isEmpty()) {
                builder.profilePictureUrl(imageTags.get(0).getAttribute("content"));
            }

        } catch (Exception e) {
            log.debug("Error extracting meta tags: {}", e.getMessage());
        }
    }

    private void parseMetaDescription(String description, InstagramProfile.InstagramProfileBuilder builder) {
        // Parse strings like "1,234 Followers, 567 Following, 89 Posts - See Instagram photos..."
        try {
            Pattern followersPattern = Pattern.compile("([\\d,\\.]+[KMkm]?)\\s*Followers");
            Pattern followingPattern = Pattern.compile("([\\d,\\.]+[KMkm]?)\\s*Following");
            Pattern postsPattern = Pattern.compile("([\\d,\\.]+[KMkm]?)\\s*Posts");

            Matcher followersMatcher = followersPattern.matcher(description);
            if (followersMatcher.find()) {
                builder.followersCount(parseCount(followersMatcher.group(1)));
            }

            Matcher followingMatcher = followingPattern.matcher(description);
            if (followingMatcher.find()) {
                builder.followingCount(parseCount(followingMatcher.group(1)));
            }

            Matcher postsMatcher = postsPattern.matcher(description);
            if (postsMatcher.find()) {
                builder.postsCount(parseCount(postsMatcher.group(1)));
            }

        } catch (Exception e) {
            log.debug("Error parsing meta description: {}", e.getMessage());
        }
    }

    private Integer parseCount(String countStr) {
        if (countStr == null || countStr.isEmpty()) {
            return null;
        }
        try {
            countStr = countStr.replace(",", "").replace(".", "");
            if (countStr.toUpperCase().endsWith("K")) {
                return (int) (Double.parseDouble(countStr.substring(0, countStr.length() - 1)) * 1000);
            } else if (countStr.toUpperCase().endsWith("M")) {
                return (int) (Double.parseDouble(countStr.substring(0, countStr.length() - 1)) * 1000000);
            }
            return Integer.parseInt(countStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void extractStats(WebDriver driver, InstagramProfile.InstagramProfileBuilder builder) {
        try {
            // Try to find stats in the header section
            List<WebElement> statElements = driver.findElements(By.cssSelector("header section ul li"));
            for (WebElement stat : statElements) {
                String text = stat.getText().toLowerCase();
                if (text.contains("follower")) {
                    builder.followersCount(parseStatText(text));
                } else if (text.contains("following")) {
                    builder.followingCount(parseStatText(text));
                } else if (text.contains("post")) {
                    builder.postsCount(parseStatText(text));
                }
            }
        } catch (Exception e) {
            log.debug("Error extracting stats: {}", e.getMessage());
        }
    }

    private Integer parseStatText(String text) {
        Pattern pattern = Pattern.compile("([\\d,\\.]+[KMkm]?)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return parseCount(matcher.group(1));
        }
        return null;
    }

    private void checkBusinessAccount(WebDriver driver, String pageSource, InstagramProfile.InstagramProfileBuilder builder) {
        try {
            // Check for business indicators in page source
            boolean isBusiness = pageSource.contains("\"is_business_account\":true") ||
                    pageSource.contains("\"is_professional_account\":true");
            builder.isBusinessAccount(isBusiness);

            // Check for verified badge
            boolean isVerified = pageSource.contains("\"is_verified\":true");
            builder.isVerified(isVerified);

            // Try to determine account type
            if (pageSource.contains("\"is_business_account\":true")) {
                builder.accountType(InstagramProfile.AccountType.BUSINESS);
            } else if (pageSource.contains("\"is_professional_account\":true")) {
                builder.accountType(InstagramProfile.AccountType.CREATOR);
            } else {
                builder.accountType(InstagramProfile.AccountType.PERSONAL);
            }

            // Try to extract business category
            Pattern categoryPattern = Pattern.compile("\"category_name\":\"([^\"]+)\"");
            Matcher categoryMatcher = categoryPattern.matcher(pageSource);
            if (categoryMatcher.find()) {
                builder.businessCategory(categoryMatcher.group(1));
            }

            // Try to extract contact info
            Pattern emailPattern = Pattern.compile("\"business_email\":\"([^\"]+)\"");
            Matcher emailMatcher = emailPattern.matcher(pageSource);
            if (emailMatcher.find()) {
                builder.contactEmail(emailMatcher.group(1));
            }

            Pattern phonePattern = Pattern.compile("\"business_phone_number\":\"([^\"]+)\"");
            Matcher phoneMatcher = phonePattern.matcher(pageSource);
            if (phoneMatcher.find()) {
                builder.contactPhone(phoneMatcher.group(1));
            }

        } catch (Exception e) {
            log.debug("Error checking business account: {}", e.getMessage());
            builder.accountType(InstagramProfile.AccountType.UNKNOWN);
        }
    }

    private void extractBioAndLinks(WebDriver driver, InstagramProfile.InstagramProfileBuilder builder) {
        try {
            // Try to find bio section
            List<WebElement> bioElements = driver.findElements(By.cssSelector("header section div span"));
            for (WebElement element : bioElements) {
                String text = element.getText();
                if (text != null && text.length() > 10 && !text.matches("^[\\d,\\.\\s]+$")) {
                    builder.bio(text);
                    break;
                }
            }

            // Try to find external URL
            List<WebElement> linkElements = driver.findElements(By.cssSelector("header a[href*='l.instagram.com']"));
            if (!linkElements.isEmpty()) {
                builder.externalUrl(linkElements.get(0).getAttribute("href"));
            } else {
                // Try another selector for links
                linkElements = driver.findElements(By.cssSelector("header section a[target='_blank']"));
                if (!linkElements.isEmpty()) {
                    builder.externalUrl(linkElements.get(0).getAttribute("href"));
                }
            }

        } catch (Exception e) {
            log.debug("Error extracting bio and links: {}", e.getMessage());
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
