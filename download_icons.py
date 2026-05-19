import urllib.request
import ssl
import os

path = r'F:\work\graduation\wechat-mini\images'
os.makedirs(path, exist_ok=True)

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

base = 'https://unpkg.com/@tabler/icons-png@latest/icons/outline/'

icons = [
    ('home.png', 'home.png'),
    ('home_active.png', 'home.png'),
    ('store.png', 'building-store.png'),
    ('store_active.png', 'building-store.png'),
    ('order.png', 'file-invoice.png'),
    ('order_active.png', 'file-invoice.png'),
    ('user.png', 'user.png'),
    ('user_active.png', 'user.png')
]

for local, remote in icons:
    url = base + remote
    try:
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req, context=ctx, timeout=15) as resp:
            data = resp.read()
            with open(os.path.join(path, local), 'wb') as f:
                f.write(data)
            print(f'OK: {local} ({len(data)} bytes)')
    except Exception as e:
        print(f'FAIL: {local} - {e}')