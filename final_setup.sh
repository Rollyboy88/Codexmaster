#!/bin/bash

echo "1. Faltu files delete kar rahe hain..."
rm -rf Codexmaster.zip locact.zip locact MainActivity.java

echo "2. Gradle Wrapper download kar rahe hain (Ye zaroori hai)..."
mkdir -p gradle/wrapper
# Download gradle-wrapper.jar
curl -sL -o gradle/wrapper/gradle-wrapper.jar https://raw.githubusercontent.com/gradle/gradle/master/gradle/wrapper/gradle-wrapper.jar

# Create wrapper properties
cat << 'PROP' > gradle/wrapper/gradle-wrapper.properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
PROP

# Create gradlew script
cat << 'GRADLEW' > gradlew
#!/bin/sh
exec java -Xmx64m -Xms64m -Dorg.gradle.appname=$(basename "$0") -classpath "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
GRADLEW
chmod +x gradlew

echo "3. GitHub Actions Workflow theek kar rahe hain..."
mkdir -p .github/workflows
cat << 'YML' > .github/workflows/build.yml
name: Build APK
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Grant execute permission for gradlew
        run: chmod +x gradlew
      - name: Build with Gradle
        run: ./gradlew assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: My-App-APK
          path: app/build/outputs/apk/debug/app-debug.apk
YML

echo "4. GitHub par push kar rahe hain..."
git add -A
git commit -m "Fixed all files and added Gradle Wrapper for APK build"
git push origin main

echo "SAB HO GAYA BHAI! Ab GitHub Actions tab check karein."
