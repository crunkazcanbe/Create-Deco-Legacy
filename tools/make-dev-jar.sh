#!/bin/sh
# Create Legacy+ classes (MCP names) to compile against; run after building ~/mc-mods/create-legacy (./gradlew compileJava)
set -e
mkdir -p "$(dirname "$0")/../libs"
cd ~/mc-mods/create-legacy/build/classes/java/main && jar cf "$OLDPWD/$(dirname "$0")/../libs/create-legacy-plus-dev.jar" .
