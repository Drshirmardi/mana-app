#!/bin/sh
set -eu
umask 077

script_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$script_dir/.."

: "${MANA_BACKUP_RECIPIENT:?Set the GPG recipient used for offsite encryption}"
: "${MANA_BACKUP_DEST:?Set an rsync destination such as backups@host:/srv/mana}"

remote_host=${MANA_BACKUP_DEST%%:*}
remote_path=${MANA_BACKUP_DEST#*:}
case "$remote_host" in
  ''|-*|*[!a-zA-Z0-9._@-]*) echo "Invalid backup SSH host" >&2; exit 1 ;;
esac
case "$remote_path" in
  /|''|*[!a-zA-Z0-9/._-]*|*/../*|*/..|*/./*|*/.|*//*) echo "Use a dedicated absolute backup directory" >&2; exit 1 ;;
  /*) ;;
  *) echo "Use a dedicated absolute backup directory" >&2; exit 1 ;;
esac
stamp=$(date -u +%Y%m%dT%H%M%SZ)
db_file=$(docker compose exec -T mana-api /app/mana-server backup)
db_file=$(printf '%s' "$db_file" | tr -d '\r')
db_name=${db_file##*/}
case "$db_name" in
  mana-*.sqlite) ;;
  *) echo "Unexpected database backup path" >&2; exit 1 ;;
esac
work=$(mktemp -d "${TMPDIR:-/tmp}/mana-backup.XXXXXX")
archive="$work/mana-${stamp}.tar.gz"
encrypted="$archive.gpg"
trap 'rm -rf "$work"; rm -f "data/backups/$db_name"' EXIT
data_root=$(pwd)/data

mkdir -p data/content data/media data/releases

ssh "$remote_host" "mkdir -p '$remote_path/daily' '$remote_path/weekly'"

tar -czf "$archive" -C data/backups "$db_name" -C "$data_root" content media releases -C "$(pwd)" .env compose.yml Caddyfile
gpg --batch --yes --encrypt --recipient "$MANA_BACKUP_RECIPIENT" --output "$encrypted" "$archive"
rsync --archive --partial --delay-updates "$encrypted" "$MANA_BACKUP_DEST/daily/"

ssh "$remote_host" "find '$remote_path/daily' -maxdepth 1 -type f -name 'mana-*.tar.gz.gpg' -mtime +6 -delete; find '$remote_path/weekly' -maxdepth 1 -type f -name 'mana-*.tar.gz.gpg' -mtime +27 -delete"

day=$(date -u +%u)
if [ "$day" = 7 ]; then
  rsync --archive --partial --delay-updates "$encrypted" "$MANA_BACKUP_DEST/weekly/"
fi
