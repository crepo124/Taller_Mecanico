# syntax=docker/dockerfile:1

# ---- Etapa 1: compilar el WAR ----
FROM tomcat:11.0-jdk21-temurin AS build

WORKDIR /app

COPY src ./src
COPY web ./web
COPY lib ./lib

RUN mkdir -p /app/stage/WEB-INF/classes /app/stage/WEB-INF/lib \
    && find /app/src -name '*.java' > /app/sources.txt \
    && javac --release 21 -encoding UTF-8 \
        -cp "/app/lib/*:/usr/local/tomcat/lib/servlet-api.jar" \
        -d /app/stage/WEB-INF/classes @/app/sources.txt \
    && cp -a /app/web/. /app/stage/ \
    && cp /app/lib/*.jar /app/stage/WEB-INF/lib/ \
    && jar --create --file /app/ROOT.war -C /app/stage .

# ---- Etapa 2: Tomcat 11 + WAR en la raíz ----
FROM tomcat:11.0-jdk21-temurin

ENV LANG=C.UTF-8 \
    LC_ALL=C.UTF-8 \
    JAVA_OPTS="-Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m -Dfile.encoding=UTF-8 -Duser.timezone=UTC"

RUN rm -rf "$CATALINA_HOME/webapps" \
    && mkdir -p "$CATALINA_HOME/webapps"

COPY --from=build /app/ROOT.war "$CATALINA_HOME/webapps/ROOT.war"
COPY docker/entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
