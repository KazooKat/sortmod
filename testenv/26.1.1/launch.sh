#!/usr/bin/env bash
# Sets up the test environment for MC 26.1.1 and launches the dev client.
# Usage: bash testenv/26.1.1/launch.sh

set -euo pipefail
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$REPO"

BRANCH="$(git symbolic-ref --short HEAD 2>/dev/null || echo "")"
if [ "$BRANCH" != "main" ]; then
    echo "Error: switch to main first (currently on: $BRANCH)"
    echo "  git checkout main"
    exit 1
fi

sed -i 's|^minecraft_version=.*|minecraft_version=26.1.1|' gradle.properties
sed -i 's|^fabric_version=.*|fabric_version=0.145.4+26.1.1|' gradle.properties

mkdir -p run/mods
rm -f run/mods/*.jar
cp testenv/26.1.1/mods/*.jar run/mods/

rm -rf run/customitems
cp -r testenv/shared/customitems-26.1.1 run/customitems

cat <<'EOF'

Setup complete for MC 26.1.1.

To launch:
    ./gradlew runClient

World setup: drop run/customitems into the world's data-pack folder (More ->
Data Packs -> Open Pack Folder). Then in-game:
    /function customitems:give

(See testenv/README.md for the full walkthrough.)

EOF
