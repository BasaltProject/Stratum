#!/usr/bin/env bash
# Compiles stratum-bukkit/java (and the generated base classes) into <out>/basalt-bukkit.jar.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
root="$here/../.."
out="${1:-$root/build/bukkit}"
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
out="$(native "$out")"
here="$(native "$here")"
root="$(native "$root")"
if [ ! -s "$out/bukkit-api.jar" ]; then
    echo "bukkit-api.jar is missing in $out: fetch the Paper API first" >&2
    exit 1
fi
rm -rf "$out/runtime-classes" "$out/gen" && mkdir -p "$out/runtime-classes" "$out/gen"
cp="$out/bukkit-api.jar"
for jar in "$out"/lib/*.jar; do cp="$cp$sep$jar"; done
if [ -f "$here/GenerateBases.java" ]; then
    javac --release 25 -nowarn -cp "$cp" -d "$out/gen-tool" "$here/GenerateBases.java" "$here/GenerateEntities.java" 2>&1 || exit 1
    java -cp "$out/gen-tool$sep$cp" GenerateBases "$here/bases.txt" "$out/gen" "$root/stratum-bukkit/java/org/basaltmc/stratum/bukkit/entity/ops"
    java -cp "$out/gen-tool$sep$cp" GenerateEntities "$root/stratum-bukkit/java/org/basaltmc/stratum/bukkit/entity/ops" "$out/gen"
fi
if [ -f "$here/GenerateBlockData.java" ]; then
    javac --release 25 -nowarn -cp "$cp" -d "$out/gen-tool" "$here/GenerateBlockData.java" 2>&1 || exit 1
    java -cp "$out/gen-tool$sep$cp" GenerateBlockData "$out/gen"
fi
if [ -f "$here/GenerateRegistryTypes.java" ]; then
    javac --release 25 -nowarn -cp "$cp" -d "$out/gen-tool" "$here/GenerateRegistryTypes.java" 2>&1 || exit 1
    java -cp "$out/gen-tool$sep$cp" GenerateRegistryTypes "$out/gen"
fi
if [ -f "$here/NmsManifest.java" ]; then
    nms_x="--add-exports jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED --add-exports jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED"
    javac $nms_x -nowarn -d "$out/gen-tool" "$here/NmsManifest.java" 2>&1 || exit 1
    rm -rf "$out/gen-nms" "$out/gen-nms-split"
    java $nms_x ${INERT_REPORT:+-DinertReport=$INERT_REPORT} -cp "$out/gen-tool$sep$cp" NmsManifest stubs "$here/nms-manifest" "$out/gen-nms" "$root/stratum-bukkit/java"
fi
# The mod loaders compile against their published APIs; jars nested in one (Fabric API) are unpacked for it
rm -rf "$out/mod-api" && mkdir -p "$out/mod-api"
for jar in "$out"/modlib/*.jar; do
    cp="$cp$sep$jar"
    (cd "$out/mod-api" && jar --extract --file "$jar" META-INF/jars)
done
for jar in "$out"/mod-api/META-INF/jars/*.jar; do [ -e "$jar" ] && cp="$cp$sep$jar"; done
find "$root/stratum-bukkit/java" "$root"/stratum-mods/*/java "$out/gen" "$out/gen-nms" -name '*.java' \
    | sed 's/.*/"&"/' >"$out/runtime-sources.txt"
javac --release 25 -nowarn -proc:none -encoding UTF-8 -cp "$cp" -d "$out/runtime-classes" @"$out/runtime-sources.txt"
# Service files of the same name, one per loader, are joined
rm -rf "$out/runtime-resources" && mkdir -p "$out/runtime-resources"
cp -R "$root/stratum-bukkit/resources/." "$out/runtime-resources/"
for dir in "$root"/stratum-mods/*/resources; do
    (cd "$dir" && find . -type f) | while read -r file; do
        mkdir -p "$out/runtime-resources/$(dirname "$file")"
        cat "$dir/$file" >>"$out/runtime-resources/$file"
    done
done
jar --create --file "$out/basalt-bukkit.jar" -C "$out/runtime-classes" . -C "$out/runtime-resources" .
# The agent lives in the boot loader, apart from the runtime, and gives HotSpot the path hook Shim has built in
rm -rf "$out/hotspot-classes"
javac --release 25 -encoding UTF-8 -d "$out/hotspot-classes" "$root"/stratum-bukkit/hotspot/org/basaltmc/stratum/hotspot/*.java
jar --create --file "$out/hotspot.jar" --manifest "$root/stratum-bukkit/hotspot/MANIFEST.MF" -C "$out/hotspot-classes" .
mkdir -p "$out/runtime-libs" && cp "$out/bukkit-api.jar" "$out"/lib/*.jar "$out/runtime-libs/"
echo "built $out/basalt-bukkit.jar"
