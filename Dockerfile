FROM openjdk:17
MAINTAINER roshine reoshine@163.com
ADD ./matrix-sphere-sso-app/target/matrix-sphere-sso-app.jar matrix-sphere-sso-app.jar
RUN bash -c 'touch /matrix-sphere-sso-app.jar'
EXPOSE 7001
ENTRYPOINT java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5434 -jar /matrix-sphere-sso-app.jar