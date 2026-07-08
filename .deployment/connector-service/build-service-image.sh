#!/bin/bash

set -ex

# cli argument release-build decides whether to use jdk image or jre image
# if it is not release build (version having SNAPSHOT in the end), then use jdk image

if [[ "$1" == "true" ]]; then
  runtime="jre"
else
  runtime="jdk"
fi

echo "Building image for $runtime"

cp .deployment/connector-service/start.sh start.sh
cp .deployment/connector-service/logback.xml logback.xml

version=$(./gradlew properties | grep "version:" | awk '{print $2}')
echo "Version: $version"
docker buildx build -f Dockerfile ${tag} \
  --build-arg VERSION=$version \
  --build-arg RUNTIME=$runtime \
  --platform linux/amd64,linux/arm64 \
  --provenance=false \
  --push .
