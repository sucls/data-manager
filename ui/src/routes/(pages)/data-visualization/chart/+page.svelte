<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">数据图表</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="chart" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">图表配置与展示</p>
			<p class="mt-2 text-sm">选择数据集和图表类型，配置字段映射</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>新建图表</Button
			>
		</div>
	</div>
</div>
