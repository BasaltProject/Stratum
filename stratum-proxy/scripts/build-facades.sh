#!/usr/bin/env bash
# Builds the BungeeCord and Velocity facades to embed: <out>/<name>.jar and <out>/<name>.txt, its libraries and hashes.
# Usage: build-facades.sh <work dir> <out dir>
set -euo pipefail
root="$(cd "$(dirname "$0")/../.." && pwd)"
# Native Windows tools want Windows paths and ';' between classpath entries; the rest of the world takes ':'
sep=:
native() { printf '%s' "$1"; }
case "$(uname -s)" in
MINGW* | MSYS* | CYGWIN*)
    sep=';'
    export MSYS2_ARG_CONV_EXCL='*'
    native() { cygpath -m "$1"; }
    ;;
esac
sha256_of() { if command -v sha256sum >/dev/null; then sha256sum <"$1"; else shasum -a 256 <"$1"; fi | cut -c1-64; }
mkdir -p "$1" "$2"
work="$(native "$(cd "$1" && pwd)")"
out="$(native "$(cd "$2" && pwd)")"
root="$(native "$root")"
for name in bungee velocity; do
    source="$root/stratum-$name"
    if [ -s "$out/$name.jar" ] && [ -s "$out/$name.txt" ] \
        && [ -z "$(find "$source/java" "$source/resources" "$source/scripts" "$0" -type f -newer "$out/$name.txt" -print -quit)" ]; then
        continue
    fi
    "$source/scripts/fetch-deps.sh" "$work/$name"
    classpath=""
    : >"$work/$name.txt"
    while IFS=: read -r group artifact version; do
        version="${version%$'\r'}"
        [ -n "$group" ] || continue
        jar="$work/$name/lib/$artifact-$version.jar"
        [ -s "$jar" ] || { echo "$artifact-$version could not be downloaded" >&2; exit 1; }
        classpath="$classpath$jar$sep"
        echo "$group:$artifact:$version:$(sha256_of "$jar")" >>"$work/$name.txt"
    done <"$source/scripts/deps.txt"
    rm -rf "${work:?}/$name/classes"
    mkdir -p "$work/$name/classes"
    find "$source/java" -name '*.java' | sed 's/.*/"&"/' >"$work/$name/sources.txt"
    javac --release 21 -nowarn -proc:none -encoding UTF-8 -cp "$classpath" -d "$work/$name/classes" @"$work/$name/sources.txt"
    jar --create --file "$work/$name/facade.jar" -C "$work/$name/classes" . -C "$source/resources" .
    mv "$work/$name/facade.jar" "$out/$name.jar"
    mv "$work/$name.txt" "$out/$name.txt"
done
