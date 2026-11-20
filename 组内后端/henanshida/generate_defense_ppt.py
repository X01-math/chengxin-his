from pathlib import Path
import yaml

ROOT = Path(r'D:\Java-project\henanshida\答辩PPT')
PAGES = ROOT / 'pages'
PAGES.mkdir(parents=True, exist_ok=True)
W, H = 960, 540
BG = '#F5F2EB'; INK = '#172C2D'; TEAL = '#174E4B'; RUST = '#C46542'; SAGE = '#86A497'; MUTED = '#687978'; LINE = '#CBD2CB'; WHITE = '#FFFDF8'; PALE = '#E8ECE5'

def fill(c): return {'type':'solid','color':c}
def txt(i,x,y,w,h,s,size=18,color=INK,bold=False,align='left',valign='top',lh=1.2,font='Microsoft YaHei'):
    return {'elementId':i,'elementType':'text','bounds':[x,y,w,h],'content':{'text':s,'fontSize':size,'color':color,'bold':bold,'fontFamily':font,'lineHeight':lh,'align':[align,valign]}}
def rect(i,x,y,w,h,c=WHITE,border=None,r=0):
    d={'elementId':i,'elementType':'shape','bounds':[x,y,w,h],'shapeName':'roundRect' if r else 'rect','fill':fill(c)}
    if r: d['adjustments']=[r]
    if border: d['border']={'style':'solid','width':1,'color':border}
    return d
def line(i,x,y,w,h,c=LINE,width=1,arrow=False):
    d={'elementId':i,'elementType':'line','bounds':[x,y,w,h],'viewBox':[w,h],'points':f'0,{h/2} {w},{h/2}','curve':'sharp','border':{'style':'solid','width':width,'color':c}}
    if arrow: d['arrow']=[None,'stealth']
    return d
def vline(i,x,y,h,c=LINE,width=1):
    return {'elementId':i,'elementType':'line','bounds':[x,y,1,h],'viewBox':[1,h],'points':f'0,0 0,{h}','curve':'sharp','border':{'style':'solid','width':width,'color':c}}
def icon(i,x,y,w,h,name,c=TEAL):
    return {'elementId':i,'elementType':'icon','bounds':[x,y,w,h],'iconName':name,'fill':fill(c)}
def node(i,x,y,w,h,title,sub='',accent=TEAL):
    a=[rect(i+'bg',x,y,w,h,WHITE,LINE),rect(i+'bar',x,y,4,h,accent),txt(i+'t',x+15,y+12,w-25,24,title,16,INK,True)]
    if sub:a.append(txt(i+'s',x+15,y+41,w-25,h-47,sub,11,MUTED,False,lh=1.3))
    return a
def base(title,kicker,num,section='项目答辩'):
    a=[rect('bg',0,0,W,H,BG),txt('kicker',48,24,620,20,kicker.upper(),10,RUST,True),txt('title',48,52,820,50,title,30,INK,True),line('headline',48,112,864,1,LINE),txt('foot',48,510,350,15,'澄心医疗 · 智慧医疗管理平台',9,MUTED),txt('section',690,510,170,15,section,9,MUTED,False,'right'),txt('num',880,500,32,24,f'{num:02d}',14,RUST,True,'right')]
    return a

def save(n,name,elements,pageType='content',background=BG):
    p={'pageType':pageType,'background':fill(background),'elements':elements}
    fn=f'pages/{n:02d}_{name}.page'
    with open(ROOT/fn,'w',encoding='utf-8') as f: yaml.safe_dump(p,f,allow_unicode=True,sort_keys=False,width=1000)
    return fn
pages=[]

