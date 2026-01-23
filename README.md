# InstaSeed - Instagram Tag Scraper for Marketing

A Spring Boot application that uses Selenium to scrape Instagram profiles by hashtags for marketing strategy purposes. All scraped data is logged to the console/file for later analysis.

## Features

- **Hashtag-based scraping**: Search and collect profiles from specific hashtags like `#eticaret`, `#butik`, etc.
- **Business account detection**: Identify business and creator accounts
- **Profile information extraction**: Collect usernames, bios, follower counts, contact info
- **REST API**: API for triggering scraping jobs
- **Async processing**: Run multiple scraping jobs concurrently
- **Log output**: All scraped profiles are written to logs

## Tech Stack

- Java 17
- Spring Boot 3.2.x
- Selenium WebDriver
- Maven

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Chrome browser (for Selenium)

### Running Locally

1. Clone the repository:
```bash
git clone <repository-url>
cd insta-seed
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

### Using Docker

```bash
docker-compose up -d
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/scraper/start` | Start scraping for multiple tags |
| POST | `/api/scraper/tag/{tag}` | Start scraping for a single tag |
| GET | `/api/scraper/jobs` | Get all scraping jobs |
| GET | `/api/scraper/jobs/{id}` | Get job by ID |
| GET | `/api/scraper/jobs/running` | Get running jobs |
| GET | `/api/scraper/health` | Health check |

## Usage Examples

### Start Scraping Multiple Tags

```bash
curl -X POST http://localhost:8080/api/scraper/start \
  -H "Content-Type: application/json" \
  -d '{
    "tags": ["eticaret", "butik", "onlinesatis"],
    "maxProfilesPerTag": 50,
    "onlyBusinessAccounts": false
  }'
```

### Start Scraping Single Tag

```bash
curl -X POST "http://localhost:8080/api/scraper/tag/eticaret?maxProfiles=100&onlyBusiness=true"
```

### Check Job Status

```bash
curl http://localhost:8080/api/scraper/jobs
```

## Log Output

All scraped profiles are logged in the following format:

```
----------------------------------------
PROFILE #1
Username: @example_user
Full Name: Example User
Bio: This is the bio...
Followers: 10000
Following: 500
Posts: 150
Account Type: BUSINESS
Is Business: true
Is Verified: false
Business Category: Shopping & Retail
Contact Email: contact@example.com
External URL: https://example.com
Source Tag: #eticaret
Profile URL: https://instagram.com/example_user
----------------------------------------
```

Check logs at:
- Console output
- `logs/instaseed.log` file

## Configuration

Key configuration options in `application.yml`:

```yaml
# Selenium settings
selenium:
  browser: chrome          # Browser to use (chrome/firefox)
  headless: true          # Run in headless mode
  window-size: 1920,1080

# Scraper settings
scraper:
  delay:
    between-profiles: 3000  # Delay between profile scrapes (ms)
    scroll: 2000           # Delay between scrolls (ms)
  max-scroll-attempts: 15  # Max scroll attempts per hashtag page
```

## Project Structure

```
insta-seed/
├── src/main/java/com/marketing/instaseed/
│   ├── InstaSeedApplication.java       # Main application
│   ├── config/
│   │   ├── AsyncConfig.java            # Async configuration
│   │   └── SeleniumConfig.java         # Selenium WebDriver config
│   ├── controller/
│   │   └── ScraperController.java      # REST endpoints
│   ├── dto/
│   │   └── ScrapeRequest.java          # Request DTO
│   ├── model/
│   │   ├── InstagramProfile.java       # Profile model
│   │   └── ScrapingJob.java            # Job model
│   └── service/
│       └── InstagramScraperService.java # Main scraping logic
├── src/main/resources/
│   └── application.yml                  # Configuration
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Important Notes

- **Rate Limiting**: Instagram has strict rate limiting. Use appropriate delays between requests.
- **Login Required**: Some features may require login for full access to profile data.
- **Terms of Service**: Ensure compliance with Instagram's Terms of Service.
- **Headless Mode**: Recommended for production to save resources.
- **No Database**: Currently logs all data - database support can be added later.

## License

This project is for educational and marketing research purposes.
