import re
import urllib.request

url = "https://jennysp.biz/download"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=20) as response:
    text = response.read(500000).decode("utf-8", "replace")
for match in re.findall(r'.{0,80}(?:\.jar|github\.com|gitlab).{0,80}', text, re.I):
    print(match.replace("\n", " ")[:200])
print("--- count jar", text.lower().count(".jar"))
