FROM eclipse-temurin:23-jdk-ubi9-minimal
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]

#from section will have the existing image to use and we get a box and within that we are creating an /app directory using workdir and copying the jar file of configserver to app as app.jar and we are exposing the port 8888 and the entrypoint is to run our app using java -jar app.jar

#C:\Users\prudh\Desktop\projects\Microservices\configserver>cd ..
 #
 #C:\Users\prudh\Desktop\projects\Microservices>docker build -t config-server ./configserver, image name we gave is config-server
# C:\Users\prudh\Desktop\projects\Microservices>docker run --env-file configserver/.env -d --name config-server -p 8888:8888 config-server, env file is also mentioned because we are getting few properties from which yml of configserver uses
# container name also is config-server



