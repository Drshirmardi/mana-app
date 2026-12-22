#!/usr/bin/env python3
"""Verify the SQLite snapshot and its referenced media without changing them."""

import argparse
import contextlib
import hashlib
import pathlib
import sqlite3


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=pathlib.Path)
    root = parser.parse_args().directory.resolve()
    database = root / "database" / "mana.sqlite"
    if not database.is_file():
        parser.error("database/mana.sqlite is missing")

    with contextlib.closing(sqlite3.connect(database.as_uri() + "?mode=ro", uri=True)) as db:
        if db.execute("PRAGMA integrity_check").fetchone()[0] != "ok":
            raise SystemExit("SQLite integrity check failed")
        if db.execute("PRAGMA foreign_key_check").fetchone():
            raise SystemExit("SQLite foreign key check failed")
        assets = db.execute("SELECT fileName, sha256, size FROM MediaAssets").fetchall()

    for name, digest, size in assets:
        if not name or pathlib.Path(name).name != name or "\\" in name:
            raise SystemExit("Invalid media filename")
        path = root / "media" / name
        if path.is_symlink() or not path.is_file() or path.stat().st_size != size:
            raise SystemExit(f"Missing or incorrectly sized media: {name}")
        checksum = hashlib.sha256()
        with path.open("rb") as source:
            for chunk in iter(lambda: source.read(1024 * 1024), b""):
                checksum.update(chunk)
        if checksum.hexdigest() != digest:
            raise SystemExit(f"Media checksum mismatch: {name}")

    print(f"SQLite and {len(assets)} media files verified")


if __name__ == "__main__":
    main()
