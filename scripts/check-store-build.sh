#!/usr/bin/env bash
# Proves the store build (Indus Appstore, Google Play) has none of the GitHub build's extras: no bank
# test accessibility service. With --github, also checks that the GitHub build does have them, so a
# broken check can't pass silently.
#
# Usage: scripts/check-store-build.sh <store .apk> [<store .aab>] [--github <github .apk>]
set -euo pipefail

GITHUB_ONLY=('Lio/github/amandhakar/mindscroll/service/BankTestService;')

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

found_code() {
  local file="$1"; shift
  local dir="$work/$(basename "$file")"
  mkdir -p "$dir"
  unzip -q -o "$file" '*.dex' -d "$dir"
  for pattern in "$@"; do
    if find "$dir" -name '*.dex' -exec grep -aqF "$pattern" {} + 2>/dev/null; then echo "$pattern"; fi
  done
}

store=()
github=""
while (($#)); do
  case "$1" in
    --github) github="$2"; shift 2 ;;
    *) store+=("$1"); shift ;;
  esac
done
((${#store[@]})) || { echo "usage: $0 <store .apk> [<store .aab>] [--github <github .apk>]" >&2; exit 2; }

fail=0
for file in "${store[@]}"; do
  bad="$(found_code "$file" "${GITHUB_ONLY[@]}")"
  if [ -n "$bad" ]; then
    echo "::error::$(basename "$file") (store build) contains GitHub-only code: $bad"; fail=1
  else
    echo "$(basename "$file"): no GitHub-only code"
  fi
done
if [ -n "$github" ]; then
  for pattern in "${GITHUB_ONLY[@]}"; do
    if [ -z "$(found_code "$github" "$pattern")" ]; then
      echo "::error::$(basename "$github") (GitHub build) is missing $pattern, so this check proves nothing"; fail=1
    fi
  done
  [ "$fail" = 0 ] && echo "$(basename "$github"): has the GitHub-only code"
fi
exit "$fail"
