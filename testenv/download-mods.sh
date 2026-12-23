#!/usr/bin/env bash
# Downloads all third-party mod jars for every test-environment MC version.
# Idempotent: only fetches files that don't already exist.
# Usage: bash testenv/download-mods.sh

set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"

fetch() {
    local dest="$1" url="$2"
    if [ -f "$dest" ]; then
        echo "[skip] $dest"
    else
        mkdir -p "$(dirname "$dest")"
        echo "[get ] $dest"
        curl -sLf -o "$dest" "$url"
    fi
}

# --- 26.4.1 ---
fetch 26.4.1/mods/inventoryhud.fabric.26.4-3.4.38.jar    https://cdn.modrinth.com/data/Kp2uclYl/versions/yD0PuO8r/inventoryhud.fabric.26.4-3.4.38.jar
fetch 26.4.1/mods/minihud-fabric-26.4.1-0.42.1.jar       https://cdn.modrinth.com/data/UMxybHE8/versions/4GFB5dNX/minihud-fabric-26.4.1-0.42.1.jar
fetch 26.4.1/mods/tweakeroo-fabric-26.4.1-0.31.2.jar     https://cdn.modrinth.com/data/t5wuYk45/versions/LLXaatVp/tweakeroo-fabric-26.4.1-0.31.2.jar
fetch 26.4.1/mods/malilib-fabric-26.4.1-0.31.1.jar       https://cdn.modrinth.com/data/GcWjdA9I/versions/yh6oUbFh/malilib-fabric-26.4.1-0.31.1.jar

# --- 26.2 ---
fetch 26.2/mods/inventoryhud.fabric.26.2-3.4.32.jar      https://cdn.modrinth.com/data/Kp2uclYl/versions/DLi7SKIi/inventoryhud.fabric.26.2-3.4.32.jar
fetch 26.2/mods/minihud-fabric-26.2-0.40.3.jar           https://cdn.modrinth.com/data/UMxybHE8/versions/H9yCf351/minihud-fabric-26.2-0.40.3.jar
fetch 26.2/mods/tweakeroo-fabric-26.2-0.29.2.jar         https://cdn.modrinth.com/data/t5wuYk45/versions/ctaUxCzN/tweakeroo-fabric-26.2-0.29.2.jar
fetch 26.2/mods/malilib-fabric-26.2-0.29.3.jar           https://cdn.modrinth.com/data/GcWjdA9I/versions/xKxhjDJ2/malilib-fabric-26.2-0.29.3.jar

# --- 26.1.2 ---
fetch 26.1.2/mods/inventoryhud.fabric.26.1.2-3.4.31.jar  https://cdn.modrinth.com/data/Kp2uclYl/versions/BPXVcOZd/inventoryhud.fabric.26.1.2-3.4.31.jar
fetch 26.1.2/mods/minihud-fabric-26.1.2-0.39.4.jar       https://cdn.modrinth.com/data/UMxybHE8/versions/woaTsROD/minihud-fabric-26.1.2-0.39.4.jar
fetch 26.1.2/mods/tweakeroo-fabric-26.1.2-0.28.4.jar     https://cdn.modrinth.com/data/t5wuYk45/versions/JTkUhOo0/tweakeroo-fabric-26.1.2-0.28.4.jar
fetch 26.1.2/mods/malilib-fabric-26.1.2-0.28.5.jar       https://cdn.modrinth.com/data/GcWjdA9I/versions/4ynmIgdW/malilib-fabric-26.1.2-0.28.5.jar

# --- 26.1.1 ---
fetch 26.1.1/mods/inventoryhud.fabric.26.1.2-3.4.31.jar  https://cdn.modrinth.com/data/Kp2uclYl/versions/BPXVcOZd/inventoryhud.fabric.26.1.2-3.4.31.jar
fetch 26.1.1/mods/minihud-fabric-26.1.1-0.39.1.jar       https://cdn.modrinth.com/data/UMxybHE8/versions/pgXtQT2C/minihud-fabric-26.1.1-0.39.1.jar
fetch 26.1.1/mods/tweakeroo-fabric-26.1.2-0.28.4.jar     https://cdn.modrinth.com/data/t5wuYk45/versions/JTkUhOo0/tweakeroo-fabric-26.1.2-0.28.4.jar
fetch 26.1.1/mods/malilib-fabric-26.1.1-0.28.2.jar       https://cdn.modrinth.com/data/GcWjdA9I/versions/alF0apkB/malilib-fabric-26.1.1-0.28.2.jar

# --- 26.1 ---
fetch 26.1/mods/inventoryhud.fabric.26.1.2-3.4.31.jar    https://cdn.modrinth.com/data/Kp2uclYl/versions/BPXVcOZd/inventoryhud.fabric.26.1.2-3.4.31.jar
fetch 26.1/mods/minihud-fabric-26.1-0.39.0.jar           https://cdn.modrinth.com/data/UMxybHE8/versions/GlOVIjNh/minihud-fabric-26.1-0.39.0.jar
fetch 26.1/mods/tweakeroo-fabric-26.1.2-0.28.4.jar       https://cdn.modrinth.com/data/t5wuYk45/versions/JTkUhOo0/tweakeroo-fabric-26.1.2-0.28.4.jar
fetch 26.1/mods/malilib-fabric-26.1-0.28.1.jar           https://cdn.modrinth.com/data/GcWjdA9I/versions/Tdh5MxoX/malilib-fabric-26.1-0.28.1.jar

# --- 1.21.11 ---
fetch 1.21.11/mods/inventoryhud.fabric.1.21.11-3.4.29.jar  https://cdn.modrinth.com/data/Kp2uclYl/versions/mZy4fW0C/inventoryhud.fabric.1.21.11-3.4.29.jar
fetch 1.21.11/mods/minihud-fabric-1.21.11-0.38.9.jar       https://cdn.modrinth.com/data/UMxybHE8/versions/7892424N/minihud-fabric-1.21.11-0.38.9.jar
fetch 1.21.11/mods/tweakeroo-fabric-1.21.11-0.27.9.jar     https://cdn.modrinth.com/data/t5wuYk45/versions/CkMiy6Ld/tweakeroo-fabric-1.21.11-0.27.9.jar
fetch 1.21.11/mods/malilib-fabric-1.21.11-0.27.11.jar      https://cdn.modrinth.com/data/GcWjdA9I/versions/Ic5sDhyu/malilib-fabric-1.21.11-0.27.11.jar

echo
echo "Done."
