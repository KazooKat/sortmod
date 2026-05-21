#!/usr/bin/env bash
# Sets up the test environment for MC 26.1.2 and launches the dev client.
# Usage: bash testenv/26.1.2/launch.sh

set -euo pipefail
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$REPO"

BRANCH="$(git symbolic-ref --short HEAD 2>/dev/null || echo "")"
if [ "$BRANCH" != "main" ]; then
    echo "Error: switch to main first (currently on: $BRANCH)"
    echo "  git checkout main"
    exit 1
fi

# Pin gradle.properties to 26.1.2 (no-op if already set)
sed -i 's|^minecraft_version=.*|minecraft_version=26.1.2|' gradle.properties
sed -i 's|^fabric_version=.*|fabric_version=0.145.4+26.1.2|' gradle.properties

# Replace run/mods/ with the 26.1.2 third-party mod set
mkdir -p run/mods
rm -f run/mods/*.jar
cp testenv/26.1.2/mods/*.jar run/mods/

cat <<'EOF'

Setup complete for MC 26.1.2.

To launch:
    ./gradlew runClient

When Minecraft starts, do this exactly once:
    1. Click "Singleplayer" -> "Create New World"
    2. Set Game Mode = Creative, Allow Cheats = ON
    3. Click "More" -> "Data Packs" -> "Open Pack Folder"
    4. Copy the testenv/shared/customitems folder into the opened directory.
    5. Click "Refresh" (back in MC), drag customitems from Available to Selected.
    6. Click "Create New World".

Once in-game, populate inventory with the test items:
    /function customitems:give

Inventory HUD+: shows the inventory mini-display on the HUD (toggle in Mod Menu).
MiniHUD inventory preview: look at a container, hold the configured key (default H).
Tweakeroo inventory preview: hotkey toggle in Tweakeroo's config.

EOF
