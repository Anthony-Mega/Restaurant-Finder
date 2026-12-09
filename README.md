# Restaurant-Finder
# Restaurant Finder Web Application for Java Course
# Local Restaurant Finder (Spring Boot + Gemini AI + Cloud Datastore)

A full-stack Java web application that uses **Google Gemini AI** (via Spring AI) to recommend local restaurants based on city/neighborhood, cuisine type, and price range, and persists user favorites in **Google Cloud Datastore**.

---

## Tech Stack & Architecture

* **Language & Runtime:** Java 21
* **Backend Framework:** Spring Boot 4.1 (`spring-boot-starter-web`)
* **AI Integration:** Spring AI (`spring-ai-starter-model-google-genai`) with `gemini-2.5-flash`
* **Database:** Google Cloud Datastore (`google-cloud-datastore` native Java SDK)
* **Frontend:** Vanilla HTML5, CSS3, and Fetch API (`index.html` & `favorites.html`)

### Project Structure

```text
src/main/
├── java/com/example/restaurantfinder/
│   ├── RestaurantFinderApplication.java       # Main Spring Boot entry point
│   ├── controller/
│   │   └── RestaurantController.java          # REST API endpoints (/api/restaurants/*)
│   ├── model/
│   │   ├── SearchRequest.java                 # DTO for location, cuisine, and price queries
│   │   └── SavedRestaurant.java               # Data model for Cloud Datastore entities
│   └── service/
│       └── RestaurantService.java             # Gemini ChatClient & Datastore CRUD logic
└── resources/
    ├── application.properties                 # GCP Project ID & Gemini API configuration
    └── static/
        ├── index.html                         # AI Restaurant Search web UI
        └── favorites.html                     # Saved Favorites web UI
```

---

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/restaurants/search` | Sends `location`, `cuisine`, and `priceRange` to Gemini and returns 5 local restaurant recommendations. |
| `POST` | `/api/restaurants/favorites` | Saves a `SavedRestaurant` entity (`name`, `cuisine`, `priceRange`, `notes`) to Google Cloud Datastore. |
| `GET` | `/api/restaurants/favorites` | Retrieves all saved favorite restaurants from Google Cloud Datastore. |

---

## Prerequisites

1. **Java 21** and **Apache Maven** installed (pre-installed in Google Cloud Shell).
2. A **Google Cloud Project** (e.g., `java-final-project-513800`) with the following APIs enabled:
   * `https://googleapis.com` (Gemini API)
   * `https://googleapis.com` (Cloud Datastore API)
3. A **Cloud Datastore database** initialized in `datastore-mode`.
4. A **Gemini API Key** from [Google AI Studio](https://google.com).

---

## Setup & Local Execution (Google Cloud Shell)

### 1. Enable Google Cloud APIs & Datastore
```bash
gcloud config set project YOUR_PROJECT_ID

# Enable Gemini and Cloud Datastore APIs
gcloud services enable https://googleapis.com https://googleapis.com

# Create the default Datastore database (if not already created)
gcloud firestore databases create --location=nam5 --type=datastore-mode
```

### 2. Configure `application.properties`
Update `src/main/resources/application.properties` with your GCP Project ID and Gemini API key:

```properties
spring.application.name=restaurant-finder

# Google Cloud Project ID (for Cloud Datastore)
spring.cloud.gcp.project-id=YOUR_PROJECT_ID

# Spring AI Google GenAI (Gemini API Key mode)
spring.ai.google.genai.api-key=YOUR_GEMINI_API_KEY
spring.ai.google.genai.chat.options.model=gemini-2.5-flash
spring.ai.google.genai.chat.options.temperature=0.7

# Disable GCP client-side metrics/OpenTelemetry exporters
management.metrics.export.stackdriver.enabled=false
management.otlp.metrics.export.enabled=false
```

### 3. Authenticate Datastore Credentials (Cloud Shell)
If running inside Cloud Shell, point `GOOGLE_APPLICATION_CREDENTIALS` to a service account key with the `roles/datastore.user` role:

```bash
export GOOGLE_APPLICATION_CREDENTIALS=~/sa-key.json
```

### 4. Run the Application
```bash
mvn clean spring-boot:run
```

Once the terminal displays `Started RestaurantFinderApplication`, open **Web Preview → Preview on port 8080** (or visit `http://localhost:8080`):
* **Search Restaurants:** `http://localhost:8080/`
* **Saved Favorites:** `http://localhost:8080/favorites.html`

---

## Security & Git Best Practices

* **Do not commit secrets:** Never push `sa-key.json` or a live `spring.ai.google.genai.api-key` to a public GitHub repository.
* Use environment variables (`SPRING_AI_GOOGLE_GENAI_API_KEY`) or add `src/main/resources/application.properties` to `.gitignore` before pushing your code.
