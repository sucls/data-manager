<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">数据归档</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="archive" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">数据归档管理</p>
			<p class="mt-2 text-sm">配置归档策略，管理已归档数据</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>配置归档</Button
			>
		</div>
	</div>
</div>
