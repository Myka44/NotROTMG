#!/bin/bash
./mvnw compile

./mvnw exec:java "-Dexec.mainClass=com.notrotmg.server.ServerLauncher"
