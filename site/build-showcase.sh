#!/bin/sh
set -eu
site_dir=$(CDPATH='' cd -- "$(dirname -- "$0")" && pwd)
"$site_dir/../gradlew" -p "$site_dir/showcase" --console=plain wasmJsBrowserDistribution "$@"
output="$site_dir/showcase/build/dist/wasmJs/productionExecutable"
test -s "$output/index.html"
test -s "$output/showcase.js"
mkdir -p "$site_dir/docs/public/showcase"
rsync -a --delete --exclude='*.map' "$output/" "$site_dir/docs/public/showcase/"
