<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">发布管理</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="publish" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">数据集发布</p>
			<p class="mt-2 text-sm">选择数据源，配置列属性，发布为标准化数据集</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>新建发布</Button
			>
		</div>
	</div>
</div>
