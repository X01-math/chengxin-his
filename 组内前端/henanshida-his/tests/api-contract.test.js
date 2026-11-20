import { test } from 'node:test'
import assert from 'node:assert/strict'
import { get, post } from '../src/util/axios.js'

// 后端未启动时整组跳过（先起后端再跑：mvn spring-boot:run）
let backendUp = false
try {
  const res = await fetch('http://127.0.0.1:8081/sysDept/list?pageNo=1&pageSize=1', {
    signal: AbortSignal.timeout(2000)
  })
  backendUp = res.ok
} catch {
  backendUp = false
}

const handlers = { success: () => {}, error: (m) => { throw new Error(`请求失败: ${m}`) } }
const skip = backendUp ? false : '后端未启动 (127.0.0.1:8081)，跳过契约测试'

test('GET /sysDept/list 返回 code=200 且 content 含 records/totalPage/totalRow', { skip }, async () => {
  const content = await get('/sysDept/list', { pageNo: 1, pageSize: 3, name: '' }, null, handlers)
  assert.equal(typeof content.totalRow, 'number')
  assert.equal(typeof content.totalPage, 'number')
  assert.ok(Array.isArray(content.records))
})

test('GET /sysDept/getInfo?id= 返回 code=200 且 content 为该科室对象', { skip }, async () => {
  const content = await get('/sysDept/getInfo', { id: 1 }, null, handlers)
  assert.equal(content.id, 1)
  assert.ok(content.deptName)
})

test('科室新增/名称查询/修改/删除全流程与后端契约一致', { skip }, async () => {
  const code = `TEST${Date.now()}`
  const name = `契约测试科${Date.now() % 100000}`

  // 新增（表单提交，后端 /sysDept/add）
  const added = await post('/sysDept/add', { deptName: name, deptCode: code, deptType: '1', enabled: true }, null, handlers)
  assert.equal(added, true)

  // 按名称模糊查询能找到
  const page = await get('/sysDept/list', { pageNo: 1, pageSize: 100, name }, null, handlers)
  const row = page.records.find((r) => r.deptName === name)
  assert.ok(row, '新增后应按名称查询到该科室')
  const id = row.id

  // 修改（表单提交，后端 /sysDept/update）
  const updated = await post('/sysDept/update', { id, deptName: `${name}改` }, null, handlers)
  assert.equal(updated, true)
  const info = await get('/sysDept/getInfo', { id }, null, handlers)
  assert.equal(info.deptName, `${name}改`)

  // 删除（后端软删：/sysDept/del + enabled=false）
  const removed = await post('/sysDept/del', { id, enabled: false }, null, handlers)
  assert.equal(removed, true)
  const after = await get('/sysDept/getInfo', { id }, null, handlers)
  assert.equal(after.enabled, false, '删除后科室应处于禁用状态')
})
