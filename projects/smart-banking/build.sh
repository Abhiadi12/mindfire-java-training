#!/usr/bin/env bash
# Usage: ./build.sh [build|run|clean]   (default: run)
set -euo pipefail
cd "$(dirname "$0")"

OUT=out/main

build() {
    rm -rf "$OUT"
    mkdir -p "$OUT"
    # Collect every source file into an "argument file" and pass it as @file.
    find src -name '*.java' > out/sources.txt
    javac -Xlint:all -d "$OUT" @out/sources.txt
}

case "${1:-run}" in
    build) build ;;
    run)   build && java -cp "$OUT" com.mindfire.banking.Main ;;
    clean) rm -rf out ;;
    *)     echo "Usage: $0 [build|run|clean]"; exit 1 ;;
esac
