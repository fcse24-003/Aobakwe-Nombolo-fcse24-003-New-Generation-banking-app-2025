#!/bin/bash
export DISPLAY=:99
export JAVA_HOME=/usr/local/sdkman/candidates/java/21.0.9-ms
echo "🏦 Starting Banking App..."
echo "📱 Access GUI at: http://localhost:6080/vnc.html"
mvn javafx:run
