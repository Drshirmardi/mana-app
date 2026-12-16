#!/usr/bin/env python3
"""Rehearse Mana checkout against the separate payment gateway in mock mode."""

import contextlib
import hashlib
import http.server
import json
import os
import pathlib
import socket
import sqlite3
import ssl
import subprocess
import sys
import tempfile
import threading
import time
import urllib.error
import urllib.request


def port():
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        return sock.getsockname()[1]


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


def request(url, data=None, headers=None):
    req = urllib.request.Request(url, data=data, headers=headers or {})
    try:
        response = urllib.request.build_opener(NoRedirect).open(req, timeout=5)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        return response.status, response.headers, response.read()


@contextlib.contextmanager
def process(binary, env, log):
    with open(log, "wb") as output:
        child = subprocess.Popen([binary], env=env, stdout=output, stderr=output)
        try:
            yield child
        finally:
            child.terminate()
            try:
                child.wait(timeout=10)
            except subprocess.TimeoutExpired:
                child.kill()
                child.wait()


def wait_ready(child, url, log):
    for _ in range(150):
        if child.poll() is not None:
            break
        try:
            if request(url)[0] == 200:
                return
        except OSError:
            pass
        time.sleep(0.2)
    raise RuntimeError("Service failed to start: " + pathlib.Path(log).read_text())


@contextlib.contextmanager
def webhook_relay(api, cert, key):
    received = []

    class Relay(http.server.BaseHTTPRequestHandler):
        def do_POST(self):
            body = self.rfile.read(int(self.headers["Content-Length"]))
            headers = {name: self.headers[name] for name in
                       ("Content-Type", "X-Payment-Timestamp", "X-Payment-Signature")}
            status, _, _ = request(api + "/products/teb-soozani/billing/gateway-webhook", body, headers)
            received.append((body, headers))
            self.send_response(status)
            self.end_headers()

        def log_message(self, *_):
            pass

    server = http.server.ThreadingHTTPServer(("127.0.0.1", 0), Relay)
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain(cert, key)
    server.socket = tls.wrap_socket(server.socket, server_side=True)
    thread = threading.Thread(target=server.serve_forever, daemon=True)
    thread.start()
    try:
        yield f"https://127.0.0.1:{server.server_port}/webhook", received
    finally:
        server.shutdown()
        server.server_close()
        thread.join()