# 01 Cover
E=[rect('bg',0,0,W,H,BG),rect('left',0,0,586,H,TEAL),rect('rust',586,0,14,H,RUST),txt('tag',52,45,450,22,'SOFTWARE ENGINEERING · PROJECT DEFENSE',11,'#BFD0C7',True),txt('title',52,125,480,140,'澄心医疗\n智慧医疗管理平台',43,WHITE,True,lh=1.18),txt('sub',54,286,450,58,'门诊业务协同 × 患者在线服务 × AI 就医导航',19,'#DDE7DF',False,lh=1.4),line('coverline',54,375,420,1,'#688D83'),txt('meta',54,395,420,55,'四人项目小组  |  成员 A / B / C / D\n技术答辩 · 2026',14,'#DDE7DF',False,lh=1.5)]
# right visual workflow
E += [txt('r-k',644,46,250,20,'OUTPATIENT SERVICE MAP',10,RUST,True),txt('r-title',644,84,250,60,'从一次预约\n到一次就诊',28,INK,True,lh=1.2)]
for j,(lab,ic) in enumerate([('预约挂号','fas:calendar-check'),('分诊候诊','fas:clipboard-check'),('叫号就诊','fas:user-doctor'),('记录归档','fas:file-medical')]):
    y=172+j*72
    E += [icon(f'ci{j}',650,y,25,25,ic,TEAL),txt(f'ct{j}',692,y-1,160,28,lab,17,INK,True),txt(f'cn{j}',855,y,32,24,f'0{j+1}',12,RUST,True,'right')]
    if j<3:E.append(vline(f'cv{j}',662,y+32,32,SAGE,2))
E += [txt('cover-foot',644,486,245,18,'VUE 3  /  SPRING BOOT  /  AI',10,MUTED,True)]
pages.append(save(1,'cover',E,'cover'))

# 02
E=base('建设目标：让门诊信息在同一套业务规则中流转','01 项目背景与目标',2)
E += [txt('lead',48,139,780,45,'围绕患者、医护与管理员三类使用者，统一科室、医生、排班、挂号和就诊状态。',20,TEAL,True),txt('left-title',48,217,240,30,'需要解决的问题',18,INK,True),txt('left-body',48,260,250,160,'01  患者难以快速判断科室与医生\n\n02  排班、号源和挂号记录需要一致\n\n03  管理端与患者端必须严格隔离数据',16,INK,False,lh=1.35),vline('split',337,204,236,TEAL,3),txt('right-title',379,202,490,30,'项目交付范围',18,INK,True)]
for j,(n,t,s) in enumerate([('01','患者服务','在线选科室、医生与时段；查看本人记录'),('02','门诊协同','排班、挂号、分诊、叫号与就诊完成'),('03','智能导航','结合真实医生和未来排班流式推荐')]):
    y=249+j*70
    E += [txt(f'n{j}',379,y,38,26,n,14,RUST,True),txt(f't{j}',428,y,110,26,t,17,INK,True),txt(f's{j}',544,y,350,42,s,14,MUTED,False,lh=1.35)]
pages.append(save(2,'goals',E))

# 03 architecture
E=base('总体架构：前后端分离，数据与 AI 服务独立协作','02 系统设计',3)
E += [txt('layer1',48,138,100,24,'表现层',13,RUST,True)]
E += node('admin',165,132,220,72,'管理端前端','Vue 3 · Element Plus\n挂号 / 排班 / 分诊 / 叫号')
E += node('patient',405,132,220,72,'患者端前端','Vue 3 · Vue Router\n预约 / 记录 / AI 对话')
E += node('ext',645,132,220,72,'外部能力','大模型服务 · 支付宝\nOpenAI 兼容协议 / 当面付')
E += [txt('layer2',48,253,100,24,'应用层',13,RUST,True)]
E += node('controller',165,240,170,78,'Controller','REST 接口\n参数与身份校验')
E += node('service',355,240,170,78,'Service','业务规则\n事务与状态流转',RUST)
E += node('mapper',545,240,150,78,'Mapper','MyBatis-Flex\n条件查询与更新')
E += node('ai',715,240,150,78,'AI Service','LangChain4j\n流式输出与记忆',RUST)
E += [txt('layer3',48,371,100,24,'数据层',13,RUST,True)]
E += node('pg',165,355,250,74,'PostgreSQL','14 张业务与系统表\n唯一约束 · 索引 · JSONB')
E += node('redis',445,355,190,74,'Redis','AI 会话主存储\n消息窗口持久化')
E += node('vector',665,355,200,74,'pgvector','RAG 检索配置\nEmbedding Store')
for x in [275,515,755]: E.append(line(f'a{x}',x,205,1,25,SAGE,2,True))
for x in [250,440,620,790]: E.append(line(f'b{x}',x,319,1,26,SAGE,2,True))
E += [txt('note',165,455,700,30,'关键边界：患者身份由登录态解析，patientId 不接受前端传入；号源扣减在数据库内完成。',13,TEAL,True)]
pages.append(save(3,'architecture',E))

