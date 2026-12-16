"""Skyruns local development server. Never expose this directly to the internet."""
import json
import re
import time
import uuid
from http.server import BaseHTTPRequestHandler, HTTPServer

active = {}


def heartbeat(data, now):
    key = str(uuid.UUID(data['install']))
    name = data['name']
    if not re.fullmatch(r'[A-Za-z0-9_-]{0,24}', name):
        raise ValueError('name')
    for old in [k for k, (_, expiry) in active.items() if expiry <= now]:
        del active[old]
    active[key] = (name, now + 150)
    return {'online': len(active)}


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path == '/v1/chat':
            return self.send_error(503, 'No AI backend configured')
        if self.path != '/v1/status':
            return self.send_error(404)
        try:
            size = int(self.headers.get('Content-Length', 0))
            if not 0 < size <= 1024:
                return self.send_error(413)
            data = json.loads(self.rfile.read(size))
            body = json.dumps(heartbeat(data, time.monotonic())).encode()
        except (ValueError, KeyError, TypeError, AttributeError):
            return self.send_error(400)
        self.send_response(200)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        self.wfile.write(body)


if __name__ == '__main__':
    HTTPServer(('127.0.0.1', 8787), Handler).serve_forever()
