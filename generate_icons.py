from PIL import Image, ImageDraw
import os
import base64

path = r'F:\work\graduation\wechat-mini\images'
os.makedirs(path, exist_ok=True)

def create_icon(name, color, size=81):
    img = Image.new('RGBA', (size, size), (255, 255, 255, 0))
    draw = ImageDraw.Draw(img)
    
    # 圆角背景
    draw.ellipse([4, 4, size-4, size-4], fill=color)
    
    # 画图标
    draw.ellipse([4, 4, size-4, size-4], fill=(100, 100, 100))
    
    if name == 'home':
        # 房子形状
        cx, cy = size//2, size//2
        points = [(cx-18, cy+5), (cx, cy-18), (cx+18, cy+5), (cx+18, cy+22), (cx-18, cy+22)]
        draw.polygon(points, fill='white')
        draw.rectangle([cx-8, cy+5, cx+8, cy+22], fill='white')
    elif name == 'store':
        # 商店
        cx, cy = size//2, size//2
        draw.rectangle([cx-20, cy-10, cx+20, cy+22], fill='white')
        draw.polygon([(cx-22, cy-10), (cx, cy-25), (cx+22, cy-10)], fill='white')
        draw.rectangle([cx-12, cy+5, cx+12, cy+22], fill=color)
    elif name == 'order':
        # 订单/列表
        cx, cy = size//2, size//2
        draw.rectangle([cx-18, cy-22, cx+18, cy+22], fill='white', outline='white')
        draw.line([cx-14, cy-10, cx+14, cy-10], fill=color, width=3)
        draw.line([cx-14, cy+2, cx+14, cy+2], fill=color, width=3)
        draw.line([cx-14, cy+14, cx+8, cy+14], fill=color, width=3)
    elif name == 'user':
        # 用户
        cx, cy = size//2, size//2
        draw.ellipse([cx-12, cy-22, cx+12, cy+2], fill='white')
        draw.ellipse([cx-20, cy+2, cx+20, cy+22], fill='white')
    
    return img

icons = {
    'home': (150, 150, 150),
    'store': (150, 150, 150),
    'order': (150, 150, 150),
    'user': (150, 150, 150)
}

for name, color in icons.items():
    img = create_icon(name, color)
    img.save(os.path.join(path, f'{name}.png'))
    img.save(os.path.join(path, f'{name}_active.png'))

print('Icons created!')