# 04 flow
E=base('业务流程：预约、支付、候诊与就诊状态相互衔接','02 系统设计',4)
steps=[('01','选择排班','科室 / 医生 / 日期'),('02','预约挂号','校验并原子扣号'),('03','挂号支付','MOCK / 支付宝'),('04','分诊候诊','生命体征与优先级'),('05','叫号就诊','过号 / 完成')]
for j,(n,t,s) in enumerate(steps):
    x=48+j*174
    E += [txt(f'sn{j}',x,157,45,24,n,14,RUST,True),txt(f'st{j}',x,194,145,28,t,19,INK,True),txt(f'ss{j}',x,233,145,42,s,13,MUTED,False,lh=1.35),rect(f'dot{j}',x+2,293,12,12,TEAL if j<3 else SAGE)]
    if j<4:E.append(line(f'arr{j}',x+20,293,145,1,SAGE,2,True))
E += [line('state-line',48,350,864,1,LINE),txt('state-title',48,375,150,24,'核心状态约束',16,INK,True),txt('state1',215,370,200,55,'挂号：1 待就诊\n　　　2 已完成 / 3 已取消',14,INK,False,lh=1.5),txt('state2',464,370,190,55,'队列：0 待叫号\n　　　1 叫号中 / 2 完成 / 3 过号',14,INK,False,lh=1.5),txt('state3',718,370,194,55,'支付：UNPAID → PAID\n　　　→ CLOSED / REFUNDED',13,INK,False,lh=1.5)]
pages.append(save(4,'workflow',E))

# 05 auth
E=base('成员 A：统一登录入口，按角色决定菜单与数据边界','03 核心实现',5,'成员 A · 后端与系统管理')
E += node('login',55,158,175,83,'登录校验','手机号 + 邮箱\n账号必须为启用状态')
E += node('token',294,158,175,83,'签发会话','随机 UUID Token\n8 小时有效期',RUST)
E += node('role',533,158,175,83,'身份判定','ADMIN / STAFF\nPATIENT')
E += node('menu',748,158,160,83,'前端跳转','管理后台或\n患者门户')
for x in [231,470,709]:E.append(line(f'ar{x}',x,198,60,1,SAGE,2,True))
E += [txt('rules-title',55,290,210,28,'系统管理能力',18,INK,True),txt('rules',55,332,355,120,'科室 / 医护 / 职称\n角色 / 菜单 / 字典\n统一 Result 响应与全局异常处理',16,INK,False,lh=1.55),vline('split',447,290,147,TEAL,3),txt('security-title',486,290,330,28,'患者端越权防护',18,INK,True),txt('security',486,332,415,110,'只有 PATIENT 角色且绑定 patientId 才能访问患者接口。\n本人记录、支付单、取消挂号均使用登录态中的患者主键过滤。',16,INK,False,lh=1.45)]
pages.append(save(5,'auth',E))

