from pathlib import Path
import yaml

path = Path(r'D:\Java-project\henanshida\working files\decks\澄心医疗_项目答辩_最终版-018f6486\pages\19_relay.page')
page = yaml.safe_load(path.read_text(encoding='utf-8'))
for e in page['elements']:
    eid = e.get('elementId')
    c = e.get('content', {})
    if eid == 'title':
        c['text'] = '验证情况：后端 7 项、前端 8 项测试均通过'
    elif eid == 'front-title':
        c['text'] = '前端测试：8 / 8 通过'
    elif eid == 'front':
        c['text'] = '接口契约测试：3 项通过\nAxios 请求封装测试：5 项通过\n覆盖 GET / POST 参数、FormData、Token、统一响应与异常提示。'
    elif eid == 'front-action':
        c['text'] = '实际执行 npm test：tests 8，pass 8，fail 0。依赖已补齐，测试代码已真实运行。'
        c['color'] = '#174E4B'
    elif eid == 'basis':
        c['text'] = '依据：后端 target/surefire-reports 当前报告；前端 node --test tests/*.test.js 实际运行结果。'
path.write_text(yaml.safe_dump(page,allow_unicode=True,sort_keys=False,width=1000),encoding='utf-8')
print('page 19 updated')
