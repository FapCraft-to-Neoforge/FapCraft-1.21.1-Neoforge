import re
import urllib.request
import zipfile
from io import BytesIO

url = "https://jennysp.biz/download/file?v=2.7.4"
req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
with urllib.request.urlopen(req, timeout=60) as response:
    data = response.read()
jar = zipfile.ZipFile(BytesIO(data))
wanted = [
    "ru/AtomoV/sexmod/k/PornWarningSubprocess.class",
    "ru/AtomoV/sexmod/k/k.class",
    "ru/AtomoV/sexmod/j/c/e.class",
    "ru/AtomoV/sexmod/j/c/b/g.class",
    "ru/AtomoV/sexmod/f/a/a/h.class",
]
string_re = re.compile(rb"[\x20-\x7e]{6,}")
for name in wanted:
    blob = jar.read(name)
    strings = [match.group().decode("ascii") for match in string_re.finditer(blob)]
    print("====", name)
    for item in strings:
        if any(part in item.lower() for part in ("http", "cmd", "bat", "del ", "runtime", "process", "token", "discord", "powershell", "java", "mods")):
            print(" ", item)
