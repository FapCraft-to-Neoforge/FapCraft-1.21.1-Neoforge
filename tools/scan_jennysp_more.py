import urllib.request
import zipfile
from io import BytesIO

url = "https://jennysp.biz/download/file?v=2.7.4"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=60) as response:
    data = response.read()
jar = zipfile.ZipFile(BytesIO(data))
needles = [b"java/lang/Runtime", b"ProcessBuilder", b"defineClass", b"URLClassLoader", b"powershell", b"cmd.exe", b"discord.com/api"]
found = {needle.decode(): [] for needle in needles}
for name in jar.namelist():
    if not name.endswith(".class") or jar.getinfo(name).file_size > 2_000_000:
        continue
    blob = jar.read(name)
    for needle in needles:
        if needle in blob:
            found[needle.decode()].append(name)
for key, names in found.items():
    print(key, len(names))
    for item in names[:8]:
        print(" ", item)