# 06 database
E=base('成员 B：14 张表支撑系统权限、门诊业务与 AI 记忆','03 核心实现',6,'成员 B · 后端业务与数据库')
# central ER
E += node('patient',48,155,160,67,'sys_patient','患者档案')
E += node('registration',284,145,210,88,'sys_registration','挂号单号 / 费用快照\n就诊日期 / 状态',RUST)
E += node('schedule',584,155,170,67,'sys_schedule','医生排班 / 号源')
E += node('doctor',754,275,158,67,'sys_user','医生与账号')
E += node('payment',284,286,210,67,'sys_payment','支付单 / 退款信息')
E += node('triage',48,286,160,67,'sys_triage','分诊记录')
E += node('queue',48,399,160,67,'sys_queue','候诊与叫号')
E += node('dept',584,399,170,67,'sys_dept / title','科室与职称')
for a in [('l1',209,188,74),('l2',495,188,88)]:E.append(line(a[0],a[1],a[2],a[3],1,SAGE,2,True))
E += [vline('l3',389,234,50,SAGE,2),line('l4',209,319,74,1,SAGE,2,True),vline('l5',128,354,43,SAGE,2),line('l6',669,223,1,178,SAGE,2)]
E += [txt('dbnotes',560,264,180,70,'唯一约束\n角色菜单组合\n医生 + 日期 + 时段\n支付单 + 挂号记录',13,MUTED,False,lh=1.45),txt('dbindex',790,380,120,82,'常用索引\n患者挂号\n排班日期\n队列与支付状态',12,MUTED,False,lh=1.45)]
pages.append(save(6,'database',E))

# 07 transaction
E=base('成员 B：条件 UPDATE 与事务共同保证号源不超卖','03 核心实现',7,'成员 B · 后端业务与数据库')
flow=[('校验排班','存在、启用、未过期'),('校验医生','医生档案可预约'),('防止重复','同人同医生同时段'),('原子扣号','booked_count < quota'),('写入记录','挂号 + 支付单同事务')]
for j,(t,s) in enumerate(flow):
    y=143+j*62
    E += [txt(f'n{j}',54,y,34,24,f'{j+1}',15,RUST,True),txt(f't{j}',99,y,120,25,t,17,INK,True),txt(f's{j}',225,y,225,38,s,13,MUTED),line(f'l{j}',99,y+38,350,1,LINE)]
E += [rect('codebg',503,145,409,178,'#1E3333'),txt('code',526,166,365,135,'UPDATE sys_schedule\nSET booked_count = booked_count + 1\nWHERE id = ?\n  AND booked_count < quota;',18,'#E8EEE8',False,lh=1.5,font='Consolas'),txt('code-cap',503,334,409,28,'影响行数 = 0：号源已满，预约失败',15,RUST,True),txt('rollback',503,387,409,70,'@Transactional(rollbackFor = Exception.class)\n扣号、挂号记录或支付单任一步失败，数据库事务整体回滚。',15,TEAL,True,lh=1.45)]
pages.append(save(7,'transaction',E))

# 08 payment
E=base('取消挂号不仅改状态，还要处理支付单并回补号源','03 核心实现',8,'成员 B · 后端业务与数据库')
E += [txt('start',53,155,160,28,'患者发起取消',20,INK,True),line('start-arrow',216,167,90,1,SAGE,2,True),txt('check',322,151,245,52,'校验本人归属 / 当前状态\n就诊日期不可早于今天',16,TEAL,True,lh=1.4),line('check-arrow',584,167,85,1,SAGE,2,True),txt('status',687,155,220,28,'挂号状态 → 已取消',20,RUST,True),line('split',53,226,855,1,LINE)]
E += [txt('unpaid-title',74,264,160,28,'未支付订单',18,INK,True),txt('unpaid',74,306,210,70,'必要时关闭支付宝交易\n本地支付单 → CLOSED',15,MUTED,False,lh=1.5),txt('paid-title',372,264,160,28,'已支付订单',18,INK,True),txt('paid',372,306,220,70,'支付宝订单执行退款\n本地支付单 → REFUNDED',15,MUTED,False,lh=1.5),txt('quota-title',680,264,160,28,'对应排班',18,INK,True),txt('quota',680,306,200,70,'按医生、日期、时段定位\nbooked_count 原子减 1',15,MUTED,False,lh=1.5),vline('v1',320,267,110,LINE),vline('v2',628,267,110,LINE),txt('result',74,425,805,32,'结果：挂号、支付、号源三类数据同步变化，避免“已取消但仍占号”。',18,TEAL,True)]
pages.append(save(8,'cancel',E))

