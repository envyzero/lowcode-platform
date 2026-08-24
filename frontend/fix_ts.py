import os, re

base = r'H:\object\lowcode-platform\frontend\src'
fixed_count = 0
for root, dirs, files in os.walk(base):
    for f in files:
        if f.endswith('.vue'):
            path = os.path.join(root, f)
            with open(path, 'r', encoding='utf-8') as fp:
                content = fp.read()
            # 修复 lang="ts> 为 lang="ts">
            new_content = content.replace('lang="ts>', 'lang="ts">')
            if new_content != content:
                with open(path, 'w', encoding='utf-8') as fp:
                    fp.write(new_content)
                print('Fixed:', path)
                fixed_count += 1
print('Done, fixed:', fixed_count)