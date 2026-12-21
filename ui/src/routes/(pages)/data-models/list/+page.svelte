<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">模型列表</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="model" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">数据模型管理</p>
			<p class="mt-2 text-sm">基于数据集构建数据模型，实现字段映射和计算</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>新建模型</Button
			>
		</div>
	</div>
</div>
