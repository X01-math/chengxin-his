<script setup>
import PointerCompanion from '@/components/PointerCompanion.vue'
</script>

<template>
	<PointerCompanion />
	<router-view v-slot="{ Component, route }">
		<Transition name="page" mode="out-in">
			<component :is="Component" :key="route.matched[0]?.path || route.path" />
		</Transition>
	</router-view>
</template>

<style scoped></style>
