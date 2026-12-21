<script lang="ts">
	import { page } from '$app/stores';
	import { Icon } from '$lib/icons';
	import { message } from '$lib/utils/message';
	import { collectionTypeManager } from '$lib/collection/manager.svelte';
	import { customSurveyService, surveyResultService } from '$lib/page-components/survey';

	let surveyId = $state('');
	let surveyJson: any = $state(null);
	let plugin = $state<any>(null);
	let submitted = $state(false);

	$effect(() => {
		const params = new URLSearchParams($page.url.search);
		surveyId = params.get('id') || '';

		if (surveyId) {
			const item = customSurveyService.getById(surveyId);
			if (item) {
				surveyJson = item.json;
				plugin = collectionTypeManager.get('questionnaire');
			}
		}
	});

	function handleComplete(data: any) {
		surveyResultService.save(surveyId, surveyJson?.title || '问卷', data);
		submitted = true;
		message.success('提交成功');
	}
</script>

<div class="flex flex-1 flex-col gap-4">
	{#if submitted}
		<div class="flex flex-1 items-center justify-center">
			<div class="text-center">
				<Icon name="check" size={48} class="mx-auto mb-4 text-green-500" />
				<h2 class="text-xl font-bold">提交成功</h2>
				<p class="mt-2 text-muted-foreground">感谢您的参与</p>
				<a
					href="/data-production/collection/instruments"
					class="mt-4 inline-block text-sm text-sky-600 hover:underline"
				>
					返回采集工具列表
				</a>
			</div>
		</div>
	{:else if surveyJson && plugin?.renderer}
		<div class="flex items-center justify-between">
			<h1 class="text-xl font-bold">{surveyJson?.title || '问卷'}</h1>
			<a href="/data-production/collection/instruments" class="text-sm text-sky-600 hover:underline"
				>返回</a
			>
		</div>
		<div class="rounded-lg border bg-card p-4">
			<svelte:component this={plugin.renderer} json={surveyJson} oncomplete={handleComplete} />
		</div>
	{:else if surveyId}
		<div class="flex flex-1 items-center justify-center text-muted-foreground">
			<p>未找到该采集工具</p>
		</div>
	{:else}
		<div
			class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed text-muted-foreground"
		>
			<div class="text-center">
				<Icon name="data" size={48} class="mx-auto mb-4 opacity-30" />
				<p class="text-lg">选择一个采集工具开始填报</p>
				<a
					href="/data-production/collection/instruments"
					class="mt-4 inline-block text-sm text-sky-600 hover:underline"
				>
					浏览采集工具
				</a>
			</div>
		</div>
	{/if}
</div>
