#!/usr/bin/env bash
set -euo pipefail
# 工作目录是候选源码；检查入口来自受保护的主分支。
candidate_root="$(pwd -P)"
checks_root="$(cd "${TRUSTED_CHECKS_ROOT:-$candidate_root}" && pwd -P)"
# 必须先用受保护的入口核验公开范围，随后才能执行候选脚本。
python3 -B "$checks_root/.github/scripts/public_tree.py" HEAD
if [[ "${1:-}" == --quick ]]; then
  base="$(python3 -c 'import json, os; print(json.loads(os.environ["GATE_SNAPSHOT"])["base"])')"
  python3 -B "$checks_root/.github/scripts/source_review.py" "$base"
  npm --prefix site ci --ignore-scripts --offline --dry-run --no-fund --no-audit >/dev/null
  git diff --exit-code HEAD -- site/package.json site/package-lock.json
fi
python3 -m unittest discover -s "$checks_root/scripts" -p 'test_*.py'
python3 -m unittest discover -s "$checks_root/.github/scripts" -p 'test_*.py'
# 候选维护脚本也必须通过自身测试；受信任的检查始终先执行。
if [[ "$candidate_root" != "$checks_root" ]]; then
  python3 -m unittest discover -s "$candidate_root/scripts" -p 'test_*.py'
  python3 -m unittest discover -s "$candidate_root/.github/scripts" -p 'test_*.py'
fi
python3 -m compileall -q "$candidate_root/scripts" "$candidate_root/.github/scripts"
if [[ "${1:-}" == --quick ]]; then exit 0; fi
./gradlew --no-daemon --console=plain testAndroidHostTest iosSimulatorArm64Test \
  publishAllPublicationsToLocalVerificationRepository :demo:assembleDebug :demo:assembleRelease \
  :demo:shared:linkReleaseFrameworkIosSimulatorArm64 "$@"
python3 "$checks_root/scripts/check_publication.py" build/maven-repository --root "$candidate_root" --check-demo
python3 "$checks_root/.github/scripts/public_tree.py" --directory build/maven-repository
python3 "$checks_root/scripts/verify_consumer.py" --repository "$candidate_root/build/maven-repository"
bash site/build-showcase.sh --no-daemon
npm --prefix site ci --ignore-scripts
npm --prefix site run build
python3 "$checks_root/site/check.py" --site "$candidate_root/site"
mkdir -p site/dist/legal
cp LICENSE THIRD_PARTY_NOTICES.md THIRD_PARTY_NOTICES.zh-CN.md site/dist/legal/
cp -R licenses site/dist/legal/
python3 "$checks_root/.github/scripts/public_tree.py" --directory site/dist
