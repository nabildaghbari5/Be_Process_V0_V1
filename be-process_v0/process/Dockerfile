FROM openjdk:17-jdk

WORKDIR /app

COPY target/process-0.0.1-SNAPSHOT.jar /app/process.jar

EXPOSE 8050

CMD ["java","-jar", "process.jar"]