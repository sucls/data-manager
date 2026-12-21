<script lang="ts">
	let {
		data,
		title = '',
		submittedAt = '',
		index = 1
	}: {
		data: Record<string, any>;
		title?: string;
		submittedAt?: string;
		index?: number;
	} = $props();

	function formatTime(iso: string): string {
		if (!iso) return '';
		return new Date(iso).toLocaleString('zh-CN');
	}

	function formatValue(val: unknown): string {
		if (val === null || val === undefined) return '—';
		if (typeof val === 'boolean') return val ? '是' : '否';
		if (Array.isArray(val)) return val.join(', ');
		return String(val);
	}
</script>

<div class="overflow-hidden rounded-lg border bg-card">
	<div class="flex items-center gap-4 border-b bg-slate-50 px-5 py-4">
		<span
			class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-sky-600 text-sm font-bold text-white"
			>#{index}</span
		>
		<div>
			<h3 class="m-0 text-base font-semibold">{title}</h3>
			<time class="text-xs text-slate-500">{formatTime(submittedAt)}</time>
		</div>
	</div>
	<div class="px-5 py-4">
		{#each Object.entries(data) as [key, value]}
			<div class="flex border-b border-slate-100 py-2 last:border-none">
				<span class="min-w-[140px] text-sm text-slate-500">{key}</span>
				<span class="break-all text-sm">{formatValue(value)}</span>
			</div>
		{/each}
	</div>
</div>
