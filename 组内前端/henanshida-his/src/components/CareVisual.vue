<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { Lock } from '@element-plus/icons-vue'

const visualRef = ref()
let cleanup
onMounted(() => {
	const finePointer = window.matchMedia('(pointer: fine)').matches
	const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
	if (!finePointer || reducedMotion) return
	let targetX = 0, targetY = 0, currentX = 0, currentY = 0, frame = 0
	const onMove = event => {
		targetX = (event.clientX / window.innerWidth - .5) * 18
		targetY = (event.clientY / window.innerHeight - .5) * 14
	}
	const animate = () => {
		currentX += (targetX - currentX) * .05
		currentY += (targetY - currentY) * .05
		if (visualRef.value) visualRef.value.style.transform = `translate3d(${currentX}px, ${currentY}px, 0)`
		frame = requestAnimationFrame(animate)
	}
	window.addEventListener('pointermove', onMove, { passive: true })
	frame = requestAnimationFrame(animate)
	cleanup = () => {
		window.removeEventListener('pointermove', onMove)
		cancelAnimationFrame(frame)
	}
})
onBeforeUnmount(() => cleanup?.())
</script>

<template>
	<div ref="visualRef" class="care-visual" aria-hidden="true">
		<div class="care-visual__meta care-visual__meta--top"><span class="status-dot" />医疗协同实时在线</div>
		<svg class="care-visual__drawing" viewBox="0 0 520 270" fill="none">
			<circle class="orbit orbit--outer" cx="272" cy="132" r="112" stroke="currentColor" stroke-width="1" stroke-dasharray="2 7" />
			<circle class="orbit orbit--inner" cx="272" cy="132" r="79" stroke="currentColor" stroke-width="1" />
			<circle cx="272" cy="132" r="42" fill="var(--accent)" fill-opacity=".62" />
			<path d="M255 132h34M272 115v34" stroke="var(--ink)" stroke-width="1.8" stroke-linecap="round" />
			<path class="pulse-line" d="M18 161h118l15-1 13-37 18 69 17-92 19 61h42l12-12 12 12h220" stroke="var(--ink)" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round" />
			<circle class="orbit-node orbit-node--one" cx="182" cy="74" r="5" fill="var(--accent)" stroke="var(--ink)" stroke-width="1" />
			<circle class="orbit-node orbit-node--two" cx="373" cy="191" r="5" fill="var(--surface)" stroke="var(--ink)" stroke-width="1" />
		</svg>
		<div class="care-visual__meta care-visual__meta--bottom"><el-icon><Lock /></el-icon>全链路数据加密保护</div>
	</div>
</template>