# 09 admin UI
E=base('成员 C：以统一查询、表格与弹窗组织管理后台','04 界面与交互',9,'成员 C · 管理端前端')
# mock UI left
E += [rect('screen',48,143,570,320,WHITE,LINE),rect('screen-head',48,143,570,42,TEAL),txt('brand',68,154,180,20,'澄心医疗  /  管理后台',13,WHITE,True),txt('user',475,154,120,20,'管理员  ▾',11,'#D9E5DE',False,'right'),txt('page-title',72,205,200,25,'挂号管理',20,INK,True),rect('search',72,245,300,34,PALE),txt('searchtext',85,254,280,18,'患者姓名   挂号日期   状态',11,MUTED),rect('btn',503,245,88,34,RUST),txt('btntext',503,253,88,18,'＋ 挂号',11,WHITE,True,'center')]
for y in [299,335,371,407]:E.append(line(f'row{y}',72,y,515,1,LINE))
E += [txt('table',76,286,510,18,'挂号单号       患者       科室       医生       状态       操作',11,INK,True),txt('row1',76,315,510,18,'REG202611…     张*        内科       李医生     待就诊     编辑',10,MUTED),txt('row2',76,351,510,18,'REG202611…     王*        外科       陈医生     已完成       —',10,MUTED),txt('row3',76,387,510,18,'REG202611…     赵*        儿科       周医生     已取消       —',10,MUTED)]
E += [txt('ui-title',660,148,230,28,'页面与组件设计',20,INK,True),txt('ui-body',660,194,238,196,'• 动态菜单与角色路由\n• 通用条件查询、分页表格\n• 新增 / 编辑弹窗组件复用\n• 状态标签与危险操作确认\n• 响应式后台布局',15,INK,False,lh=1.65),txt('stack',660,418,238,36,'Vue 3 · Vue Router · Pinia\nElement Plus · Axios · SCSS',12,RUST,True,lh=1.4)]
pages.append(save(9,'admin-ui',E))

# 10 patient UI
E=base('成员 D：三步完成预约，支付与记录自然衔接','04 界面与交互',10,'成员 D · 患者端与 AI')
for j,(n,t,s) in enumerate([('1','选择科室','仅展示启用科室'),('2','选择医生','按日期聚合真实排班'),('3','选择时段','展示剩余号源并确认')]):
    x=48+j*286
    E += [txt(f'n{j}',x,143,40,35,n,25,RUST,True),txt(f't{j}',x+48,145,190,28,t,20,INK,True),txt(f's{j}',x+48,183,200,36,s,13,MUTED)]
    if j<2:E.append(line(f'ar{j}',x+234,160,43,1,SAGE,2,True))
E += [line('flowline',48,237,864,1,LINE),txt('after-title',48,266,230,26,'预约成功之后',18,INK,True),txt('after',48,306,360,105,'生成挂号记录与待支付订单\n支付成功后刷新排班号源\n患者首页显示近期就诊安排\n“我的挂号”仅返回本人数据',16,INK,False,lh=1.55),vline('split',452,270,156,TEAL,3),txt('empty-title',494,266,260,26,'异常与边界反馈',18,INK,True),txt('empty',494,306,405,105,'无排班：提示更换日期\n已约满：按钮禁用\n重复预约：返回明确原因\n取消支付：同步取消预约并释放号源',16,INK,False,lh=1.55)]
pages.append(save(10,'patient-booking',E))

# 11 AI
E=base('成员 D：真实医生数据进入上下文，Token 流逐段返回','04 界面与交互',11,'成员 D · 患者端与 AI')
ai=[('患者描述','症状 / 就诊需求'),('身份校验','患者权限 + 会话 ID'),('上下文组装','真实医生 + 未来排班'),('模型生成','LangChain4j / Kimi'),('流式渲染','fetch Reader 增量显示')]
for j,(t,s) in enumerate(ai):
    x=48+j*174
    E += [rect(f'box{j}',x,150,142,88,WHITE,LINE),txt(f't{j}',x+12,166,120,24,t,16,INK,True,'center'),txt(f's{j}',x+12,201,120,34,s,11,MUTED,False,'center',lh=1.35)]
    if j<4:E.append(line(f'ar{j}',x+144,193,28,1,RUST,2,True))
