#!/usr/bin/env python3
"""Exercise backup and restore locally with an isolated GPG key and fake SSH transport."""

import os
import pathlib
import shutil
import sqlite3
import subprocess
import sys
import tempfile


def run(args, **kwargs):
    return subprocess.run(args, check=True, **kwargs)


def main():
    if len(sys.argv) != 2:
        raise SystemExit("Usage: rehearse-backup.py <mana-server-binary>")
    binary = pathlib.Path(sys.argv[1]).resolve(strict=True)
    backend = pathlib.Path(__file__).resolve().parent.parent
    with tempfile.TemporaryDirectory(prefix="mana-backup-rehearsal-") as temporary:
        root = pathlib.Path(temporary)
        deployment = root / "deployment"
        scripts = deployment / "scripts"
        tools = root / "bin"
        gpg_home = root / "gnupg"
        for directory in (scripts, tools, gpg_home):
            directory.mkdir(parents=True, mode=0o700)
        for name in ("backup.sh", "restore.sh"):
            shutil.copy2(backend / "scripts" / name, scripts / name)
        for name in ("compose.yml", "Caddyfile"):
            shutil.copy2(backend / name, deployment / name)
        (deployment / ".env").write_text("MANA_ENVIRONMENT=development\n")
        for name in ("content", "media", "releases"):
            directory = deployment / "data" / name
            directory.mkdir(parents=True)
            (directory / "sample.txt").write_text(name)

        # Only the transport and Compose invocation are substituted. The SQLite
        # backup, archive, encryption, decryption and restore run normally.
        (tools / "docker").write_text('#!/bin/sh\nexec "$MANA_TEST_BINARY" backup\n')
        (tools / "ssh").write_text("#!/bin/sh\nexit 0\n")
        (tools / "rsync").write_text(
            '#!/usr/bin/env python3\nimport os, pathlib, shutil, sys\n'
            'destination=pathlib.Path(os.environ["MANA_TEST_REMOTE"])/sys.argv[-1].rstrip("/").split("/")[-1]\n'
            'destination.mkdir(parents=True, exist_ok=True)\nshutil.copy2(sys.argv[-2], destination)\n'
        )
        for tool in tools.iterdir():
            tool.chmod(0o700)
        env = os.environ.copy()
        env.update({
            "PATH": str(tools) + os.pathsep + env["PATH"],
            "GNUPGHOME": str(gpg_home),
            "MANA_ENVIRONMENT": "development",
            "MANA_DATA_DIR": str(deployment / "data"),
            "MANA_TEST_BINARY": str(binary),
            "MANA_TEST_REMOTE": str(root / "remote"),
            "MANA_BACKUP_RECIPIENT": "Mana Rehearsal <rehearsal@example.invalid>",
            "MANA_BACKUP_DEST": "test@invalid:/backups",
        })
        run(["gpg", "--batch", "--passphrase", "", "--quick-generate-key",
             env["MANA_BACKUP_RECIPIENT"], "default", "default", "1d"],
            env=env, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        run([str(binary), "backup"], env=env, stdout=subprocess.DEVNULL)
        database = deployment / "data" / "database" / "mana.sqlite"
        with sqlite3.connect(database) as db:
            db.execute("INSERT INTO AppEntitlements VALUES(?,?,?,?)",
                       ("09120000000", "2026-01-01 00:00:00", "2027-01-01 00:00:00", "2026-01-01 00:00:00"))
        run(["sh", str(scripts / "backup.sh")], cwd=deployment, env=env)
        archives = list((root / "remote" / "daily").glob("*.gpg"))
        if len(archives) != 1:
            raise RuntimeError("Expected one encrypted daily backup")
        restored = root / "restored"
        run(["sh", str(scripts / "restore.sh"), str(archives[0]), str(restored)], env=env)
        with sqlite3.connect(restored / "data" / "database" / "mana.sqlite") as db:
            if db.execute("PRAGMA integrity_check").fetchone()[0] != "ok":
                raise RuntimeError("Restored SQLite integrity check failed")
            if db.execute("SELECT COUNT(*) FROM AppEntitlements WHERE phone=?", ("09120000000",)).fetchone()[0] != 1:
                raise RuntimeError("Restored entitlement is missing")
        for name in ("content", "media", "releases"):
            if (restored / "data" / name / "sample.txt").read_text() != name:
                raise RuntimeError("Restored files differ")
        for name in (".env", "compose.yml", "Caddyfile"):
            if (restored / name).read_bytes() != (deployment / name).read_bytes():
                raise RuntimeError("Restored configuration differs")
        print("Encrypted backup and restore passed with local transport.")


if __name__ == "__main__":
    main()
