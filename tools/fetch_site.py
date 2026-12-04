import urllib.request

req = urllib.request.Request(
    "https://jennysp.biz/resources",
    headers={"User-Agent": "Mozilla/5.0"},
)
try:
    with urllib.request.urlopen(req, timeout=25) as response:
        data = response.read(250000)
        print("status", response.status)
        print("final", response.geturl())
        print(data.decode("utf-8", "replace")[:6000])
except Exception as error:
    print(type(error).__name__, error)
