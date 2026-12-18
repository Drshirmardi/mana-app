#!/usr/bin/env python3
"""Export a consistent database and its media into a new seed directory."""

import argparse
import contextlib
import hashlib
import pathlib
import shutil
import sqlite3
import tempfile


def file_hash(path):
    digest = hashlib.sha256()
    with path.open("rb") as source:
        for chunk in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main():
    backend = pathlib.Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--data-dir", type=pathlib.Path, default=backend / "data")
    parser.add_argument("--output", type=pathlib.Path, default=backend / "seed")
    args = parser.parse_args()
    if args.output.exists():
        parser.error("output already exists, choose a new directory")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    source_db = (args.data_dir / "database" / "mana.sqlite").resolve()
    with tempfile.TemporaryDirectory(dir=args.output.parent) as temp:
        stage = pathlib.Path(temp) / "seed"
        (stage / "database").mkdir(parents=True)
        (stage / "media").mkdir()
        with contextlib.closing(sqlite3.connect(source_db.as_uri() + "?mode=ro", uri=True)) as source:
            with contextlib.closing(sqlite3.connect(stage / "database" / "mana.sqlite")) as target:
                source.backup(target)
                target.execute("PRAGMA journal_mode=DELETE")
                if target.execute("PRAGMA integrity_check").fetchone()[0] != "ok":
                    raise ValueError("database integrity check failed")
                if target.execute("PRAGMA foreign_key_check").fetchone():
                    raise ValueError("database foreign key check failed")
                assets = target.execute("SELECT fileName,sha256,size FROM MediaAssets").fetchall()
        for name, digest, size in assets:
            if not name or pathlib.Path(name).name != name or "/" in name or "\\" in name:
                raise ValueError("invalid media filename")
            original = args.data_dir / "media" / name
            if not original.is_file() or original.stat().st_size != size or file_hash(original) != digest:
                raise ValueError("media does not match the database")
            shutil.copyfile(original, stage / "media" / name)
        stage.rename(args.output)
    print(f"Exported database and {len(assets)} media records to {args.output}")


if __name__ == "__main__":
    main()
