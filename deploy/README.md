# Mana Go deployment

The workflow in .github/workflows/publish-mana-go.yml runs on pushes to
mana-go. It verifies the snapshot and publishes linux/amd64 images to GHCR as
ghcr.io/drshirmardi/mana-go:mana-go and
ghcr.io/drshirmardi/mana-go:sha-<commit>.

The image contains the server and migration binaries. The SQLite database and
media are kept outside the image in backend/seed in Git. The installer copies
them to the server's data directory on the first installation. The database
contains real user and payment records. Keep the repository and server data
private.

## Install

The server needs Docker with Compose, Git, Python 3 and flock. Use an amd64
server. Check that the Actions run for the commit has succeeded and that the
server can pull the GHCR package. Private packages require an authenticated
Docker session for the user running the installer.

~~~sh
git clone --branch mana-go --single-branch https://github.com/Drshirmardi/mana-app.git
cd mana-app
sudo bash deploy/install.sh install
~~~

The installer opens an editor for the production environment file. Set the
required application settings before saving. For unattended installation,
provide a complete environment file instead.

Use single quotes around values containing dollar signs in the Compose
environment file.

~~~sh
sudo env MANA_ENV_FILE=/path/to/mana.env bash deploy/install.sh install
~~~

The default installation directory is /opt/mana-go. The live database is
/opt/mana-go/data/database/mana.sqlite and media is under
/opt/mana-go/data/media. Compose mounts data into the API container.
MANA_HOST_PORT defaults to 8080 on the host's loopback interface.

If the server already has a web proxy, point the API domain to that local port.
For a dedicated server with ports 80 and 443 available, set
COMPOSE_PROFILES=caddy and MANA_DOMAIN=api.mana-app.ir in the environment file
to start the bundled Caddy service. MANA_PUBLIC_API_URL must match the public
API origin.

The installer pins the image to the checkout commit. Wait for its Actions
run to finish before installing or updating.

## Update and operate

~~~sh
git pull --ff-only origin mana-go
sudo bash deploy/install.sh update
sudo bash deploy/install.sh status
~~~

Update backs up the live SQLite database under data/backups, then changes the
image and deployment files. It keeps the live database and media. A failed
health check restores the previous deployment configuration and attempts to
start the previous image. Database migrations may already have run. Review the
backup and current schema before any manual database restore.

To restart the installed services after editing /opt/mana-go/.env, run
sudo bash deploy/install.sh start. The installer also accepts
MANA_INSTALL_DIR to choose a different absolute installation directory.

## Snapshot maintenance

The checked-in snapshot is the starting data for new installations. To create
a fresh snapshot from a local runtime directory, use
python backend/scripts/export-seed.py --data-dir <data-directory> --output <new-directory>.
Verify it with python backend/scripts/verify-seed.py <new-directory> before
replacing backend/seed and committing the result. Updating an existing
installation never replaces its live database with the snapshot.

## Android releases

The Android workflow publishes signed APKs to GitHub Releases. To make a
release available through the Go update endpoint, place the APK in
`/opt/mana-go/data/releases/` and set `MANA_ANDROID_APK_FILE`,
`MANA_ANDROID_VERSION_CODE` and `MANA_ANDROID_VERSION_NAME` in
`/opt/mana-go/.env`. Run `sudo bash deploy/install.sh start` from the
repository checkout to apply the configuration. The APK filename must match
`MANA_ANDROID_APK_FILE`.
