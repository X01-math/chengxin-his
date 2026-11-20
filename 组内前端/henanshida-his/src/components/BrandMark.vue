<script setup>
defineProps({ compact: { type: Boolean, default: false } })
</script>

<template>
	<div class="brand" :class="{ 'brand--compact': compact }" aria-label="澄心医疗">
		<svg class="brand__mark" viewBox="0 0 40 40" aria-hidden="true">
			<path d="M20 3.5 34 11.6v16.8L20 36.5 6 28.4V11.6Z" fill="none" stroke="currentColor" stroke-width="1.5" />
			<path d="M20 11v18M11 20h18" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" />
			<circle cx="20" cy="20" r="4.25" fill="var(--accent)" />
		</svg>
		<div class="brand__name">
			<strong>澄心医疗</strong>
			<span v-if="!compact">CHENGXIN HEALTH</span>
		</div>
	</div>
</template>
