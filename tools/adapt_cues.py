from pathlib import Path

src = Path(r"C:\Users\iss52\Desktop\port CHM\wiarty-jenny-mod-26.3\src\client\java\com\trolmastercard\sexmod\client\CueSounds.java")
text = src.read_text(encoding="utf-8")
text = text.replace("package com.trolmastercard.sexmod.client;", "package com.chm.sexmod.client;")
text = text.replace(
    "import net.minecraft.resources.Identifier;\n",
    "import com.chm.sexmod.entity.GirlEntity;\nimport net.minecraft.resources.ResourceLocation;\n",
)
text = text.replace("Identifier.fromNamespaceAndPath", "ResourceLocation.fromNamespaceAndPath")
text = text.replace(
    "public static void play(Entity entity, String character, String cue)",
    "public static void play(GirlEntity entity, String cue)",
)
old = """        List<String> sounds = CUES.get(character + "|" + cue);
        if (sounds == null && "luna".equals(character)) sounds = CUES.get("cat|" + cue);"""
new = """        String character = entity.girlType().id;
        List<String> sounds = CUES.get(character + "|" + cue);
        if (sounds == null && "luna".equals(character)) sounds = CUES.get("cat|" + cue);"""
if old not in text:
    raise SystemExit("play() block not found")
text = text.replace(old, new, 1)
out = Path(r"C:\Users\iss52\Desktop\port CHM\chm-fapcraft\src\main\java\com\chm\sexmod\client\CueSounds.java")
out.write_text(text, encoding="utf-8")
print("wrote", out)
