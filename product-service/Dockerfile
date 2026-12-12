# टप्पा १: Maven वापरून प्रोजेक्ट बिल्ड करणे (JAR फाईल तयार करणे)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# टप्पा २: तयार झालेली JAR फाईल हलक्या Java 21 मध्ये चालवणे
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-Xmx300m", "-jar", "app.jar"]
