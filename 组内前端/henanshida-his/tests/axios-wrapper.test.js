import { test } from 'node:test'
import assert from 'node:assert/strict'
import { get, post, _axios } from '../src/util/axios.js'

// 用自定义 adapter 拦截请求，不发起真实网络请求
function stubAdapter(responseData) {
  return async (config) => {
    lastConfig = config
    return { data: responseData, status: 200, statusText: 'OK', headers: {}, config }
  }
}
let lastConfig = null

test('get 将 data 作为 query 参数发送，code=200 时用 content 调用回调并返回 content', async () => {
  _axios.defaults.adapter = stubAdapter({ code: 200, content: { records: [1], totalRow: 1, totalPage: 1 }, message: null })
  let seen = null
  const result = await get('/sysDept/list', { pageNo: 1, pageSize: 10 }, (content) => {
    seen = content
  })
  assert.equal(lastConfig.url, '/sysDept/list')
  assert.equal(lastConfig.method, 'get')
  assert.deepEqual(lastConfig.params, { pageNo: 1, pageSize: 10 })
  assert.equal(seen.totalRow, 1)
  assert.deepEqual(result.records, [1])
})

test('post 将 JSON 对象转成 FormData，并跳过 null/undefined 字段', async () => {
  _axios.defaults.adapter = stubAdapter({ code: 200, content: true, message: '修改科室成功' })
  await post('/sysDept/update', { id: 1, deptName: '心内科', remark: null, extra: undefined }, () => {}, { success: () => {}, error: () => {} })
  assert.equal(lastConfig.url, '/sysDept/update')
  assert.equal(lastConfig.method, 'post')
  assert.ok(lastConfig.data instanceof FormData, '请求体应为 FormData')
  const entries = Object.fromEntries(lastConfig.data.entries())
  assert.deepEqual(entries, { id: '1', deptName: '心内科' })
})

test('code 非 200 时调用 error 处理器，不调用回调', async () => {
  _axios.defaults.adapter = stubAdapter({ code: 500, content: null, message: '系统异常,请联系管理员' })
  let errMsg = null
  let called = false
  await post('/sysDept/save', {}, () => {
    called = true
  }, { success: () => {}, error: (m) => { errMsg = m } })
  assert.equal(errMsg, '系统异常,请联系管理员')
  assert.equal(called, false)
})

test('code=200 且带 message 时调用 success 处理器提示消息', async () => {
  _axios.defaults.adapter = stubAdapter({ code: 200, content: true, message: '添加科室成功' })
  let msg = null
  await post('/sysDept/add', { deptName: '测试科' }, null, { success: (m) => { msg = m }, error: () => {} })
  assert.equal(msg, '添加科室成功')
})

test('网络异常时调用 error 处理器并提示网络错误', async () => {
  _axios.defaults.adapter = async () => {
    throw new Error('connect ECONNREFUSED')
  }
  let errMsg = null
  await post('/sysDept/add', {}, null, { success: () => {}, error: (m) => { errMsg = m } })
  assert.equal(errMsg, '网络错误')
})