def main():
    if len(sys.argv) != 3:
        raise SystemExit("Usage: rehearse-gateway.py <mana-server> <payment-gateway>")
    mana, gateway = (str(pathlib.Path(arg).resolve(strict=True)) for arg in sys.argv[1:])
    with tempfile.TemporaryDirectory(prefix="mana-gateway-rehearsal-") as temp:
        root = pathlib.Path(temp)
        gp, mp = port(), port()
        while gp == mp:
            mp = port()
        origin = f"http://127.0.0.1:{gp}"
        api = f"http://127.0.0.1:{mp}"
        return_url = "https://api.mana-app.ir/products/teb-soozani/billing/return"
        key, secret = "k" * 32, "w" * 32
        # Do not inherit application credentials or production configuration.
        base = {"PATH": os.environ["PATH"], "HOME": str(root)}
        cert, private_key = root / "cert.pem", root / "key.pem"
        subprocess.run(["openssl", "req", "-x509", "-newkey", "rsa:2048", "-nodes",
                        "-keyout", str(private_key), "-out", str(cert), "-days", "1",
                        "-subj", "/CN=localhost", "-addext", "subjectAltName=IP:127.0.0.1"],
                       check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        me = dict(base, MANA_ENVIRONMENT="testing", MANA_DATA_DIR=str(root / "data"),
                  MANA_LISTEN_ADDR=f"127.0.0.1:{mp}", MANA_PAYMENT_ENABLED="true",
                  MANA_PAYMENT_PRICE_UNIT="IRR", MANA_GATEWAY_API_URL=origin + "/pay/api/v1/payments",
                  MANA_GATEWAY_API_KEY=key, MANA_GATEWAY_WEBHOOK_SECRET=secret,
                  MANA_GATEWAY_CHECKOUT_ORIGIN=origin, MANA_PAYMENT_RETURN_URL=return_url)
        with contextlib.ExitStack() as stack:
            webhook, received = stack.enter_context(webhook_relay(api, cert, private_key))
            ge = dict(base, GATEWAY_MODE="mock", GATEWAY_PUBLIC_ORIGIN=origin,
                      GATEWAY_LISTEN=f"127.0.0.1:{gp}", GATEWAY_DB_PATH=str(root / "gateway.sqlite"),
                      SSL_CERT_FILE=str(cert), GATEWAY_CLIENTS_JSON=json.dumps(
                          {"mana": {"apiKey": key, "returnUrl": return_url,
                                    "webhookUrl": webhook, "webhookSecret": secret}}))
            g = stack.enter_context(process(gateway, ge, root / "gateway.log"))
            m = stack.enter_context(process(mana, me, root / "mana.log"))
            wait_ready(g, origin + "/healthz", root / "gateway.log")
            wait_ready(m, api + "/health", root / "mana.log")
            token = "synthetic-rehearsal-token"
            with sqlite3.connect(root / "data/database/mana.sqlite") as db:
                db.execute("INSERT INTO ApiTokens(tokenHash,phone,createdAt,expiresAt) VALUES(?,?,datetime('now'),datetime('now','+1 day'))",
                           (hashlib.sha256(token.encode()).hexdigest(), "9120000000"))
                db.execute("UPDATE AppPlan SET price=100,durationDays=30,enabled=1 WHERE id=1")
            headers = {"Authorization": "Bearer " + token, "Idempotency-Key": "rehearsal-key-123456"}
            prefix = api + "/products/teb-soozani/billing/"
            status, _, body = request(prefix + "checkout", b"", headers)
            order = json.loads(body)
            if status != 202 or not order.get("checkout_url"):
                raise RuntimeError(f"Checkout failed: {status} {order}")
            status, _, body = request(prefix + "checkout", b"", headers)
            if status not in (200, 202) or json.loads(body)["order_id"] != order["order_id"]:
                raise RuntimeError(f"Checkout was not idempotent: {status} {body!r}")
            status, response_headers, _ = request(order["checkout_url"], b"")
            if status != 303 or "/pay/mock/" not in response_headers.get("Location", ""):
                raise RuntimeError("Gateway checkout did not start")
            status, _, _ = request(origin + response_headers["Location"], b"")
            if status != 303:
                raise RuntimeError("Mock payment failed")
            for _ in range(75):
                with sqlite3.connect(root / "data/database/mana.sqlite") as db:
                    processed = db.execute("SELECT COUNT(*) FROM ManaPaymentWebhookEvents WHERE processedAt IS NOT NULL").fetchone()[0]
                if processed and received:
                    break
                time.sleep(0.2)
            else:
                raise RuntimeError("Signed gateway webhook was not processed")
            for body, signed_headers in received:
                status, _, _ = request(prefix + "gateway-webhook", body, signed_headers)
                if status != 200:
                    raise RuntimeError(f"Duplicate webhook failed: {status}")
            payload = json.dumps({"order_id": order["order_id"]}).encode()
            for _ in range(2):
                status, _, body = request(prefix + "payment-status", payload, headers)
                result = json.loads(body)
                if status != 200 or result.get("status") != "success" or not result.get("active"):
                    raise RuntimeError(f"Settlement failed: {status} {result}")
            with sqlite3.connect(root / "data/database/mana.sqlite") as db:
                if db.execute("SELECT COUNT(*) FROM PaymentTransactions").fetchone()[0] != 1:
                    raise RuntimeError("Duplicate settlement")
        print("Gateway mock checkout, idempotency, signed webhook and settlement passed.")


if __name__ == "__main__":
    main()
