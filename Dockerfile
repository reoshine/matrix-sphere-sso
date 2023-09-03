FROM azul/zulu-openjdk:11-latest
MAINTAINER roshine reoshine@163.com
ADD target/adp-sso-app.jar adp-sso-app.jar
RUN bash -c 'touch /adp-sso-app.jar'
EXPOSE 7001
ENTRYPOINT java -jar -DDUBBO_IP_TO_REGISTRY="192.168.0.10" /adp-sso-app.jar