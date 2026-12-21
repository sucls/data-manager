<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
</script>

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">数据列表</h1>
	<div
		class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
	>
		<div class="text-center">
			<Icon name="table" size={48} class="mx-auto mb-4 opacity-30" />
			<p class="text-lg">采集数据列表</p>
			<p class="mt-2 text-sm">查看和管理所有采集/导入的数据记录</p>
			<Button class="mt-4" variant="outline" onclick={() => message.info('功能开发中，敬请期待')}
				>浏览数据</Button
			>
		</div>
	</div>
</div>
