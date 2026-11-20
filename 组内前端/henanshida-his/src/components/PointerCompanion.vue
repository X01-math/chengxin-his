<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'

const haloRef = ref(), ringRef = ref()
let cleanup
onMounted(() => {
	const finePointer = window.matchMedia('(pointer: fine)').matches
	const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
	if (!finePointer || reducedMotion) return
	let targetX = window.innerWidth / 2, targetY = window.innerHeight / 2
	let haloX = targetX, haloY = targetY, ringX = targetX, ringY = targetY
	let frame = 0, visible = false
	const onMove = event => {
		targetX = event.clientX
		targetY = event.clientY
		if (!visible) {
			visible = true
			haloRef.value?.classList.add('is-visible')
			ringRef.value?.classList.add('is-visible')
		}
	}
	const onOver = event => {
		const target = event.target
		ringRef.value?.classList.toggle('is-active', Boolean(target.closest?.('button, a, input, label, .el-select__wrapper')))
	}
	const animate = () => {
		haloX += (targetX - haloX) * .065
		haloY += (targetY - haloY) * .065
		ringX += (targetX - ringX) * .18
		ringY += (targetY - ringY) * .18
		if (haloRef.value) haloRef.value.style.transform = `translate3d(${haloX - 180}px, ${haloY - 180}px, 0)`
		if (ringRef.value) ringRef.value.style.transform = `translate3d(${ringX - 14}px, ${ringY - 14}px, 0)`
		frame = requestAnimationFrame(animate)
	}
	window.addEventListener('pointermove', onMove, { passive: true })
	window.addEventListener('pointerover', onOver, { passive: true })
	frame = requestAnimationFrame(animate)
	cleanup = () => {
		window.removeEventListener('pointermove', onMove)
		window.removeEventListener('pointerover', onOver)
		cancelAnimationFrame(frame)
	}
})
onBeforeUnmount(() => cleanup?.())
</script>

<template>
	<div class="pointer-companion" aria-hidden="true">
		<div ref="haloRef" class="pointer-halo" />
		<div ref="ringRef" class="pointer-ring" />
	</div>
</template>
