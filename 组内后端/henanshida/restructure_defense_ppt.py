from pathlib import Path
import copy, yaml
import generate_defense_ppt as g

ROOT=g.ROOT
old=list(g.main['pages'])
new=[]

def reuse(old_index,num,speaker,section):
    src=ROOT/old[old_index-1]
    data=yaml.safe_load(src.read_text(encoding='utf-8'))
    for e in data['elements']:
        if e['elementId']=='num': e['content']['text']=f'{num:02d}'
        if e['elementId']=='section': e['content']['text']=section
    # visible speaker badge on content pages
    data['elements'] += [g.rect('speaker-badge',748,20,164,25,g.PALE),g.txt('speaker',748,25,164,15,speaker,10,g.TEAL,True,'center')]
    fn=f'pages/{num:02d}_relay.page'
    (ROOT/fn).write_text(yaml.safe_dump(data,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')
    new.append(fn)

def divider(num,member,title,subtitle,topics,time,next_member,color=g.TEAL):
    E=[g.rect('bg',0,0,g.W,g.H,color),g.rect('rust',0,0,15,g.H,g.RUST),g.txt('part',58,47,500,22,f'PART {num-4:02d}  /  TEAM RELAY',11,'#BFD0C7',True),g.txt('member',58,105,180,92,member,68,'#E9B49D',True),g.txt('title',245,113,650,55,title,34,g.WHITE,True),g.txt('subtitle',245,180,630,32,subtitle,18,'#D8E4DC'),g.line('line',58,257,840,1,'#688D83'),g.txt('topics-title',58,292,150,24,'本部分讲解内容',15,'#BFD0C7',True),g.txt('topics',58,336,660,90,topics,18,g.WHITE,False,lh=1.65),g.txt('time',760,290,135,30,time,18,'#E9B49D',True,'right'),g.txt('handoff',58,470,700,25,f'讲完本部分后，由成员 {next_member} 接续讲解',14,'#D8E4DC')]
    new.append(g.save(num,f'{member}_divider',E,'chapter',color))

# Intro A
cover=yaml.safe_load((ROOT/old[0]).read_text(encoding='utf-8'))
for e in cover['elements']:
    if e['elementId']=='meta':e['content']['text']='四人接力答辩  |  A → B → C → D\n建议总时长：12～15 分钟'
cover['elements'] += [g.rect('speaker-badge',52,465,210,27,'#2D615C'),g.txt('speaker',52,472,210,16,'开场与系统概览：成员 A',11,g.WHITE,True)]
fn='pages/01_cover.page';(ROOT/fn).write_text(yaml.safe_dump(cover,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8');new.append(fn)
reuse(2,2,'开场主讲：成员 A','开场 · 项目概览')
reuse(3,3,'开场主讲：成员 A','开场 · 项目概览')
reuse(4,4,'开场主讲：成员 A','开场 · 项目概览')
# speaking order based on old team table
team=yaml.safe_load((ROOT/old[11]).read_text(encoding='utf-8'))
for e in team['elements']:
    if e['elementId']=='title':e['content']['text']='四人接力：每人只讲自己的模块，按顺序自然交接'
    if e['elementId']=='kicker':e['content']['text']='SPEAKING ORDER / 12–15 MIN'
    if e['elementId']=='num':e['content']['text']='05'
    if e['elementId']=='section':e['content']['text']='答辩分工与顺序'
    if e['elementId']=='collab':e['content']['text']='建议节奏：A 约 4 分钟（含开场） → B 约 4 分钟 → C 约 2～3 分钟 → D 约 3 分钟'
    if e['elementId']=='team-table':
        e['rows'][0][2]['text']='上台后讲解内容';e['rows'][0][3]['text']='交接重点'
        e['rows'][1][2]['text']='项目概览、登录鉴权、系统接口与异常';e['rows'][1][3]['text']='“下面由 B 介绍业务与数据库”'
        e['rows'][2][2]['text']='数据库、预约扣号、取消与支付一致性';e['rows'][2][3]['text']='“下面由 C 展示管理端”'
        e['rows'][3][2]['text']='后台布局、管理页面、通用组件与联调';e['rows'][3][3]['text']='“下面由 D 展示患者端与 AI”'
        e['rows'][4][2]['text']='预约流程、本人记录、AI 推荐与流式输出';e['rows'][4][3]['text']='回到总结并进入老师提问'
team['elements'] += [g.rect('speaker-badge',748,20,164,25,g.PALE),g.txt('speaker',748,25,164,15,'成员 A 说明分工',10,g.TEAL,True,'center')]
fn='pages/05_relay_team.page';(ROOT/fn).write_text(yaml.safe_dump(team,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8');new.append(fn)

# A
# divider actual part number computed = 2 due num-4; fix texts after creation below if needed
divider(6,'A','后端与系统管理','先把身份、权限和系统基础能力讲清楚','01  登录鉴权与三类身份跳转\n02  角色菜单、系统接口与统一异常','约 2 分钟','B')
reuse(5,7,'当前主讲：成员 A','成员 A · 后端与系统管理')
E=g.base('系统接口采用统一分层，异常响应保持一致的格式','成员 A / SYSTEM FOUNDATION',8,'成员 A · 后端与系统管理')
E += [g.txt('lead',48,137,810,42,'Controller 接收请求，Service 承载业务，Mapper 访问数据库；前端只处理统一响应结构。',19,g.TEAL,True)]
# request pipeline
pipeline=[('前端请求','Axios 自动携带\nAuthorization'),('Controller','参数接收\n身份与权限校验'),('Service','系统管理规则\n增删改查与组装'),('Mapper / DB','MyBatis-Flex\nPostgreSQL')]
for j,(t,s) in enumerate(pipeline):
    x=48+j*219
    E += g.node(f'p{j}',x,206,176,84,t,s,g.RUST if j==1 else g.TEAL)
    if j<3:E.append(g.line(f'pa{j}',x+178,247,38,1,g.SAGE,2,True))
E += [g.txt('api-title',48,339,220,26,'系统管理接口范围',18,g.INK,True),g.txt('api',48,379,380,78,'科室 / 医护 / 职称\n角色 / 菜单 / 字典\n角色授权与菜单树维护',16,g.INK,False,lh=1.5),g.vline('split',469,342,113,g.TEAL,3),g.txt('result-title',512,339,240,26,'统一响应与异常',18,g.INK,True),g.txt('result',512,379,390,76,'成功：Result.success(content)\n失败：Result.fail(message)\n@RestControllerAdvice 捕获未处理异常',14,g.INK,False,lh=1.5,font='Consolas'),g.rect('speaker-badge',748,20,164,25,g.PALE),g.txt('speaker',748,25,164,15,'当前主讲：成员 A',10,g.TEAL,True,'center')]
new.append(g.save(8,'A_interfaces',E))

# B
divider(9,'B','后端业务与数据库','围绕一次挂号，说明数据如何保持一致','01  数据库表与核心业务关系\n02  原子扣号、防重复与事务回滚\n03  取消挂号、支付处理与号源回补','约 4 分钟','C')
reuse(6,10,'当前主讲：成员 B','成员 B · 后端业务与数据库')
reuse(7,11,'当前主讲：成员 B','成员 B · 后端业务与数据库')
reuse(8,12,'当前主讲：成员 B','成员 B · 后端业务与数据库')

# C
divider(13,'C','管理端前端','把后端能力转化为清晰、可复用的管理页面','01  管理后台布局与角色菜单\n02  挂号、排班、分诊、叫号页面\n03  查询、表格、弹窗与请求封装','约 2～3 分钟','D')
reuse(9,14,'当前主讲：成员 C','成员 C · 管理端前端')
E=g.base('通用组件与请求封装减少重复代码，也统一交互反馈','成员 C / REUSABLE FRONTEND',15,'成员 C · 管理端前端')
E += [g.txt('component-title',48,144,250,28,'页面组件的复用方式',20,g.INK,True),g.txt('component',48,190,370,198,'列表页：条件查询 + 分页表格\n编辑器：新增 / 编辑共用弹窗\n状态：字典映射 + 标签颜色\n操作：保存后关闭弹窗并刷新\n危险操作：确认后再提交\n布局：动态菜单 + RouterView',16,g.INK,False,lh=1.65),g.vline('split',455,145,276,g.TEAL,3),g.txt('axios-title',500,144,280,28,'Axios 统一请求链路',20,g.INK,True),g.txt('axios',500,190,390,145,'GET  → params\nPOST → FormData\n\n自动写入 Authorization\n统一判断 code == 200\n成功返回 content，失败显示 message',15,g.INK,False,lh=1.55,font='Consolas'),g.txt('value',500,375,400,54,'联调价值：页面只关注字段与交互， Token、参数格式和消息提示由公共模块处理。',15,g.RUST,True,lh=1.45),g.rect('speaker-badge',748,20,164,25,g.PALE),g.txt('speaker',748,25,164,15,'当前主讲：成员 C',10,g.TEAL,True,'center')]
new.append(g.save(15,'C_components',E))

# D
divider(16,'D','患者端与 AI','沿患者操作顺序，展示预约与智能就医导航','01  患者首页、三步预约与本人记录\n02  真实医生与排班约束下的 AI 推荐\n03  会话记忆与流式输出；随后总结项目','约 3 分钟','全体总结',g.TEAL)
reuse(10,17,'当前主讲：成员 D','成员 D · 患者端与 AI')
reuse(11,18,'当前主讲：成员 D','成员 D · 患者端与 AI')
reuse(13,19,'总结主讲：成员 D','项目总结 · 测试证据')
reuse(15,20,'总结主讲：成员 D','项目总结 · 后续规划')
# final handoff text
final=yaml.safe_load((ROOT/old[15]).read_text(encoding='utf-8'))
for e in final['elements']:
    if e['elementId']=='endtitle':e['content']['text']='四人协作，完成一套可演示的智慧医疗系统'
    if e['elementId']=='qa':e['content']['text']='成员 D 总结完毕，进入答辩提问'
final['elements'] += [g.txt('all',58,482,500,18,'回答问题时可按模块交由对应成员补充',12,'#BFD0C7')]
fn='pages/21_final.page';(ROOT/fn).write_text(yaml.safe_dump(final,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8');new.append(fn)

# Correct part labels on dividers
for idx,part in [(5,1),(8,2),(12,3),(15,4)]:
    p=ROOT/new[idx];d=yaml.safe_load(p.read_text(encoding='utf-8'))
    for e in d['elements']:
        if e['elementId']=='part':e['content']['text']=f'PART {part:02d}  /  TEAM RELAY'
    p.write_text(yaml.safe_dump(d,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')

g.main['title']='澄心医疗智慧医疗管理平台——四人接力答辩版'
g.main['pages']=new
(ROOT/'澄心医疗_项目答辩.pptd').write_text(yaml.safe_dump(g.main,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')
print(f'generated {len(new)} pages')
