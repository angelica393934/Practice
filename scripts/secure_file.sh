#!/usr/bin/env bash
# Usage: secure_file.sh <secure file name> <destination path>
# Downloads a GitLab Secure File (Settings > CI/CD > Secure Files) using the job token.
set -euo pipefail

name="$1"
dest="$2"
api="$CI_API_V4_URL/projects/$CI_PROJECT_ID/secure_files"

id=$(curl -fsS -H "JOB-TOKEN: $CI_JOB_TOKEN" "$api?per_page=100" |
  ruby -rjson -e 'f = JSON.parse(STDIN.read).find { |f| f["name"] == ARGV[0] } or abort("❌ Secure file not found: #{ARGV[0]}"); print f["id"]' "$name")

mkdir -p "$(dirname "$dest")"
curl -fsS -H "JOB-TOKEN: $CI_JOB_TOKEN" -o "$dest" "$api/$id/download"
echo "✅ $name → $dest"
