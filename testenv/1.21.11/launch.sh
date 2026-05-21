#!/usr/bin/env bash
# Sets up the test environment for MC 1.21.11 (Yarn) and launches the dev client.
# Usage: bash testenv/1.21.11/launch.sh

set -euo pipefail
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$REPO"

BRANCH="$(git symbolic-ref --short HEAD 2>/dev/null || echo "")"
if [ "$BRANCH" != "1.21.11" ]; then
    echo "Error: switch to the 1.21.11 branch first (currently on: $BRANCH)"
    echo "  git checkout 1.21.11"
    exit 1
fi

# gradle.properties is already correct on the 1.21.11 branch.

mkdir -p run/mods
rm -f run/mods/*.jar
cp testenv/1.21.11/mods/*.jar run/mods/

rm -rf run/customitems
cp -r testenv/shared/customitems-1.21.11 run/customitems

cat <<'EOF'

Setup complete for MC 1.21.11.

To launch:
    ./gradlew runClient

World setup: drop run/customitems into the world's data-pack folder (More ->
Data Packs -> Open Pack Folder). Then in-game:
    /function customitems:give

(See testenv/README.md for the full walkthrough.)

EOF
