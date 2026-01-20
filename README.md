# InstaSeed - Instagram Tag Scraper for Marketing

A Spring Boot application that uses Selenium to scrape Instagram profiles by hashtags for marketing strategy purposes.

## Features

- **Hashtag-based scraping**: Search and collect profiles from specific hashtags like `#eticaret`, `#butik`, etc.
- **Business account detection**: Identify and filter business accounts
- **Profile information extraction**: Collect usernames, bios, follower counts, contact info
- **REST API**: Full API for managing scraping jobs and accessing data
- **CSV Export**: Export collected profiles to CSV for further analysis
- **Async processing**: Run multiple scraping jobs concurrently
- **Database storage**: Persist all scraped data with H2 (dev) or PostgreSQL (prod)

## Tech Stack

- Java 17
- Spring Boot 3.2.x
- Selenium WebDriver
- H2 Database (development)
- PostgreSQL (production)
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

1. Build and run with Docker Compose:
```bash
docker-compose up -d
```

This will start the application with PostgreSQL database.

## API Endpoints

### Scraping Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/scraper/start` | Start scraping for multiple tags |
| POST | `/api/scraper/tag/{tag}` | Start scraping for a single tag |
| GET | `/api/scraper/jobs` | Get all scraping jobs |
| GET | `/api/scraper/jobs/{id}` | Get job by ID |
| GET | `/api/scraper/jobs/running` | Get running jobs |
| POST | `/api/scraper/jobs/{id}/cancel` | Cancel a job |

### Profile Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/profiles` | Get all profiles (paginated) |
| GET | `/api/profiles/{id}` | Get profile by ID |
| GET | `/api/profiles/username/{username}` | Get profile by username |
| GET | `/api/profiles/tag/{tag}` | Get profiles by source tag |
| GET | `/api/profiles/business` | Get business profiles only |
| GET | `/api/profiles/type/{type}` | Get profiles by type |
| GET | `/api/profiles/business/tag/{tag}` | Get business accounts by tag |
| GET | `/api/profiles/followers` | Get profiles by follower range |
| GET | `/api/profiles/business/with-email` | Get business accounts with email |
| GET | `/api/profiles/tags` | Get all scraped tags |
| GET | `/api/profiles/stats` | Get statistics |
| DELETE | `/api/profiles/{id}` | Delete profile |
| DELETE | `/api/profiles/tag/{tag}` | Delete all profiles for a tag |
| GET | `/api/profiles/export/csv` | Export profiles to CSV |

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

### Get Business Profiles

```bash
curl http://localhost:8080/api/profiles/business?page=0&size=20
```

### Export to CSV

```bash
curl -o profiles.csv "http://localhost:8080/api/profiles/export/csv?tag=eticaret"
```

### Get Statistics

```bash
curl http://localhost:8080/api/profiles/stats
```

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

## Database

### Development (H2)
- Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/instaseed`
- Username: `sa`
- Password: (empty)

### Production (PostgreSQL)
Set environment variables:
- `DB_HOST`: Database host
- `DB_PORT`: Database port
- `DB_NAME`: Database name
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password

## Project Structure

```
insta-seed/
├── src/main/java/com/marketing/instaseed/
│   ├── InstaSeedApplication.java       # Main application
│   ├── config/
│   │   ├── AsyncConfig.java            # Async configuration
│   │   └── SeleniumConfig.java         # Selenium WebDriver config
│   ├── controller/
│   │   ├── ProfileController.java      # Profile REST endpoints
│   │   └── ScraperController.java      # Scraper REST endpoints
│   ├── dto/
│   │   ├── JobResponse.java            # Job response DTO
│   │   ├── ProfileResponse.java        # Profile response DTO
│   │   └── ScrapeRequest.java          # Scrape request DTO
│   ├── entity/
│   │   ├── InstagramProfile.java       # Profile entity
│   │   └── ScrapingJob.java            # Scraping job entity
│   ├── repository/
│   │   ├── InstagramProfileRepository.java
│   │   └── ScrapingJobRepository.java
│   └── service/
│       ├── InstagramScraperService.java # Main scraping logic
│       └── ProfileService.java          # Profile management
├── src/main/resources/
│   └── application.yml                  # Configuration
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Important Notes

- **Rate Limiting**: Instagram has strict rate limiting. Use appropriate delays between requests.
- **Login Required**: Some features may require login for full access.
- **Terms of Service**: Ensure compliance with Instagram's Terms of Service.
- **Headless Mode**: Recommended for production to save resources.

## License

This project is for educational and marketing research purposes.
