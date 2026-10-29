# Берём официальный образ Java 17
FROM eclipse-temurin:17-jdk-alpine

# Создаем рабочую папку внутри контейнера
WORKDIR /app

# Автоматически копируем собранный jar-файл из папки target
COPY target/*.jar app.jar

# Указываем порт приложения
EXPOSE 8081

# Команда для запуска
ENTRYPOINT ["java", "-jar", "app.jar"]