import re

path = r'app/src/main/java/com/example/compose_clean_architecture/core/remote_config/DefaultPacksJson.kt'
with open(path, 'r', encoding='utf-8') as f:
    d = f.read()

d = re.sub(r'[\r\n]+\s*"primaryColorHex":\s*"#[A-Fa-f0-9]+",', '', d)
d = re.sub(r'[\r\n]+\s*"secondaryColorHex":\s*"#[A-Fa-f0-9]+",', '', d)

with open(path, 'w', encoding='utf-8') as f:
    f.write(d)
