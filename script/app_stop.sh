#!/bin/bash
cd /home/ssm-user/BuildLaunchReserve-DOCKER/was-docker
sudo docker-compose down
rm -f /java/BuildLaunchReserve-0.0.1-SNAPSHOT.jar
rm -f /java/application-prod-confidential.yml
