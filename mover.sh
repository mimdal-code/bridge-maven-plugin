#!/usr/bin/env bash

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP="$ROOT/.mover-backup"
PLUGIN="$ROOT/bridge-maven-plugin"
PKG="com/github/mimdal/bridge"

PLUGIN_MAIN="$PLUGIN/src/main/java/$PKG"
PLUGIN_TEST="$PLUGIN/src/test/java/$PKG"

IT_SRC="$PLUGIN/src/it/projects/assembly-bridge-it/src/main/java/$PKG"

mkdir -p "$BACKUP"

move() {
    local source="$1"
    local destination="$2"

    if [[ ! -e "$source" ]]; then
        echo "SKIP missing: $source"
        return
    fi

    mkdir -p "$(dirname "$destination")"

    if [[ -e "$destination" ]]; then
        local backup_path="$BACKUP${destination#$ROOT}"
        mkdir -p "$(dirname "$backup_path")"

        echo "BACKUP $destination"
        mv "$destination" "$backup_path"
    fi

    echo "MOVE $source"
    echo "  -> $destination"
    mv "$source" "$destination"
}

move \
    "$IT_SRC/bridgefile/ExecutionPolicyReader.java" \
    "$PLUGIN_MAIN/bridgefile/ExecutionPolicyReader.java"

move \
    "$IT_SRC/bridgefile/PhaseMatcher.java" \
    "$PLUGIN_MAIN/bridgefile/PhaseMatcher.java"

move \
    "$IT_SRC/bridgefile/ReferenceResolver.java" \
    "$PLUGIN_MAIN/bridgefile/ReferenceResolver.java"

move \
    "$IT_SRC/bridgefile/TagSelector.java" \
    "$PLUGIN_MAIN/bridgefile/TagSelector.java"

move \
    "$IT_SRC/execution/ExecutionPolicy.java" \
    "$PLUGIN_MAIN/execution/ExecutionPolicy.java"

move \
    "$PLUGIN_MAIN/error/SerializationException.java" \
    "$BACKUP/bridge-maven-plugin/src/main/java/$PKG/error/SerializationException.java"

echo
echo "Finished moving misplaced files."