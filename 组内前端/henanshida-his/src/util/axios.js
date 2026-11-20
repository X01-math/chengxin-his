import axios from 'axios'
import { ElMessage } from 'element-plus'

export const _axios = axios.create({
	baseURL: 'http://127.0.0.1:8081'
})

// 统一请求封装：GET 用 params，POST 转 FormData；按后端 Result(code/content/message) 处理结果
function request(url, method, data, callback, handlers) {
	const success = (handlers && handlers.success) || ElMessage.success
	const error = (handlers && handlers.error) || ElMessage.error
	const args = {
		url: url,
		method: method,
		headers: {}
	}
	const token = typeof localStorage !== 'undefined' ? localStorage.getItem('token') : null
	if (token) {
		args.headers.Authorization = token
	}
	if (method === 'POST') {
		const formData = new FormData()
		for (const key in data) {
			const value = data[key]
			if (value !== null && value !== undefined) {
				formData.append(key, value)
			}
		}
		args.data = formData
	} else {
		args.params = data
	}
	return _axios.request(args).then(response => {
		if (response.data.code === 200) {
			if (response.data.message) {
				success(response.data.message)
			}
			if (callback) {
				callback(response.data.content)
			}
			return response.data.content
		} else {
			error(response.data.message || '请求失败')
		}
	}).catch(err => {
		console.dir(err)
		error('网络错误')
	})
}

export function get(url, data, callback, handlers) {
	return request(url, 'GET', data, callback, handlers)
}

export function post(url, data, callback, handlers) {
	return request(url, 'POST', data, callback, handlers)
}