E += [txt('mem-title',48,286,200,26,'会话记忆与安全约束',18,INK,True),txt('mem',48,326,390,105,'• 每用户、每会话独立 memoryId\n• 最近 20 条消息窗口\n• Redis 主存储，PostgreSQL 保存快照\n• 不诊断、不开药、不编造医生\n• 急症优先提示 120 或急诊',15,INK,False,lh=1.55),vline('split',482,290,140,TEAL,3),txt('stream-title',525,286,220,26,'流式输出链路',18,INK,True),txt('stream',525,326,380,105,'TokenStream.onPartialResponse\n→ StreamingResponseBody 写出并 flush\n→ 浏览器 ReadableStream 逐段解码\n→ 更新聊天气泡并自动滚动',14,INK,False,lh=1.6,font='Consolas')]
pages.append(save(11,'ai',E))

# 12 team
E=base('四人分工：模块边界清晰，共用同一套接口与业务规则','05 团队协作',12)
E += [{'elementId':'team-table','elementType':'table','bounds':[48,142,864,304],'columnWidths':[0.08,0.22,0.33,0.37],'rowHeights':[0.16,0.21,0.21,0.21,0.21],'style':{'cellStyle':{'fontSize':13,'fontFamily':'Microsoft YaHei','color':INK,'border':[None,None,{'style':'solid','width':1,'color':LINE},None],'align':['left','middle'],'fill':fill(BG)},'firstRowStyle':{'bold':True,'fontSize':14,'color':TEAL,'fill':fill(PALE)}},'rows':[[{'text':'成员'},{'text':'主要负责'},{'text':'交付模块'},{'text':'答辩展示重点'}],[{'text':'A','bold':True,'color':RUST},{'text':'后端与系统管理'},{'text':'鉴权、角色跳转、系统接口、异常处理'},{'text':'权限链路与患者数据隔离'}],[{'text':'B','bold':True,'color':RUST},{'text':'后端业务与数据库'},{'text':'患者、排班、挂号、号源、取消、事务'},{'text':'条件更新与跨表一致性'}],[{'text':'C','bold':True,'color':RUST},{'text':'管理端前端'},{'text':'后台布局、系统管理、门诊页面、组件'},{'text':'通用查询与弹窗复用'}],[{'text':'D','bold':True,'color':RUST},{'text':'患者端与 AI'},{'text':'患者首页、预约、记录、AI 推荐与流式'},{'text':'完整患者操作链路'}]]}]
E += [txt('collab',48,468,864,25,'协作约定：REST 接口契约 → 统一 Result 响应 → 前端组件联调 → 业务异常场景回归',14,TEAL,True)]
pages.append(save(12,'team',E))

# 13 tests
E=base('验证情况：后端关键服务已有通过记录，前端测试待补依赖','06 测试与结果',13)
E += [txt('big7',48,145,150,72,'7',52,RUST,True),txt('big7label',153,159,220,48,'项后端服务测试\n当前报告全部通过',17,INK,True,lh=1.35),line('testline',48,235,360,1,LINE),txt('backend',48,259,360,86,'PatientPortalServiceTest：3 / 3 通过\nPatientPaymentServiceTest：4 / 4 通过\n覆盖预约、取消、号源与支付关键逻辑',14,MUTED,False,lh=1.55),vline('testsplit',449,143,281,TEAL,3),txt('front-title',492,146,330,28,'前端测试现状',20,INK,True),txt('front',492,193,410,108,'已提供 api-contract 与 axios-wrapper 两组测试。\n本次运行因复制目录缺少 element-plus 依赖而未能执行，不能计为通过。',16,INK,False,lh=1.5),txt('front-action',492,326,400,65,'答辩前建议：npm install 后重新运行 npm test，并补充管理端和患者端核心页面联调截图。',14,RUST,True,lh=1.45),txt('basis',48,445,830,24,'依据：项目 target/surefire-reports 当前测试报告；前端为本机实际运行结果。未虚构并发量或性能数据。',11,MUTED)]
pages.append(save(13,'testing',E))

