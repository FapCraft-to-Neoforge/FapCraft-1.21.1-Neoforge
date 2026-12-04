import re
import urllib.request
import zipfile
from io import BytesIO

url = "https://jennysp.biz/download/file?v=2.7.4"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=60) as response:
    print("status", response.status, "type", response.headers.get("Content-Type"), "disp", response.headers.get("Content-Disposition"))
    data = response.read()
print("size", len(data), "zip", data[:2] == b"PK")
if data[:2] != b"PK":
    print(data[:300])
    raise SystemExit
jar = zipfile.ZipFile(BytesIO(data))
names = jar.namelist()
bad = [name for name in names if name.lower().endswith((".exe", ".dll", ".bat", ".ps1", ".vbs", ".js"))]
print("entries", len(names), "bad_ext", bad[:20])
url_re = re.compile(rb"https?://[A-Za-z0-9_.:/?#=&%~+-]{4,160}")
bad_re = re.compile(rb"(?i)(discord\.com/api/webhooks|cmd /c|powershell|youCanJustDeleteMe|accessToken|pastebin)")
urls = set()
hits = []
for name in names:
    if not name.endswith((".class", ".json", ".toml", ".txt", ".mcmeta", ".cfg")):
        continue
    if jar.getinfo(name).file_size > 2_000_000:
        continue
    blob = jar.read(name)
    for match in url_re.findall(blob):
        urls.add(match.decode("ascii", "replace"))
    for match in bad_re.finditer(blob):
        hits.append(name + " :: " + match.group().decode("ascii", "replace"))
print("urls")
for item in sorted(urls):
    print(" ", item)
print("hits", len(hits))
for item in hits[:30]:
    print(" ", item)
