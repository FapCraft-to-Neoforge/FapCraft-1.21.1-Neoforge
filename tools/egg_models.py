from pathlib import Path

root = Path(r"C:\Users\iss52\Desktop\port CHM\chm-fapcraft\src\main\resources\assets\sexmod\models\item")
root.mkdir(parents=True, exist_ok=True)
model = '{"parent":"minecraft:item/template_spawn_egg"}\n'
ids = ["jenny", "ellie", "bia", "bee", "allie", "luna", "slime", "galath", "manglelie", "kobold", "goblin"]
for item_id in ids:
    (root / f"{item_id}_spawn_egg.json").write_text(model, encoding="utf-8")
print("eggs", len(list(root.glob("*.json"))))
