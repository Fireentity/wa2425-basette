#!/bin/sh

mvn clean package
docker-compose -f docker-compose-debug.yml down --remove-orphans
docker-compose -f docker-compose-debug.yml up
docker-compose -f docker-compose-debug.yml down