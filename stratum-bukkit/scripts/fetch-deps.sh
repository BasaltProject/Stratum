#!/usr/bin/env bash
# Downloads the jars the Bukkit API needs into <out>/lib (never into git), each checked against its published SHA-1.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
out="${1:-$here/../../build/bukkit}"
list="${2:-$here/deps.txt}"
into="${3:-lib}"
# A native Windows curl does not understand the /d/a/... paths of a Unix-style shell
native() { if command -v cygpath >/dev/null; then cygpath -m "$1"; else printf '%s' "$1"; fi; }
sha1_of() { if command -v sha1sum >/dev/null; then sha1sum "$1"; else shasum -a 1 "$1"; fi; }
get() { curl -fsSL --retry 2 --retry-all-errors --retry-max-time 60 --connect-timeout 20 --max-time 120 --speed-limit 1024 --speed-time 30 "$@"; }
central="https://repo1.maven.org/maven2"
mirror="https://maven-central.storage-download.googleapis.com/maven2"
mkdir -p "$out/$into"
while read -r coord; do
    coord="${coord%$'\r'}"
    [ -z "$coord" ] && continue
    IFS=: read -r group artifact version classifier <<<"$coord"
    file="$artifact-$version${classifier:+-$classifier}.jar"
    jar="$out/$into/$file"
    [ -s "$jar" ] && continue
    bases="$central $mirror"
    case "$group" in
    com.mojang) bases="https://libraries.minecraft.net" ;;
    net.fabricmc | net.fabricmc.*) bases="https://maven.fabricmc.net" ;;
    net.neoforged | net.neoforged.*) bases="https://maven.neoforged.net/releases" ;;
    net.minecraftforge) bases="https://maven.minecraftforge.net" ;;
    esac
    echo "fetch $file"
    for base in $bases; do
        url="$base/${group//.//}/$artifact/$version/$file"
        if get "$url" -o "$(native "$jar.part")" && [ "$(get "$url.sha1" | cut -c1-40)" = "$(sha1_of "$jar.part" | cut -c1-40)" ]; then
            mv "$jar.part" "$jar"
            break
        fi
        echo "FAILED $url" >&2
        rm -f "$jar.part"
        # A repository that just failed is likely throttling, so the rest try the other one first.
        [ "$base" = "$central" ] && { central="$mirror"; mirror="$base"; }
    done
done <"$list"
