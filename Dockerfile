# Dependencies stage
FROM eclipse-temurin:17-jdk-noble AS deps

# Install system dependencies once
RUN apt-get update && apt-get -y upgrade && \
    apt-get install -y inotify-tools && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY .mvn/ ./.mvn/
COPY mvnw pom.xml ./

RUN ./mvnw dependency:go-offline -DskipTests

# Development stage
FROM deps AS dev

WORKDIR /app
COPY --from=deps /root/.m2/repository /root/.m2/repository
COPY . .

RUN chmod +x docker-entrypoint.sh

ENTRYPOINT ["./docker-entrypoint.sh"]
