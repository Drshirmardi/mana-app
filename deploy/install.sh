#!/usr/bin/env bash
set -Eeuo pipefail
umask 077

image_name=ghcr.io/drshirmardi/mana-go
app_dir=${MANA_INSTALL_DIR:-/opt/mana-go}
repo_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)
action=${1:-}
stage=
new_env=

die() {
  printf 'Error: %s\n' "$*" >&2
  exit 1
}

cleanup() {
  if [[ -n $stage && -d $stage && $stage == "$(dirname -- "$app_dir")"/.mana-go-install.* ]]; then
    rm -rf -- "$stage"
  fi
  if [[ -n $new_env ]]; then
    rm -f -- "$new_env"
  fi
}
trap cleanup EXIT

usage() {
  printf 'Usage: bash deploy/install.sh [install|update|start|status]\n'
}

if [[ $action == -h || $action == --help ]]; then
  usage
  exit 0
fi
[[ $# -eq 1 ]] || { usage >&2; exit 1; }
case $action in
  install|update|start|status) ;;
  *) usage >&2; exit 1 ;;
esac
[[ $app_dir == /* && $app_dir != / && $app_dir != */ ]] || die 'MANA_INSTALL_DIR must be an absolute directory path.'
[[ ${EUID:-$(id -u)} -eq 0 ]] || die 'Run this installer as root.'
command -v docker >/dev/null || die 'Docker is required.'
docker compose version >/dev/null 2>&1 || die 'Docker Compose is required.'
command -v flock >/dev/null || die 'flock is required.'
exec 9>/run/lock/mana-go-installer.lock
flock -n 9 || die 'Another Mana Go installer operation is running.'

compose_at() {
  local directory=$1
  shift
  env -u MANA_IMAGE -u MANA_HOST_PORT -u MANA_DOMAIN -u COMPOSE_PROFILES \
    docker compose --project-name mana-go --project-directory "$directory" \
    --env-file "$directory/.env" -f "$directory/compose.yml" "$@"
}

wait_for_api() {
  local container status attempt
  for ((attempt=1; attempt<=60; attempt++)); do
    container=$(compose_at "$app_dir" ps -q mana-api)
    if [[ -n $container ]]; then
      status=$(docker inspect --format '{{.State.Health.Status}}' "$container" 2>/dev/null || true)
      [[ $status != healthy ]] || return 0
    fi
    sleep 2
  done
  return 1
}

set_image() {
  local input=$1 output=$2 image=$3
  awk -v image="$image" '
    /^MANA_IMAGE=/ { count++; print "MANA_IMAGE=" image; next }
    { print }
    END {
      if (count > 1) exit 1
      if (count == 0) print "MANA_IMAGE=" image
    }
  ' "$input" > "$output"
}

if [[ $action == start || $action == status ]]; then
  [[ -f $app_dir/.env && -f $app_dir/compose.yml ]] || die 'Mana Go is not installed.'
  if [[ $action == status ]]; then
    compose_at "$app_dir" ps
  else
    compose_at "$app_dir" up -d --no-build
    wait_for_api || die 'API did not become healthy. Check Docker Compose logs.'
    printf 'Mana Go is healthy.\n'
  fi
  exit 0
fi

command -v git >/dev/null || die 'Git is required.'
command -v python3 >/dev/null || die 'Python 3 is required.'
[[ $(uname -m) == x86_64 ]] || die 'The published image targets linux/amd64.'
repo_git() {
  git -c "safe.directory=$repo_dir" -C "$repo_dir" "$@"
}
[[ $(repo_git branch --show-current) == mana-go ]] || die 'Use a checkout of the mana-go branch.'
[[ -z $(repo_git status --porcelain --untracked-files=normal) ]] || die 'The checkout must be clean so the image and snapshot match.'
commit=$(repo_git rev-parse --verify HEAD)
[[ $commit =~ ^[0-9a-f]{40}$ ]] || die 'Could not resolve the checkout commit.'
image="$image_name:sha-$commit"

if [[ $action == install ]]; then
  [[ ! -e $app_dir && ! -L $app_dir ]] || die "$app_dir already exists. Use start, status or update."
  [[ -z $(docker ps -aq --filter label=com.docker.compose.project=mana-go) ]] ||
    die 'A Compose project named mana-go already exists. Nothing was changed.'
else
  [[ -f $app_dir/.env && -f $app_dir/compose.yml && -f $app_dir/data/database/mana.sqlite ]] ||
    die 'An existing Mana Go installation was not found.'
