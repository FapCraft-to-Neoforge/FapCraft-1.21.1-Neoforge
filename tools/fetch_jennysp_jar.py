import urllib.request
from pathlib import Path

url = "https://jennysp.biz/download/started?v=2.7.4"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=40) as response:
    info = response.info()
    print("status", response.status)
    print("final", response.geturl())
    print("type", info.get("Content-Type"))
    print("disp", info.get("Content-Disposition"))
    data = response.read(8)
    print("head", data[:8])
    rest = response.read()
    blob = data + rest
print("size", len(blob))
if blob[:2] == b"PK":
    out = Path(r"C:\Users\iss52\Desktop\port CHM\jennysp-scan.jar")
    out.write_bytes(blob)
    print("saved", out)
else:
    print(blob[:500].decode("utf-8", "replace"))
