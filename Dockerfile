FROM eclipse-temurin:25-jdk
WORKDIR /app
COPY lib/ ./lib/
COPY src/ ./src/
RUN javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
CMD ["java", "-DFCGI_PORT=9000", "-cp", "out:lib/*", "FastCgiServer"]