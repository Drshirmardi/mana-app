#!/bin/sh
set -eu
umask 077

if [ "$#" -ne 2 ]; then
  echo "Usage: $0 <encrypted-backup.tar.gz.gpg> <empty-restore-directory>" >&2
  exit 2
fi

archive=$1
target=$2
if [ ! -f "$archive" ]; then
  echo "Backup archive not found: $archive" >&2
  exit 1
fi
mkdir -p "$target"
if [ -n "$(find "$target" -mindepth 1 -maxdepth 1 -print -quit)" ]; then
  echo "Restore directory must be empty: $target" >&2
  exit 1
fi

work=$(mktemp -d "${TMPDIR:-/tmp}/mana-restore.XXXXXX")
trap 'rm -rf "$work"' EXIT HUP INT TERM
gpg --batch --decrypt --output "$work/backup.tar.gz" "$archive"

tar -tzf "$work/backup.tar.gz" | while IFS= read -r entry; do
  case "$entry" in
    /*|../*|*/../*|*/..) echo "Unsafe archive path: $entry" >&2; exit 1 ;;
    mana-*.sqlite|.env|compose.yml|Caddyfile|content|content/*|media|media/*|releases|releases/*) ;;
    *) echo "Unexpected archive entry: $entry" >&2; exit 1 ;;
  esac
done

tar -xzf "$work/backup.tar.gz" -C "$work"
set -- "$work"/mana-*.sqlite
if [ "$#" -ne 1 ] || [ ! -f "$1" ] || [ ! -f "$work/.env" ] || [ ! -f "$work/compose.yml" ] || [ ! -f "$work/Caddyfile" ]; then
  echo "Backup is missing a database or deployment configuration" >&2
  exit 1
fi

mkdir -p "$target/data/database"
cp -p "$1" "$target/data/database/mana.sqlite"
if [ -d "$work/content" ]; then cp -a "$work/content" "$target/data/content"; fi
if [ -d "$work/media" ]; then cp -a "$work/media" "$target/data/media"; fi
if [ -d "$work/releases" ]; then cp -a "$work/releases" "$target/data/releases"; fi
cp -p "$work/.env" "$work/compose.yml" "$work/Caddyfile" "$target/"
echo "Restore staged in $target. Review it before starting Docker Compose."
