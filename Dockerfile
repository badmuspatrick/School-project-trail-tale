# Step 1: build the app
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# Step 2: run the app and MariaDB together
FROM eclipse-temurin:25-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends mariadb-server \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /app/build/libs/trailtales-0.0.1-SNAPSHOT.jar app.jar
COPY render-start.sh .
CMD ["bash", "render-start.sh"]
