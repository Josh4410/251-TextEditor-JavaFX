
FROM --platform=linux/amd64 eclipse-temurin:21-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive
ENV DISPLAY=:99

RUN apt-get update && apt-get install -y --no-install-recommends \
    maven \
    libxrender1 libxtst6 libxi6 libgl1 libgtk-3-0 libnss3 libasound2 \
    xvfb fonts-dejavu \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY pom.xml .

RUN mvn -B -ntp -DskipTests -Djavafx.platform=linux dependency:go-offline
COPY src ./src

CMD ["/bin/sh","-c","Xvfb :99 -screen 0 1024x768x24 & sleep 2; \
  exec mvn -B -DskipTests -Djavafx.platform=$PLAT javafx:run"]
