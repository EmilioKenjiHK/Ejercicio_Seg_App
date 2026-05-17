#!/bin/bash

mvn clean package -Dmaven.test.skip=true && java -jar target/stafford-1.0.6-SNAPSHOT.jar

exit 0
