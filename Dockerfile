# Eclipse Temurin JDK 21 for Maven build and run
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q -e -DskipTests=true dependency:go-offline
COPY . .
RUN mvn -B -q -DskipTests=true package

FROM maven:3.9.6-eclipse-temurin-21
ENV BASE_URL="https://fakerestapi.azurewebsites.net"
WORKDIR /app
COPY --from=build /app /app
CMD ["bash", "-lc", "mvn -q -DbaseUrl=$BASE_URL -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml verify"]
