<template>
	<div class="assistant-page">
		<aside class="assistant-intro">
			<div class="intro-orbit"><span></span><span></span><el-icon><MagicStick /></el-icon></div>
			<span class="intro-kicker">CHENGXIN INTELLIGENCE</span>
			<h1>让灵感与效率<br />在对话中发生</h1>
			<p>你的智慧医疗工作伙伴，随时协助处理门诊管理与日常协作问题。</p>
			<div class="prompt-list"><span>可以试试这样问</span><button v-for="prompt in prompts" :key="prompt" @click="usePrompt(prompt)">{{ prompt }}<el-icon><TopRight /></el-icon></button></div>
			<div class="privacy-note"><el-icon><Lock /></el-icon><span>密钥由后端安全保管<br />对话仅用于辅助工作</span></div>
		</aside>

		<section class="chat-panel">
			<header class="chat-header"><div class="assistant-identity"><span class="ai-avatar"><el-icon><MagicStick /></el-icon><i></i></span><div><h2>AI 医疗助手<small>澄心医疗 AI</small></h2><p><i></i>智能问答 · 连续对话</p></div></div><el-button class="new-chat-button" :icon="Plus" :disabled="sending" @click="startNewChat">新会话</el-button></header>
			<div ref="messageList" class="message-list" aria-live="polite">
				<div class="conversation-date"><span>今天</span></div>
				<transition-group name="message">
					<div v-for="message in messages" :key="message.id" class="message-row" :class="message.role">
						<span v-if="message.role === 'assistant'" class="message-avatar ai"><el-icon><MagicStick /></el-icon></span>
						<div class="message-content"><div class="message-bubble" :class="{ error: message.error }">{{ message.text }}</div><small>{{ message.role === 'assistant' ? '澄心医疗 AI' : '我' }}</small></div>
						<span v-if="message.role === 'user'" class="message-avatar user">{{ userInitial }}</span>
					</div>
				</transition-group>
				<div v-if="sending" class="message-row assistant typing-row"><span class="message-avatar ai"><el-icon><MagicStick /></el-icon></span><div class="typing-bubble"><i></i><i></i><i></i></div></div>
			</div>
			<footer class="composer-area">
				<div class="composer" :class="{ focused: inputFocused }"><el-input v-model="input" type="textarea" resize="none" :autosize="{ minRows: 1, maxRows: 5 }" maxlength="4000" placeholder="输入你想了解的问题，Shift + Enter 换行…" @focus="inputFocused = true" @blur="inputFocused = false" @keydown.enter.exact.prevent="sendMessage" /><button class="send-button" :disabled="!input.trim() || sending" aria-label="发送消息" @click="sendMessage"><el-icon><Promotion /></el-icon></button></div>
				<p><el-icon><InfoFilled /></el-icon>AI 生成内容仅供参考，不能替代专业医疗诊断</p>
			</footer>
		</section>
	</div>
</template>

<script setup>
defineOptions({ name: 'MedicalAssistant' })
import { computed, nextTick, ref } from 'vue'
import { TopRight, InfoFilled, Lock, MagicStick, Plus, Promotion } from '@element-plus/icons-vue'
import { post } from '@/util/axios'

const user = JSON.parse(localStorage.getItem('user') || '{}')
const userInitial = computed(() => (user.realName || '我').slice(0, 1))
const prompts = ['医院门诊挂号的一般流程是什么？', '如何更合理地安排医护排班？', '请给我一些科室管理优化建议']
const messages = ref([createMessage('assistant', '您好，我是澄心医疗 AI 助手。您可以向我咨询门诊流程、科室管理、医护排班等问题，请问有什么可以帮您？')])
const input = ref(''), sending = ref(false), inputFocused = ref(false), messageList = ref()
let sessionId = createSessionId()
function createMessage(role, text, error = false) { return { id: `${Date.now()}-${Math.random()}`, role, text, error } }
function createSessionId() { return window.crypto?.randomUUID?.() || `${Date.now()}-${Math.random().toString(36).slice(2)}` }
async function scrollToBottom() { await nextTick(); if (messageList.value) messageList.value.scrollTo({ top: messageList.value.scrollHeight, behavior: 'smooth' }) }
function usePrompt(prompt) { input.value = prompt; sendMessage() }
function startNewChat() {
	sessionId = createSessionId()
	input.value = ''
	messages.value = [createMessage('assistant', '新会话已开始，请问这次有什么可以帮您？')]
}
async function sendMessage() {
	const text = input.value.trim()
	if (!text || sending.value) return
	messages.value.push(createMessage('user', text))
	input.value = ''
	sending.value = true
	await scrollToBottom()
	try {
		const answer = await post('/ai/chat', { message: text, sessionId })
		messages.value.push(answer
			? createMessage('assistant', answer)
			: createMessage('assistant', '暂时无法获得回复，请检查后端服务和模型配置后重试。', true))
	} finally {
		sending.value = false
		await scrollToBottom()
	}
}
</script>

