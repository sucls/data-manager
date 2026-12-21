<script lang="ts">
	import { cn } from '$lib/utils';
	import type { Snippet } from 'svelte';

	interface Props {
		children?: Snippet;
		extra?: Snippet;
		class?: string;
	}

	let { children, extra, class: className }: Props = $props();
</script>

<div class={cn('flex flex-wrap items-center justify-between gap-3', className)}>
	<div class="flex flex-wrap items-center gap-2">
		{@render children?.()}
	</div>
	<div class="flex items-center gap-2">
		{@render extra?.()}
	</div>
</div>
