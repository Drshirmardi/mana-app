#!/usr/bin/env python3
"""Recover private media from matching rows in two restored MySQL backups.

The older schema must contain upload URLs and the newer schema the migrated
media URLs. Use a MySQL client configuration file for connection credentials.
"""
import argparse
import collections
import hashlib
import pathlib
import re
import shutil
import subprocess
import tempfile
import urllib.parse


OLD = re.compile(r'https?://[^/\s"\\]+/products/teb-soozani/upload/([^"\\\]\r\n]+?\.(?:jpg|jpeg|png|gif|webp))', re.I)
NEW = re.compile(r'https?://[^/\s"\\]+/products/teb-soozani/media/serve/([a-f0-9]{32})', re.I)
IDENTIFIER = re.compile(r'[A-Za-z0-9_]+\Z')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--mysql-config', required=True, type=pathlib.Path)
    parser.add_argument('--old-schema', required=True)
    parser.add_argument('--new-schema', required=True)
    parser.add_argument('--uploads', required=True, type=pathlib.Path)
    parser.add_argument('--output', type=pathlib.Path, help='New directory to create after validation')
    args = parser.parse_args()
    if not all(IDENTIFIER.fullmatch(s) for s in (args.old_schema, args.new_schema)):
        parser.error('Invalid schema name')
    command = ['mysql', '--defaults-extra-file=' + str(args.mysql_config), '--batch', '--raw', '--skip-column-names']

    def query(sql):
        return subprocess.run(command + ['-e', sql], check=True, capture_output=True,
                              text=True, encoding='utf-8').stdout.splitlines()

    schemas = (args.old_schema, args.new_schema)
    columns = collections.defaultdict(set)
    for line in query("SELECT TABLE_SCHEMA,TABLE_NAME,COLUMN_NAME FROM information_schema.COLUMNS "
                      f"WHERE TABLE_SCHEMA IN ('{schemas[0]}','{schemas[1]}') "
                      "AND DATA_TYPE IN ('char','varchar','tinytext','text','mediumtext','longtext')"):
        schema, table, column = line.split('\t')
        if IDENTIFIER.fullmatch(table) and IDENTIFIER.fullmatch(column):
            columns[table, column].add(schema)
    id_tables = set(query(f"SELECT TABLE_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='{schemas[1]}' AND COLUMN_NAME='id'"))
    pairs = collections.defaultdict(set)
    for (table, column), found in columns.items():
        if len(found) != 2 or table not in id_tables:
            continue
        sql = (f"SELECT HEX(n.`{column}`),HEX(o.`{column}`) FROM `{schemas[1]}`.`{table}` n "
               f"JOIN `{schemas[0]}`.`{table}` o ON n.id=o.id "
               f"WHERE n.`{column}` LIKE '%/media/serve/%' AND o.`{column}` LIKE '%/upload/%'")
        for line in query(sql):
            new, old = (bytes.fromhex(x).decode('utf-8').replace('\\/', '/') for x in line.split('\t'))
            ids, names = NEW.findall(new), OLD.findall(old)
            if not ids or len(ids) != len(names) or NEW.sub('<IMAGE>', new) != OLD.sub('<IMAGE>', old):
                raise ValueError(f'Unmatched content in {table}.{column}; review backups before recovery')
            for ident, name in zip(ids, names):
                pairs[ident.lower()].add(urllib.parse.unquote(name))

    assets = []
    for line in query(f'SELECT id,fileName,mimeType FROM `{schemas[1]}`.MediaAssets'):
        ident, filename, mime = line.split('\t')
        if len(pairs[ident]) != 1 or pathlib.Path(filename).name != filename or '\\' in filename:
            raise ValueError(f'Missing or ambiguous mapping for {ident}')
        name = next(iter(pairs[ident]))
        if pathlib.Path(name).name != name or '\\' in name:
            raise ValueError(f'Invalid original filename for {ident}')
        source = args.uploads / name
        data = source.read_bytes()
        actual = ('image/jpeg' if data.startswith(b'\xff\xd8\xff') else
                  'image/png' if data.startswith(b'\x89PNG\r\n\x1a\n') else '')
        if actual != mime:
            raise ValueError(f'MIME mismatch for {ident}')
        assets.append((source, filename, hashlib.sha256(data).digest()))
    if not assets or len({name for _, name, _ in assets}) != len(assets):
        raise ValueError('Empty asset list or duplicate destination filenames')
    if args.output:
        if args.output.exists():
            raise ValueError('Output directory already exists')
        args.output.parent.mkdir(parents=True, exist_ok=True)
        with tempfile.TemporaryDirectory(dir=args.output.parent) as temp:
            stage = pathlib.Path(temp) / 'media'
            stage.mkdir(mode=0o700)
            for source, filename, digest in assets:
                target = stage / filename
                shutil.copyfile(source, target)
                target.chmod(0o600)
                if hashlib.sha256(target.read_bytes()).digest() != digest:
                    raise ValueError('Copied file hash mismatch')
            stage.rename(args.output)
    print(f'Verified {len(assets)} original media files' + (' and copied them' if args.output else ''))


if __name__ == '__main__':
    main()