<style scoped lang="scss">
.assistant-page { min-height: calc(100vh - 190px); display: grid; grid-template-columns: minmax(230px, .72fr) minmax(0, 2fr); gap: 22px; animation: assistantIn .45s ease both; }
.assistant-intro { position: relative; overflow: hidden; padding: 35px 29px 26px; border-radius: 24px; display: flex; flex-direction: column; color: white; background: radial-gradient(circle at 90% 5%, rgba(91,220,195,.2), transparent 35%), linear-gradient(150deg, #1b274e, #30366c 60%, #3d4c80); box-shadow: 0 15px 35px rgba(32,44,83,.12); &::after { content: ''; position: absolute; right: -90px; bottom: 14%; width: 220px; height: 220px; border: 35px solid rgba(255,255,255,.025); border-radius: 50%; pointer-events: none; } }
.intro-orbit { position: relative; width: 74px; height: 74px; margin-bottom: 28px; display: grid; place-items: center; border: 1px solid rgba(255,255,255,.12); border-radius: 50%; .el-icon { width: 44px; height: 44px; display: grid; place-items: center; border-radius: 14px; color: #e8eaff; background: linear-gradient(135deg, #7b7df2, #4cccb7); font-size: 22px; box-shadow: 0 8px 22px rgba(12,20,48,.25); } > span { position: absolute; width: 7px; height: 7px; right: 3px; top: 10px; border-radius: 50%; background: #5de0c7; box-shadow: 0 0 0 5px rgba(93,224,199,.1); } > span:nth-child(2) { width: 4px; height: 4px; left: -3px; top: 44px; background: #a4a7ff; } }.intro-kicker { color: #9caccd; font-size: 8px; font-weight: 600; letter-spacing: 1.8px; }.assistant-intro h1 { margin: 12px 0 15px; font-size: clamp(24px, 2.2vw, 31px); font-weight: 600; line-height: 1.45; letter-spacing: .5px; }.assistant-intro > p { color: #b0bdd9; font-size: 12px; line-height: 1.9; }
.prompt-list { position: relative; z-index: 1; display: flex; flex-direction: column; gap: 9px; margin-top: 34px; > span { margin-bottom: 2px; color: #96a6c7; font-size: 10px; } button { width: 100%; padding: 12px 13px; border: 1px solid rgba(255,255,255,.08); border-radius: 11px; display: flex; align-items: center; justify-content: space-between; gap: 10px; color: #c8d3e9; background: rgba(255,255,255,.045); font-size: 10px; line-height: 1.6; text-align: left; cursor: pointer; transition: .2s; .el-icon { flex-shrink: 0; color: #8295bc; } &:hover { border-color: rgba(255,255,255,.16); color: white; background: rgba(255,255,255,.09); transform: translateX(3px); } } }.privacy-note { position: relative; z-index: 1; display: flex; align-items: center; gap: 10px; margin-top: auto; padding-top: 27px; color: #8497bd; font-size: 9px; line-height: 1.8; .el-icon { font-size: 16px; color: #64c8b7; } }
.chat-panel { min-width: 0; height: calc(100vh - 190px); min-height: 610px; max-height: 900px; border: 1px solid #e8edf5; border-radius: 24px; overflow: hidden; display: flex; flex-direction: column; background: rgba(255,255,255,.97); box-shadow: 0 10px 30px rgba(38,51,84,.055); }.chat-header { min-height: 83px; padding: 0 25px; border-bottom: 1px solid #edf0f5; display: flex; align-items: center; justify-content: space-between; gap: 16px; }.assistant-identity { display: flex; align-items: center; gap: 13px; }.ai-avatar { position: relative; width: 44px; height: 44px; display: grid; place-items: center; flex-shrink: 0; border-radius: 14px; color: white; background: linear-gradient(135deg, #6f6cea, #52bfae); font-size: 20px; box-shadow: 0 7px 16px rgba(102,105,220,.2); i { position: absolute; right: -1px; bottom: -1px; width: 9px; height: 9px; border: 2px solid white; border-radius: 50%; background: #42c8a9; } }.assistant-identity h2 { display: flex; align-items: baseline; gap: 9px; color: #2e3c56; font-size: 15px; font-weight: 650; small { color: #a4aec0; font-size: 9px; font-weight: 400; } }.assistant-identity p { display: flex; align-items: center; gap: 5px; margin-top: 5px; color: #9ca8ba; font-size: 9px; i { width: 4px; height: 4px; border-radius: 50%; background: #46c8ac; } }.new-chat-button { margin: 0; color: #6b75a0; background: #f7f8fc; font-size: 11px; }
.message-list { flex: 1; min-height: 0; overflow-y: auto; padding: 18px 26px 24px; scroll-behavior: smooth; background: radial-gradient(circle at 100% 0, #faf9ff, transparent 38%), #fff; }.conversation-date { display: flex; align-items: center; justify-content: center; margin: 0 0 23px; span { padding: 4px 10px; border-radius: 6px; color: #adb6c5; background: #f5f7fa; font-size: 9px; } }.message-row { display: flex; align-items: flex-start; gap: 10px; margin-bottom: 22px; &.user { justify-content: flex-end; .message-content { align-items: flex-end; } .message-bubble { border-radius: 16px 4px 16px 16px; color: white; background: linear-gradient(120deg, #6961e6, #7a70e9); box-shadow: 0 7px 16px rgba(104,96,224,.12); } } }.message-avatar { width: 31px; height: 31px; display: grid; place-items: center; flex-shrink: 0; border-radius: 10px; font-size: 13px; &.ai { color: #6b63db; background: #efefff; } &.user { border-radius: 50%; color: #4b8b9f; background: #e6f4f4; font-size: 11px; } }.message-content { max-width: min(78%, 700px); display: flex; flex-direction: column; align-items: flex-start; small { margin-top: 6px; color: #b1bac8; font-size: 8px; } }.message-bubble { padding: 12px 15px; border: 1px solid #ebedf5; border-radius: 4px 16px 16px 16px; color: #4c5b74; background: #f8f9fc; font-size: 12px; line-height: 1.9; white-space: pre-wrap; overflow-wrap: anywhere; &.error { color: #a26b65; border-color: #f6e8e4; background: #fff8f6; } }.typing-bubble { padding: 14px 17px; border: 1px solid #ebedf5; border-radius: 4px 16px 16px 16px; display: flex; align-items: center; gap: 5px; background: #f8f9fc; i { width: 5px; height: 5px; border-radius: 50%; background: #9296d8; animation: typing 1.1s ease-in-out infinite; &:nth-child(2) { animation-delay: .16s; } &:nth-child(3) { animation-delay: .32s; } } }
.composer-area { padding: 16px 23px 13px; border-top: 1px solid #edf0f5; background: white; }.composer { padding: 8px 8px 8px 14px; border: 1px solid #e2e7f0; border-radius: 15px; display: flex; align-items: flex-end; gap: 8px; background: #fafbfc; transition: border-color .2s, box-shadow .2s, background .2s; &.focused { border-color: #8c85ed; background: white; box-shadow: 0 0 0 3px rgba(99,91,255,.07); } :deep(.el-textarea__inner) { min-height: 34px !important; padding: 7px 0; border-radius: 0; color: #485770; background: transparent; box-shadow: none; font-size: 12px; line-height: 1.7; } :deep(.el-textarea__inner::placeholder) { color: #a6b0c0; } }.send-button { width: 36px; height: 36px; border: 0; border-radius: 11px; display: grid; place-items: center; flex-shrink: 0; color: white; background: linear-gradient(135deg, #6b62e5, #8273e8); font-size: 16px; cursor: pointer; transition: .2s; &:not(:disabled):hover { transform: translateY(-2px) rotate(-3deg); box-shadow: 0 7px 14px rgba(99,91,255,.23); } &:disabled { color: #bcc4d2; background: #e9edf3; cursor: not-allowed; } }.composer-area > p { display: flex; align-items: center; justify-content: center; gap: 4px; margin-top: 9px; color: #b0b8c6; font-size: 8px; }
.message-enter-active { transition: opacity .3s, transform .3s; }.message-enter-from { opacity: 0; transform: translateY(8px); }.message-leave-active { display: none; }
@keyframes typing { 0%, 60%, 100% { transform: translateY(0); opacity: .45; } 30% { transform: translateY(-4px); opacity: 1; } }@keyframes assistantIn { from { opacity: 0; transform: translateY(12px); } to { opacity: 1; transform: translateY(0); } }
@media (max-width: 1050px) { .assistant-page { grid-template-columns: 240px minmax(0, 1fr); }.assistant-intro { padding: 28px 22px; }.message-content { max-width: 85%; } }
@media (max-width: 800px) { .assistant-page { min-height: 0; grid-template-columns: 1fr; }.assistant-intro { display: none; }.chat-panel { height: calc(100vh - 170px); min-height: 560px; } }
@media (max-width: 560px) { .chat-panel { height: calc(100vh - 145px); min-height: 500px; border-radius: 19px; }.chat-header { min-height: 72px; padding: 0 16px; }.assistant-identity { gap: 10px; }.assistant-identity h2 small { display: none; }.new-chat-button { padding: 8px 11px; }.message-list { padding: 16px 14px 20px; }.message-content { max-width: 82%; }.message-bubble { font-size: 12px; }.composer-area { padding: 12px 12px 10px; } }
</style>
