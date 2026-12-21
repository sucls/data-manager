<script lang="ts">
	import type { Snippet } from 'svelte';
	import { cn } from '$lib/utils';

	interface Props {
		label: string;
		for?: string;
		labelWidth?: string;
		required?: boolean;
		class?: string;
		children: Snippet;
	}

	let {
		label,
		for: htmlFor,
		labelWidth = '5rem',
		required = false,
		class: className,
		children
	}: Props = $props();
</script>

<div class={cn('space-y-1', className)}>
	<div class="flex items-center gap-3">
		<label
			for={htmlFor}
			class="shrink-0 text-right text-[14px] font-medium text-foreground"
			style="width: {labelWidth}"
		>
			{#if required}<span class="text-destructive">*</span>{/if}
			{label}：
		</label>
		<div class="flex-1">
			{@render children()}
		</div>
	</div>
</div>
