from pathlib import Path
import yaml

root = Path(r'D:\Java-project\henanshida\working files\decks\澄心医疗_项目答辩-0b7e8e6c')
main_path = root / '澄心医疗_项目答辩.pptd'
main = yaml.safe_load(main_path.read_text(encoding='utf-8'))
team_rel = 'pages/05_relay_team.page'
if team_rel not in main['pages']:
    main['pages'].insert(4, team_rel)

team_path = root / team_rel
page = yaml.safe_load(team_path.read_text(encoding='utf-8'))
for e in page['elements']:
    eid = e.get('elementId')
    c = e.get('content', {})
    if eid == 'kicker': c['text'] = 'TEAM MEMBERS / PROJECT RESPONSIBILITIES'
    elif eid == 'title': c['text'] = '团队分工：四位成员分别负责一个项目部分'
    elif eid == 'section': c['text'] = '团队分工'
    elif eid == 'speaker': c['text'] = '团队成员与分工'
    elif eid == 'collab':
        c['text'] = '汇报顺序：黎圆振 → 薛嘉祥 → 雷孙浩 → 王一多；回答问题时可按模块交由对应成员补充。'
    elif eid == 'team-table':
        e['columnWidths'] = [0.13,0.17,0.23,0.47]
        e['rows'] = [
            [{'text':'分工'},{'text':'姓名'},{'text':'学号'},{'text':'主要负责'}],
            [{'text':'成员 A','bold':True,'color':'#C46542'},{'text':'黎圆振','bold':True},{'text':'2428224201'},{'text':'后端架构、登录鉴权、角色权限、系统接口与统一异常处理'}],
            [{'text':'成员 B','bold':True,'color':'#C46542'},{'text':'薛嘉祥','bold':True},{'text':'2428824172'},{'text':'患者档案、医生排班、预约挂号、号源扣减、取消挂号与数据库事务'}],
            [{'text':'成员 C','bold':True,'color':'#C46542'},{'text':'雷孙浩','bold':True},{'text':'2428824033'},{'text':'管理后台布局、系统管理页面、挂号／排班／叫号／分诊页面与通用组件'}],
            [{'text':'成员 D','bold':True,'color':'#C46542'},{'text':'王一多','bold':True},{'text':'2428824012'},{'text':'患者门户、预约流程、本人挂号记录、AI 对话、医生推荐与流式输出'}]
        ]
team_path.write_text(yaml.safe_dump(page,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')

for n, rel in enumerate(main['pages'],1):
    p = root / rel
    data = yaml.safe_load(p.read_text(encoding='utf-8'))
    for e in data.get('elements',[]):
        if e.get('elementId') == 'num': e['content']['text'] = f'{n:02d}'
    p.write_text(yaml.safe_dump(data,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')
main_path.write_text(yaml.safe_dump(main,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')
print(f'inserted team page; total {len(main["pages"])} pages')
