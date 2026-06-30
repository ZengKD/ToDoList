FROM liferay/jdk21
WORKDIR /app
COPY todo-system-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-Xms256m","-Xmx512m","-jar","app.jar"]