from pathlib import Path
import yaml

root = Path(r'D:\Java-project\henanshida\working files\decks\澄心医疗_项目答辩-0b7e8e6c')
main_path = root / '澄心医疗_项目答辩.pptd'
main = yaml.safe_load(main_path.read_text(encoding='utf-8'))
# 删除原第 5 页
main['pages'] = [p for p in main['pages'] if p != 'pages/05_relay_team.page']
main['title'] = '澄心医疗智慧医疗管理平台——四部分接力答辩版'

replacements = [
    ('四人接力答辩  |  A → B → C → D', '四部分接力答辩  |  第一部分 → 第二部分 → 第三部分 → 第四部分'),
    ('开场与系统概览：成员 A', '开场与系统概览：第一部分'),
    ('开场主讲：成员 A', '开场与第一部分'),
    ('当前主讲：成员 A', '当前讲解：第一部分'),
    ('当前主讲：成员 B', '当前讲解：第二部分'),
    ('当前主讲：成员 C', '当前讲解：第三部分'),
    ('当前主讲：成员 D', '当前讲解：第四部分'),
    ('总结主讲：成员 D', '总结：第四部分'),
    ('成员 A', '第一部分'),
    ('成员 B', '第二部分'),
    ('成员 C', '第三部分'),
    ('成员 D', '第四部分'),
]

def walk(value):
    if isinstance(value, dict):
        for v in value.values(): walk(v)
    elif isinstance(value, list):
        for v in value: walk(v)
    # 字符串在父级处理

def replace_strings(value):
    if isinstance(value, dict):
        return {k: replace_strings(v) for k,v in value.items()}
    if isinstance(value, list):
        return [replace_strings(v) for v in value]
    if isinstance(value, str):
        for old,new in replacements: value = value.replace(old,new)
        return value
    return value

for number, rel in enumerate(main['pages'], 1):
    path = root / rel
    page = replace_strings(yaml.safe_load(path.read_text(encoding='utf-8')))
    for e in page.get('elements', []):
        eid = e.get('elementId')
        content = e.get('content', {})
        if eid == 'num': content['text'] = f'{number:02d}'
        if eid == 'member':
            section_labels = {
                'pages/06_A_divider.page':'第一部分',
                'pages/09_B_divider.page':'第二部分',
                'pages/13_C_divider.page':'第三部分',
                'pages/16_D_divider.page':'第四部分'
            }
            content['text'] = section_labels.get(rel, content.get('text'))
            content['fontSize'] = 32
            e['bounds'] = [58,119,170,44]
        if eid in {'en0','en1','en2','en3'}:
            labels = {'en0':'第一部分','en1':'第二部分','en2':'第三部分','en3':'第四部分'}
            content['text'] = labels[eid]
            content['fontSize'] = 17
            e['bounds'][2] = 175
        if eid == 'qa':
            content['text'] = '第四部分总结完毕，进入答辩提问'
            content['fontSize'] = 21
            e['bounds'] = [58,425,560,55]
        if eid == 'all':
            e['bounds'] = [58,490,600,20]
    path.write_text(yaml.safe_dump(page, allow_unicode=True, sort_keys=False, width=1000), encoding='utf-8')

main_path.write_text(yaml.safe_dump(main, allow_unicode=True, sort_keys=False, width=1000), encoding='utf-8')
print(f'updated {len(main["pages"])} pages')
