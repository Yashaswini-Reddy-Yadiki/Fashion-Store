# Stage 1: Build the application using Maven and Java 17
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests


# Stage 2: Run the application using Tomcat 10.1
FROM tomcat:10.1.62-jre17-temurin-noble

# Remove default Tomcat applications
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy FashionStore
COPY --from=build /app/target/FashionStore-0.0.1-SNAPSHOT.war \
    /usr/local/tomcat/webapps/FashionStore.war

EXPOSE 8080

CMD ["catalina.sh", "run"]