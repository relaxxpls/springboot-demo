FROM eclipse-temurin:17-jdk-noble

RUN apt-get update && apt-get -y upgrade
RUN apt-get install -y inotify-tools dos2unix

WORKDIR /app

COPY .mvn/ ./.mvn/
COPY mvnw pom.xml run.sh ./

RUN chmod +x mvnw run.sh
RUN ./mvnw dependency:go-offline -DskipTests

COPY src ./src

CMD ["./run.sh"]
