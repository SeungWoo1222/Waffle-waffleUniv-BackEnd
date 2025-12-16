# === 1단계: JAR 빌드 (선택) ===
# CI에서 빌드하고 JAR만 가져올 거면 이 단계는 생략해도 됨

# FROM gradle:8.10-jdk17-alpine AS builder
# WORKDIR /workspace
# COPY . .
# RUN gradle bootJar -x test

# === 2단계: 런타임 이미지 ===
FROM eclipse-temurin:17-jdk-alpine

# 컨테이너 안 작업 디렉토리
WORKDIR /app

# JAR 파일 복사 (Gradle 기준: build/libs/*.jar)
# 빌드할 때 만들어지는 JAR 경로에 맞게 수정해줘
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} app.jar

# 프로필 기본값: docker
ENV SPRING_PROFILES_ACTIVE=docker

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
