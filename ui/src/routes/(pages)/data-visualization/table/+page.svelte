<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">数据表格</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="table" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">数据集表格展示</p>
			<p class="mt-2 text-sm">选择数据集，以表格形式查看数据</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>选择数据集</Button
			>
		</div>
	</div>
</div>
