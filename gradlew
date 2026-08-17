#!/usr/bin/env sh
set -e
VER=8.9
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists/marketpos-$VER"
ZIP="$BASE/gradle-$VER-bin.zip"
DIR="$BASE/gradle-$VER"
mkdir -p "$BASE"
if [ ! -x "$DIR/bin/gradle" ]; then
  echo "Gradle $VER indiriliyor..."
  if command -v curl >/dev/null 2>&1; then curl -L -o "$ZIP" "https://services.gradle.org/distributions/gradle-$VER-bin.zip"; else wget -O "$ZIP" "https://services.gradle.org/distributions/gradle-$VER-bin.zip"; fi
  unzip -q -o "$ZIP" -d "$BASE"
fi
exec "$DIR/bin/gradle" "$@"
