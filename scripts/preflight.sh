#!/usr/bin/env bash
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
git diff --cached --check
python3 -B .github/scripts/public_tree.py --staged
