import re
import urllib.request

PAGES = [
    "https://jennysp.biz/",
    "https://jennysp.biz/download",
    "https://jennysp.biz/resources",
]
href = re.compile(r'href="([^"]+)"')
suspicious = re.compile(r"(discord\.com/api/webhooks|pastebin|ngrok|\.exe|\.bat|\.ps1|bit\.ly|raw\.githubusercontent)", re.I)

for url in PAGES:
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    try:
        with urllib.request.urlopen(req, timeout=20) as response:
            text = response.read(400000).decode("utf-8", "replace")
            print("OK", response.status, response.geturl(), "bytes", len(text))
    except Exception as error:
        print("FAIL", url, type(error).__name__, error)
        continue
    links = sorted(set(href.findall(text)))
    interesting = [link for link in links if any(part in link.lower() for part in ("github", "download", "jar", "mod", "discord", "wiki"))]
    print(" interesting", interesting[:30])
    hits = suspicious.findall(text)
    print(" suspicious", hits[:20])
