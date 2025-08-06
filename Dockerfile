FROM openjdk:17-jdk-slim
WORKDIR /app
COPY . .
RUN ./mvnw package
CMD ["java", "-cp", "target/classes:target/dependency/*", "myapp.Main"]