# 14 tradeoffs
E=base('关键技术取舍：优先保证正确性，同时明确当前边界','07 总结与展望',14)
items=[('01','号源一致性','采用数据库条件 UPDATE，而不是先查再改。','收益：避免并发超卖；成本：业务依赖数据库原子性。'),('02','AI 推荐可信度','每次注入真实医生与未来排班。','收益：减少虚假推荐；成本：数据增多后提示词会变长。'),('03','登录会话实现','当前使用进程内 ConcurrentHashMap。','实现简单；重启失效，多实例需迁移至 Redis。')]
for j,(n,t,s,d) in enumerate(items):
    y=145+j*102
    E += [txt(f'n{j}',48,y,40,28,n,16,RUST,True),txt(f't{j}',105,y,170,28,t,19,INK,True),txt(f's{j}',288,y,295,48,s,15,INK,False,lh=1.4),txt(f'd{j}',615,y,297,55,d,13,MUTED,False,lh=1.4),line(f'l{j}',105,y+72,807,1,LINE)]
pages.append(save(14,'tradeoffs',E))

# 15 roadmap
E=base('后续迭代：围绕关联精度、可部署性与服务质量改进','07 总结与展望',15)
E += [txt('now',48,145,180,25,'当前已明确的问题',18,RUST,True),txt('nowbody',48,184,300,180,'挂号表缺少 schedule_id\n登录态不支持多实例共享\n患者记录尚未分页\nAI 全量注入医生和排班\nRedis 会话尚未设置 TTL',16,INK,False,lh=1.65),vline('split',394,144,279,TEAL,3),txt('next',440,145,180,25,'对应改进方向',18,TEAL,True),txt('nextbody',440,184,455,190,'01  增加 schedule_id，取消时精确回补号源\n02  会话迁移 Redis，支持重启恢复与水平扩展\n03  本人记录分页，医生与排班按需检索\n04  AI 推荐改为候选过滤 + RAG，控制上下文长度\n05  增加并发测试、权限测试与接口性能采样',15,INK,False,lh=1.65),line('roadline',48,414,847,1,LINE),txt('roadnote',48,441,840,28,'演进原则：先补齐数据关联与验证证据，再扩展规模和智能能力。',17,TEAL,True)]
pages.append(save(15,'roadmap',E))

# 16 final
E=[rect('bg',0,0,W,H,TEAL),rect('accent',0,0,16,H,RUST),txt('endtag',58,48,450,20,'CHENGXIN MEDICAL · PROJECT DEFENSE',10,'#BFD0C7',True),txt('endtitle',58,104,800,64,'一套系统，连接门诊管理与患者服务',34,WHITE,True),txt('endsub',58,183,680,32,'权限有边界 · 号源有一致性 · 就诊有状态 · AI 有约束',19,'#D8E4DC'),line('endline',58,252,790,1,'#688D83')]
for j,(n,t) in enumerate([('A','后端与系统管理'),('B','后端业务与数据库'),('C','管理端前端'),('D','患者端与 AI')]):
    x=58+j*205
    E += [txt(f'en{j}',x,293,45,35,n,25,'#E9B49D',True),txt(f'et{j}',x,342,175,28,t,15,WHITE,True)]
E += [txt('qa',58,433,250,45,'谢谢，请各位老师指正',24,WHITE,True),txt('q',785,411,100,70,'Q&A',34,'#E9B49D',True,'right')]
pages.append(save(16,'final',E,'final',TEAL))

main={'version':'v2','title':'澄心医疗智慧医疗管理平台——项目答辩','size':[960,540],'theme':{'colors':{'primary':TEAL,'accent':RUST,'text':INK,'background':BG,'muted':MUTED},'textStyles':{'title':{'fontSize':30,'color':'$text','fontFamily':'Microsoft YaHei','bold':True},'body':{'fontSize':16,'color':'$text','fontFamily':'Microsoft YaHei','lineHeight':1.4}}},'pages':pages}
with open(ROOT/'澄心医疗_项目答辩.pptd','w',encoding='utf-8') as f:yaml.safe_dump(main,f,allow_unicode=True,sort_keys=False,width=1000)
print(ROOT/'澄心医疗_项目答辩.pptd')
