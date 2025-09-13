# Bookstore API Automation (RestAssured + TestNG)

This project contains API tests for the FakeRestAPI demo service: https://fakerestapi.azurewebsites.net/

Tech stack:
- Java 21
- Maven
- TestNG
- RestAssured
- AssertJ
- Lombok
- Docker
- Jenkins declarative pipeline

## Project layout
- src/test/java
  - apis: API client classes (BooksApi, AuthorsApi)
  - models: POJOs (Book, Author)
  - utils: helpers (ApiClient, ConfigUtil)
  - tests: TestNG test classes
- src/test/resources
  - config.properties (default baseUrl)
  - testng.xml
- Dockerfile
- Jenkinsfile

## Configuration
Base URL is read in the following priority:
1. Environment variable BASE_URL
2. JVM system property -DbaseUrl=...
3. src/test/resources/config.properties (baseUrl)

Default is https://fakerestapi.azurewebsites.net

## Run locally
```
mvn -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml test
```
Override base URL:
```
mvn -DbaseUrl=https://fakerestapi.azurewebsites.net -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml test
```

Parallel execution:
- Tests are configured to run in parallel per method with 8 threads via TestNG suite (parallel="methods" thread-count="8").
- You can override threading from the command line if needed by supplying a different suite file or using -Ddataproviderthreadcount.

## Logging
- Requests and responses are logged with full details by Rest Assured filters (RequestLoggingFilter/ResponseLoggingFilter).
- SLF4J is configured with slf4j-simple in test scope.

## Run in Docker
This project uses a multi-stage Docker build to keep images efficient and rebuilds fast for
caching, smaller image size and separations of concerns.

Build image:
```
docker build -t bookstore-tests .
```
Run tests (with default base URL):
```
docker run --rm \
  -e BASE_URL=https://fakerestapi.azurewebsites.net \
  bookstore-tests
```

## CI (Jenkins)
A Jenkins declarative pipeline is provided in Jenkinsfile at the project root.

Pipeline overview:
- Builds the Docker image using the included Dockerfile.
- Runs tests inside the container.

Recommended Jenkins job setup:
- Create a Multibranch Pipeline or Pipeline job pointing to this repo.
- Ensure the Jenkins agent has Docker available.
- Configure optional parameters:
  - BASE_URL (default: https://fakerestapi.azurewebsites.net)
- After a run, review console output for request/response logs.

## Suggested improvements (no boundaries for perfection)
- Edge cases like large numbers, long strings, invalid dates and values...
- Add more detailed reporting if needed(allure, cucumeber).
- Add Epics, Features, Scenarios, Tags.
- Create Factory to create objects with good data using DataFaker
- Setup and clean data for each test once demo site will support this.
- Add wiremock to mock endpoints if they are not available.
- Setup checkstyle/sonar.
