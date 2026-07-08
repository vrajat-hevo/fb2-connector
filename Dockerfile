ARG RUNTIME=jre

FROM 475116478827.dkr.ecr.ap-southeast-1.amazonaws.com/carbon:debian-13.5.temurin-17-${RUNTIME}

ARG VERSION

WORKDIR /app

COPY ./build/libs/connector-${VERSION}-all.jar connector.jar
COPY logback.xml logback.xml
COPY start.sh start.sh

RUN chmod +x start.sh

ENTRYPOINT ["/app/start.sh"]
