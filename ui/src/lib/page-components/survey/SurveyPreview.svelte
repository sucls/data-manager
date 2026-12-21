<script lang="ts">
	import SurveyRenderer from './SurveyRenderer.svelte';
	import type { SurveyJson } from './types';

	let { json }: { json: SurveyJson | Record<string, any> } = $props();
</script>

<div class="overflow-hidden rounded-lg border-2 border-dashed">
	<div class="flex items-center gap-3 bg-slate-100 px-4 py-2 text-sm">
		<span class="rounded-full bg-sky-600 px-2 py-0.5 text-xs font-semibold text-white"
			>预览模式</span
		>
		<span class="text-slate-500">此为只读预览，不会记录数据</span>
	</div>
	<SurveyRenderer {json} readonly={true} />
</div>
