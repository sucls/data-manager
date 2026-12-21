<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">大屏设计</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="dashboard" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">大屏设计器</p>
			<p class="mt-2 text-sm">拖拽式大屏设计，集成表格、图表、地图、指标卡等组件</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>新建大屏</Button
			>
		</div>
	</div>
</div>
