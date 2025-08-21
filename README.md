# Securin Assignment – Recipe API (Java, Spring Boot)

This repository contains the implementation for **Recipe Data Collection and API Development**.

## ✅ Features
- Parse a provided **recipes JSON** and store in **MySQL** (with NaN → NULL handling)
- REST APIs
  - `GET /api/recipes` – **Pagination** + **Sort by rating DESC**
  - `GET /api/recipes/search` – Search by **title, cuisine, rating, total_time, calories**
- Calories filter works by querying **`nutrients` JSON** field (MySQL JSON_EXTRACT)
- Swagger UI enabled at `/swagger-ui.html`

## 🧱 Tech Stack
- Java 17, Spring Boot 3, Spring Web, Spring Data JPA
- MySQL 8 (JSON column)
- Jackson for JSON parsing

## 🛠️ Setup
1. Create DB:
   ```sql
   CREATE DATABASE securin_db;
   ```
2. Update DB credentials in `src/main/resources/application.properties`.
3. Put your actual `recipes.json` into `src/main/resources/` (a sample is included).
4. Run:
   ```bash
   mvn spring-boot:run
   ```
   App runs at `http://localhost:8080`.

> On first run, if `recipes` table is empty, the app will import `recipes.json` automatically.

## 🔌 APIs

### 1) Get All (Paginated + Sorted by Rating)
```
GET /api/recipes?page=1&limit=10
```
**Response:**
```json
{
  "page": 1,
  "limit": 10,
  "total": 50,
  "data": [ { /* Recipe */ } ]
}
```

### 2) Search
```
GET /api/recipes/search?calories=<=400&title=pie&rating=>=4.5
```
Supported filters:
- `title` (partial match, case-insensitive)
- `cuisine` (exact)
- `rating` (`<`, `<=`, `=`, `>=`, `>`)
- `total_time` (`<`, `<=`, `=`, `>=`, `>`)
- `calories` (`<`, `<=`, `=`, `>=`, `>`) – parsed from `nutrients.calories` JSON

## 📄 DB Schema
See `schema.sql` or let Hibernate auto-create.

```sql
CREATE TABLE recipes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  cuisine VARCHAR(255),
  title VARCHAR(255),
  rating FLOAT,
  prep_time INT,
  cook_time INT,
  total_time INT,
  description TEXT,
  nutrients JSON,
  serves VARCHAR(50)
);
```

## 🧪 Postman
Import the Postman collection in `postman/Securin.postman_collection.json`.

## 🖥️ Frontend (Nice to have)
You can optionally build a simple UI (React/Vue/Angular) to list, filter, and show details.
This repo focuses on the **backend** as per the core requirements.

## 📦 Submission
- Push this project to your Git repo OR zip and submit.
- Include README, schema.sql, and Postman collection.

---

**Author:** Your Name  
**Email:** your@email.com
