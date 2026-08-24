import os

base = r'H:\object\lowcode-platform\frontend\src'
for root, dirs, files in os.walk(base):
    for f in files:
        if f.endswith('.vue'):
            path = os.path.join(root, f)
            with open(path, 'r', encoding='utf-8') as fp:
                content = fp.read()
            content = content.replace('lang="ts>', 'lang="ts">')
            with open(path, 'w', encoding='utf-8') as fp:
                fp.write(content)
print('Done')