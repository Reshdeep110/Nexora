"""Initialize a local development configuration without overwriting existing credentials."""
import os
from pathlib import Path
from secrets import token_hex

root = Path(__file__).resolve().parents[1]
values = {"DB_PASSWORD": token_hex(24), "JWT_SECRET": token_hex(48),
          "APP_BOOTSTRAP_ADMIN_PASSWORD": token_hex(16)}
with os.fdopen(os.open(root / ".env", os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600), "w") as dest:
    for line in (root / ".env.example").read_text().splitlines():
        key = line.partition("=")[0]
        print(f"{key}={values[key]}" if key in values else line, file=dest)
print("Created .env. Store the generated admin login privately before clearing the bootstrap password.")
