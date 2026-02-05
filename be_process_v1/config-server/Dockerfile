# Build Stage
FROM maven:3.8.7-openjdk-18 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime Stage
FROM amazoncorretto:17
ARG PROFILE=dev
ARG APP_VERSION=0.0.1
WORKDIR /app
COPY --from=build /build/target/config-server-0.0.1.jar /app/config-server.jar

EXPOSE 8888
ENV ACTIVE_PROFILE=${PROFILE}
ENV JAR_VERSION=${APP_VERSION}

CMD ["java", "-jar", "config-server.jar"]
