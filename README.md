# Mongo Spring Spark Template

This project is a template that integrates MongoDB, Spring Boot, and Apache Spark to process and manage book data.

## 📋 Project Structure

The project is divided into two main modules:

### 🚀 backend-api

**Description:**
REST API developed with Spring Boot that provides endpoints to manage books stored in MongoDB.

**Technologies:**
- Spring Boot 3.3.4
- Spring Data MongoDB
- Java 17
- Lombok
- Bean validation (Hibernate Validator)

**Features:**
- **Full CRUD** for books (Create, Read, Update, Delete)
- **Data validation**: Books cannot have future years
- **Automatic normalization**: Titles and authors are normalized (trim, space collapse)
- **Unique indexes**: Prevents duplicates based on normalized title, normalized author, and year
- **Exception handling**: Global exception controller for consistent HTTP responses

**Available endpoints:**
- `GET /api/v1/books` - List all books
- `GET /api/v1/books/{id}` - Get a book by ID
- `POST /api/v1/books` - Create a new book
- `PUT /api/v1/books/{id}` - Update an existing book
- `DELETE /api/v1/books/{id}` - Delete a book

**Configuration:**
- Default port: `8080` (configurable with `PORT` environment variable)
- MongoDB database: `booksdb` (configurable with `SPRING_DATA_MONGODB_URI`)
- Active profile: `dev` (configurable with `SPRING_PROFILES_ACTIVE`)

### ⚡ spark-batch

**Description:**
Batch processing jobs with Apache Spark that read CSV files, process and transform book data, and write to MongoDB.

**Technologies:**
- Apache Spark 3.5.1
- MongoDB Spark Connector 10.3.0
- Java 17
- JUnit 5 for testing

**Features:**
- **CSV processing**: Reads CSV files with custom delimiters (semicolon)
- **Data normalization**: 
  - Space trimming
  - Multiple space collapse into one
  - Year conversion to integers
- **Smart filtering**:
  - Removes records with empty fields
  - Filters future years
  - Filters by author (e.g., only Shakespeare)
- **Deduplication**: Removes duplicates based on normalized keys (title, author, year)
- **MongoDB writing**: Saves processed data to MongoDB with normalized fields

**Available jobs:**
- `BatchDataframes`: Processing using Spark DataFrames (recommended)
- `BatchRDD`: Processing using Spark RDDs (alternative)

**Configuration:**
- Environment variables:
  - `MONGODB_URI`: MongoDB connection URI (default: `mongodb://localhost:27017`)
  - `MONGODB_DB`: Database name (default: `booksdb`)
  - `MONGODB_COLLECTION`: Collection name (default: `books`)
  - `CSV_PATH`: Path to CSV file to process

## 🛠️ VM Options Configuration for IntelliJ IDEA

Apache Spark 3.5.1 requires access to internal Java classes that are not available by default in Java 17 due to the module system. To run Spark tests from IntelliJ IDEA, you need to configure the following JVM options:

### Steps to configure in IntelliJ:

1. Go to **Run** → **Edit Configurations...**
2. Select your test configuration (or create a new one for `BatchDataframesPipelineTest` or other Spark tests)
3. In the **VM options** section, add the following options:

```
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.lang.invoke=ALL-UNNAMED
--add-opens java.base/java.lang.reflect=ALL-UNNAMED
--add-opens java.base/java.io=ALL-UNNAMED
--add-opens java.base/java.net=ALL-UNNAMED
--add-opens java.base/java.nio=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.util.concurrent=ALL-UNNAMED
--add-opens java.base/java.util.concurrent.atomic=ALL-UNNAMED
--add-opens java.base/sun.nio.ch=ALL-UNNAMED
--add-opens java.base/sun.nio.cs=ALL-UNNAMED
--add-opens java.base/sun.security.action=ALL-UNNAMED
--add-opens java.base/sun.util.calendar=ALL-UNNAMED
--add-opens java.base/java.util.concurrent.locks=ALL-UNNAMED
```

### Alternative: Run tests with Maven

If you prefer not to configure IntelliJ, you can run the tests directly with Maven from the terminal. The project is already configured with these options in the `pom.xml`:

```bash
cd spark-batch
mvn test
```

## 🐳 Docker

The project includes a `docker-compose.yml` that orchestrates three services:

1. **MongoDB**: MongoDB 7 database
2. **backend-api**: Spring Boot REST API
3. **spark-job**: Spark processing job

### Prerequisites

- Docker and Docker Compose installed
- `.env` file in the project root with the necessary environment variables

### Run with Docker Compose

```bash
docker-compose up --build
```

This will build the images and start all services.

## 📦 Project Build

### Build entire project

```bash
mvn clean install
```

### Build only backend-api

```bash
cd backend-api
mvn clean package
```

### Build only spark-batch

```bash
cd spark-batch
mvn clean package
```

## 🧪 Run Tests

### backend-api tests

```bash
cd backend-api
mvn test
```

### spark-batch tests

```bash
cd spark-batch
mvn test
```

**Note:** Spark tests require the JVM options mentioned above if run from IntelliJ. With Maven they work automatically.

## 📝 Environment Variables

Create a `.env` file in the project root with the following variables:

```env
# MongoDB
SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/booksdb
MONGODB_URI=mongodb://mongo:27017
MONGODB_DB=booksdb
MONGODB_COLLECTION=books

# Spring Boot
PORT=8080
SPRING_PROFILES_ACTIVE=dev

# Spark
CSV_PATH=/opt/app/data/books.csv
```

## 📚 Sample Data

The book dataset used in this project comes from:
https://www.kaggle.com/datasets/saurabhbagchi/books-dataset

Sample CSV files are located in `spark-batch/data/` and `spark-batch/src/test/resources/csv/`.

## 🔧 Development

### Module structure

```
mongo-spring-spark-template/
├── backend-api/          # REST API with Spring Boot
│   ├── src/
│   │   ├── main/        # Source code
│   │   └── test/        # Unit and integration tests
│   └── pom.xml
├── spark-batch/          # Spark processing jobs
│   ├── src/
│   │   ├── main/        # Job source code
│   │   └── test/        # Spark tests
│   ├── data/            # CSV data files
│   └── pom.xml
├── docker-compose.yml    # Service orchestration
└── pom.xml              # Parent POM
```

## 📄 License

This project is an example template for MongoDB, Spring Boot, and Apache Spark integration.
