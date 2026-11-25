FROM dockerhub.grgbanking.com:5000/openjdk:8u342-jre

MAINTAINER ranyao ranyao@grgbanking.com

ADD target/wangdao-0.1-SNAPSHOT.jar /wangdao-0.1-SNAPSHOT.jar

EXPOSE 8082

ENTRYPOINT ["java", "-Xms512m","-Xmx512m","-Xmn256m","-XX:MetaspaceSize=256m","-XX:MaxMetaspaceSize=512m","-XX:+UseG1GC","-jar","/wangdao-0.1-SNAPSHOT.jar"]