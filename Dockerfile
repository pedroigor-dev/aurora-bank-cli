FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw --batch-mode --no-transfer-progress dependency:go-offline

COPY src/ src/
COPY config/ config/
RUN ./mvnw --batch-mode --no-transfer-progress package -DskipTests

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S aurora && adduser -S aurora -G aurora
WORKDIR /app

COPY --from=build /workspace/target/aurora-bank-cli-1.0.0-SNAPSHOT.jar app.jar

USER aurora
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