fi

python3 "$repo_dir/backend/scripts/verify-seed.py" "$repo_dir/backend/seed"
printf 'Pulling %s\n' "$image"
docker pull "$image" || die 'Image unavailable. Check the Actions run for this commit and registry access.'

if [[ $action == install ]]; then
  parent=$(dirname -- "$app_dir")
  mkdir -p -- "$parent"
  stage=$(mktemp -d "$parent/.mana-go-install.XXXXXX")
  cp -- "$repo_dir/deploy/compose.yml" "$stage/compose.yml"
  cp -- "$repo_dir/backend/Caddyfile" "$stage/Caddyfile"
  if [[ -n ${MANA_ENV_FILE:-} ]]; then
    [[ -f $MANA_ENV_FILE && -r $MANA_ENV_FILE ]] || die 'MANA_ENV_FILE is not readable.'
    cp -- "$MANA_ENV_FILE" "$stage/.env"
  else
    [[ -t 0 && -t 1 ]] || die 'Set MANA_ENV_FILE for a non-interactive installation.'
    cp -- "$repo_dir/backend/.env.example" "$stage/.env"
    printf '\nMANA_HOST_PORT=8080\nMANA_DOMAIN=api.mana-app.ir\n# COMPOSE_PROFILES=caddy\n' >> "$stage/.env"
    editor=${EDITOR:-vi}
    command -v "$editor" >/dev/null || die 'Set EDITOR to an available editor or provide MANA_ENV_FILE.'
    printf 'Edit the Mana configuration, then save and close the editor.\n'
    "$editor" "$stage/.env"
  fi
  set_image "$stage/.env" "$stage/.env.pinned" "$image" || die 'Duplicate MANA_IMAGE settings.'
  mv -f -- "$stage/.env.pinned" "$stage/.env"
  chmod 600 "$stage/.env"
  mkdir -- "$stage/data"
  cp -a -- "$repo_dir/backend/seed/database" "$repo_dir/backend/seed/media" "$stage/data/"
  chown -R 10001:10001 "$stage/data"
  compose_at "$stage" config --quiet || die 'Invalid Compose configuration.'
  mv -- "$stage" "$app_dir"
  stage=
  compose_at "$app_dir" up -d --no-build || die "Startup failed. Configuration and data remain in $app_dir."
  wait_for_api || die "API did not become healthy. Check logs in $app_dir."
  printf 'Mana Go is healthy. Data: %s/data\n' "$app_dir"
  exit 0
fi

old_image=$(awk '/^MANA_IMAGE=/ { count++; value=substr($0, 12) } END { if (count != 1 || value == "") exit 1; print value }' "$app_dir/.env") ||
  die 'The installed MANA_IMAGE setting is missing or duplicated.'
docker image inspect "$old_image" >/dev/null 2>&1 || docker pull "$old_image" ||
  die 'The previous image is unavailable for rollback.'
printf 'Backing up the live SQLite database...\n'
compose_at "$app_dir" exec -T mana-api /app/mana-server backup ||
  die 'Database backup failed. Update stopped.'

config_backup=$(mktemp -d "$app_dir/config-before-XXXXXX")
cp -- "$app_dir/.env" "$app_dir/compose.yml" "$app_dir/Caddyfile" "$config_backup/"
new_env=$(mktemp "$app_dir/.env.XXXXXX")
set_image "$app_dir/.env" "$new_env" "$image" || die 'Duplicate MANA_IMAGE settings.'

restore_config() {
  cp -- "$config_backup/.env" "$config_backup/compose.yml" "$config_backup/Caddyfile" "$app_dir/"
}

if ! cp -- "$repo_dir/deploy/compose.yml" "$app_dir/compose.yml" ||
   ! cp -- "$repo_dir/backend/Caddyfile" "$app_dir/Caddyfile" ||
   ! mv -f -- "$new_env" "$app_dir/.env"; then
  restore_config
  die "Could not apply configuration. Previous files are in $config_backup."
fi
new_env=
if ! compose_at "$app_dir" config --quiet ||
   ! compose_at "$app_dir" up -d --no-build ||
   ! wait_for_api; then
  printf 'Update failed. Restoring the previous image configuration.\n' >&2
  restore_config
  compose_at "$app_dir" up -d --no-build || true
  die "Check service logs and the database backup before retrying. Previous configuration is in $config_backup."
fi
printf 'Mana Go is healthy on %s. Live data was retained.\n' "$image"
