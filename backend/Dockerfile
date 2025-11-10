# Gunakan image Java 17 (ubah sesuai kebutuhan)
FROM eclipse-temurin:17-jdk-alpine

# Buat direktori kerja
WORKDIR /app

# Copy file JAR ke dalam container
COPY target/gymmaestro-0.0.1-SNAPSHOT.jar app.jar

# Jalankan aplikasi
ENTRYPOINT ["java", "-jar", "app.jar"]
