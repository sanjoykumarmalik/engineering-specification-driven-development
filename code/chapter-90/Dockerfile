FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/orderflow-1.0.0.jar /app/orderflow.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/orderflow.jar"]
