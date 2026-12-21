<script lang="ts">
	import { collectionTypeManager } from './manager.svelte';
	import { customSurveyService } from '$lib/page-components/survey';
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';

	let selectedType = $state('');
	let editingSurvey: any = $state(null);
	let surveyJson: any = $state(null);
	let surveyList = $state<any[]>([]);

	let plugins = $derived(collectionTypeManager.getAll().filter((p) => p.designer));

	$effect(() => {
		surveyList = customSurveyService.getAll();
	});

	function selectType(type: string) {
		selectedType = type;
		editingSurvey = null;
		const plugin = collectionTypeManager.get(type);
		surveyJson = plugin ? JSON.parse(JSON.stringify(plugin.defaultModel)) : {};
	}

	function loadSurvey(item: any) {
		editingSurvey = item;
		selectedType = 'questionnaire';
		surveyJson = JSON.parse(JSON.stringify(item.json));
	}

	function handleSave(json: any) {
		if (editingSurvey) {
			customSurveyService.update(editingSurvey.id, json);
			message.success('问卷已更新');
		} else {
			customSurveyService.create(json);
			message.success('问卷已创建');
		}
		editingSurvey = null;
		selectedType = '';
		surveyList = customSurveyService.getAll();
	}

	function handleDelete(id: string) {
		customSurveyService.remove(id);
		surveyList = customSurveyService.getAll();
		message.success('已删除');
	}
</script>

{#if selectedType && plugins.length > 0}
	{#each plugins as plugin (plugin.type)}
		{#if plugin.type === selectedType && plugin.designer}
			<div class="flex items-center justify-between mb-3">
				<h2 class="text-lg font-semibold">{editingSurvey ? '编辑' : '新建'}{plugin.name}</h2>
				<Button
					variant="outline"
					onclick={() => {
						selectedType = '';
						editingSurvey = null;
					}}
				>
					<Icon name="chevron-left" size={14} /><span>返回</span>
				</Button>
			</div>
			<svelte:component this={plugin.designer} initialJson={surveyJson} onsave={handleSave} />
		{/if}
	{/each}
{:else}
	<div class="flex flex-col gap-4">
		<h1 class="text-xl font-bold">采集工具设计</h1>

		{#if surveyList.length > 0}
			<div class="space-y-2">
				<h3 class="text-sm font-semibold text-muted-foreground">已有工具</h3>
				{#each surveyList as item (item.id)}
					<div
						class="flex items-center justify-between rounded-lg border bg-card p-3 hover:bg-slate-50"
					>
						<div class="flex items-center gap-3">
							<span class="text-lg">📝</span>
							<div>
								<p class="text-sm font-medium">{item.json?.title || '未命名'}</p>
								<p class="text-xs text-muted-foreground">
									{new Date(item.createdAt).toLocaleString('zh-CN')}
								</p>
							</div>
						</div>
						<div class="flex gap-2">
							<Button variant="ghost" onclick={() => loadSurvey(item)}>编辑</Button>
							<Button variant="ghost" onclick={() => handleDelete(item.id)}>删除</Button>
						</div>
					</div>
				{/each}
			</div>
		{/if}

		<div>
			<h3 class="mb-2 text-sm font-semibold text-muted-foreground">新建采集工具</h3>
			<div class="grid grid-cols-3 gap-3">
				{#each plugins as plugin (plugin.type)}
					<button
						class="flex flex-col items-center gap-2 rounded-lg border bg-card p-6 text-center hover:border-sky-500 hover:bg-sky-50 transition-colors"
						onclick={() => selectType(plugin.type)}
					>
						<Icon name={plugin.icon} size={32} class="text-sky-600" />
						<span class="font-medium">{plugin.name}</span>
						<span class="text-xs text-muted-foreground">{plugin.description}</span>
					</button>
				{/each}
			</div>
		</div>
	</div>
{/if}
