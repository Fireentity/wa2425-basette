#!/bin/sh

mvn clean package
docker-compose down --remove-orphans
docker-compose up
docker-compose down