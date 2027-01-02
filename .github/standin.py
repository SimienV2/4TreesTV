import json, time
from http.server import BaseHTTPRequestHandler, HTTPServer
n = {"c": 0}
tv = {"id": "den", "name": "Den TV", "ip_address": "10.9.9.9", "adb_port": 5555, "installed_version": "1.0.001",
      "pushes_allowed": True, "last_push": {"at": 1798820000, "version": "1.0.001", "ok": True, "text": "x"},
      "changed_at": {"name": 1798800000}}
class H(BaseHTTPRequestHandler):
    def out(self, code, o):
        b = json.dumps(o).encode(); self.send_response(code); self.send_header("Content-Length", str(len(b))); self.end_headers(); self.wfile.write(b)
    def go(self):
        l = int(self.headers.get("Content-Length") or 0); b = self.rfile.read(l).decode()
        print(self.command, self.path, "auth" if self.headers.get("Authorization") == "Bearer KEY1" else "noauth", self.headers.get("Content-Type"), b, flush=True)
        p = self.path.replace("/api/tv/v1", "")
        if p == "/pair": return self.out(201, {"code": "K7M-4QX", "secret": "s3", "expires_in": 600, "poll_seconds": 3})
        if p == "/pair/collect":
            n["c"] += 1
            return self.out(200, {"state": "waiting"} if n["c"] < 4 else {"state": "approved", "key": "KEY1", "tv": tv})
        if self.headers.get("Authorization") != "Bearer KEY1": return self.out(401, {"error": "no"})
        if self.command == "PATCH":
            d = json.loads(b); d.pop("changed_at", None); tv.update(d); return self.out(200, {"tv": tv, "ignored": []})
        self.out(200, tv)
    do_GET = do_POST = do_PATCH = go
    def log_message(self, *a): pass
HTTPServer(("0.0.0.0", 8772), H).serve_forever()
