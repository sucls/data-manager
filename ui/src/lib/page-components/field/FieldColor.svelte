<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';
	import { Input } from '$lib/components/ui/input';
	import { cn } from '$lib/utils';

	interface Props {
		value?: string | null;
		showValue?: boolean;
		disabled?: boolean;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable('#000000'),
		showValue = true,
		disabled,
		class: className,
		...rest
	}: Props = $props();
</script>

<div class={cn('flex h-9 items-center gap-3', className)}>
	<Input
		{...rest as Omit<HTMLInputAttributes, 'files' | 'value' | 'type'>}
		type="color"
		bind:value={value as never}
		{disabled}
		class="h-9 w-14 cursor-pointer p-1"
	/>
	{#if showValue}
		<span class="text-[14px] text-muted-foreground">{value}</span>
	{/if}
</div>
