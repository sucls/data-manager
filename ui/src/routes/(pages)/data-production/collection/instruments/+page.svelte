<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { customSurveyService } from '$lib/page-components/survey';

	let surveys = $state<any[]>([]);

	$effect(() => {
		surveys = customSurveyService.getAll();
	});
</script>

<div class="flex flex-1 flex-col gap-4">
	<div class="flex items-center justify-between">
		<h1 class="text-2xl font-bold">采集工具</h1>
		<a
			href="/data-production/collection/design"
			class="rounded-md bg-sky-600 px-4 py-2 text-sm text-white hover:bg-sky-700"
		>
			<Icon name="plus" size={16} /><span>新建</span>
		</a>
	</div>

	{#if surveys.length === 0}
		<div
			class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
		>
			<div class="text-center">
				<Icon name="form" size={48} class="mx-auto mb-4 opacity-30" />
				<p class="text-lg">暂无采集工具</p>
				<p class="mt-2 text-sm">点击上方「新建」创建问卷或采集表</p>
			</div>
		</div>
	{:else}
		<div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
			{#each surveys as item (item.id)}
				<a href="/data-production/collection/data?id={item.id}" class="block">
					<div class="rounded-lg border bg-card p-4 hover:border-sky-500 transition-colors">
						<div class="flex items-center gap-3">
							<span class="text-2xl">📝</span>
							<div>
								<p class="font-semibold">{item.json?.title || '未命名'}</p>
								<p class="text-xs text-muted-foreground">
									{new Date(item.createdAt).toLocaleString('zh-CN')}
								</p>
							</div>
						</div>
					</div>
				</a>
			{/each}
		</div>
	{/if}
</div>
