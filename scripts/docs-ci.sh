#!/usr/bin/env bash
set -euo pipefail
# 候选文档中的 MDX 会参与构建；本入口只可在无发布权限的作业中执行。
candidate_root="$PWD"
checks_root="${TRUSTED_CHECKS_ROOT:-$candidate_root}"
python3 -m unittest discover -s "$checks_root/scripts" -p 'test_*.py'
python3 -m unittest discover -s "$checks_root/.github/scripts" -p 'test_*.py'
python3 "$checks_root/.github/scripts/public_tree.py" HEAD
if [[ -n "${GATE_SNAPSHOT:-}" ]]; then
  read -r candidate_base candidate_head < <(python3 -c \
    'import json, os; s=json.loads(os.environ["GATE_SNAPSHOT"]); print(s["base"], s["head"])')
else
  candidate_base="${DOCS_BASE_SHA:?Provide the validated documentation baseline}"
  candidate_head=HEAD
fi
python3 "$checks_root/.github/scripts/conventions.py" --base "$candidate_base" --head "$candidate_head"
bash site/build-showcase.sh --no-daemon
npm --prefix site ci --ignore-scripts
npm --prefix site run build
python3 "$checks_root/site/check.py" --site "$candidate_root/site"
mkdir -p site/dist/legal
cp LICENSE THIRD_PARTY_NOTICES.md THIRD_PARTY_NOTICES.zh-CN.md site/dist/legal/
cp -R licenses site/dist/legal/
python3 "$checks_root/.github/scripts/public_tree.py" --directory site/dist
