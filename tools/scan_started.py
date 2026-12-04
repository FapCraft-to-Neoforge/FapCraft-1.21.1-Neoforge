import re
import urllib.request

url = "https://jennysp.biz/download/started?v=2.7.4"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=20) as response:
    text = response.read().decode("utf-8", "replace")
print("len", len(text))
for match in re.findall(r'(?:href|src|action)="([^"]+)"', text):
    if any(part in match.lower() for part in ("jar", "file", "cdn", "download", "github", "storage", "blob")):
        print(match)
print("--- scripts ---")
for match in re.findall(r"https?://[^\"'\s]+", text):
    if "icon" in match or "font" in match or "css" in match:
        continue
    print(match[:180])
