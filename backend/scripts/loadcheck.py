#!/usr/bin/env python3
"""Read-only staging load check for access and concurrent media downloads."""

import argparse
import concurrent.futures
import http.client
import json
import math
import os
import re
import threading
import time
import urllib.parse


def percentile95(values):
    return sorted(values)[max(0, math.ceil(len(values) * 0.95) - 1)] if values else None


def request(connection, path, token):
    started = time.monotonic()
    connection.request("GET", path, headers={"Authorization": "Bearer " + token})
    response = connection.getresponse()
    size = 0
    while chunk := response.read(64 * 1024):
        size += len(chunk)
    return response.status, size, (time.monotonic() - started) * 1000


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", default="http://127.0.0.1:8080")
    parser.add_argument("--seconds", type=float, default=15)
    args = parser.parse_args()
    origin = urllib.parse.urlsplit(args.base)
    token = os.environ.get("MANA_LOAD_TOKEN", "")
    images = [item.strip() for item in os.environ.get("MANA_LOAD_MEDIA_IDS", "").split(",") if item.strip()]
    if (origin.scheme not in ("http", "https") or not origin.hostname or origin.path not in ("", "/")
            or origin.username or origin.query or origin.fragment or not token or not images
            or any(not re.fullmatch(r"[a-f0-9]{32}", item) for item in images) or args.seconds <= 0):
        parser.error("Set a valid base origin, MANA_LOAD_TOKEN and comma-separated MANA_LOAD_MEDIA_IDS")
    connection_type = http.client.HTTPSConnection if origin.scheme == "https" else http.client.HTTPConnection

    def connect():
        return connection_type(origin.hostname, origin.port, timeout=15)

    access_path = "/products/teb-soozani/billing/access"
    baseline = []
    connection = connect()
    try:
        for _ in range(50):
            status, _, latency = request(connection, access_path, token)
            if status != 200:
                raise RuntimeError(f"Baseline access returned HTTP {status}")
            baseline.append(latency)
    finally:
        connection.close()
    baseline_p95 = percentile95(baseline)
    print(json.dumps({"baseline_access_p95_ms": round(baseline_p95, 2)}), flush=True)
    passed = True
    for workers in (10, 25, 50, 100):
        deadline = [0.0]
        barrier = threading.Barrier(workers, action=lambda: deadline.__setitem__(0, time.monotonic() + args.seconds))

        def worker(index):
            access, downloads, errors = [], [], []
            total_bytes = 0
            connection = connect()
            barrier.wait()
            try:
                while time.monotonic() < deadline[0]:
                    for kind, path in (("access", access_path), ("media", "/v1/media/" + images[index % len(images)])):
                        try:
                            status, size, latency = request(connection, path, token)
                            if status != 200:
                                errors.append(f"{kind} HTTP {status}")
                            elif kind == "access":
                                access.append(latency)
                            else:
                                downloads.append(latency)
                                total_bytes += size
                        except (OSError, http.client.HTTPException) as error:
                            errors.append(f"{kind} {type(error).__name__}")
                            connection.close()
                            connection = connect()
            finally:
                connection.close()
            return access, downloads, errors, total_bytes

        started = time.monotonic()
        with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as pool:
            results = list(pool.map(worker, range(workers)))
        elapsed = time.monotonic() - started
        access = [v for result in results for v in result[0]]
        downloads = [v for result in results for v in result[1]]
        errors = [v for result in results for v in result[2]]
        size = sum(result[3] for result in results)
        p95 = percentile95(access)
        delta = p95 - baseline_p95 if p95 is not None else None
        stage_passed = bool(access and downloads and not errors and delta <= 1000)
        passed = passed and stage_passed
        print(json.dumps({"users": workers, "access_requests": len(access), "downloads": len(downloads),
                          "access_p95_ms": round(p95, 2) if p95 is not None else None,
                          "access_delta_ms": round(delta, 2) if delta is not None else None,
                          "download_p95_ms": round(percentile95(downloads), 2) if downloads else None,
                          "download_bytes": size, "bytes_per_second": round(size / elapsed),
                          "elapsed_seconds": round(elapsed, 2), "errors": len(errors),
                          "error_types": sorted(set(errors)), "passed": stage_passed}), flush=True)
    raise SystemExit(0 if passed else 1)


if __name__ == "__main__":
    main()
