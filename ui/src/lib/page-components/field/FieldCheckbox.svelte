<script lang="ts">
	import type { ComponentProps } from 'svelte';
	import { Checkbox } from '$lib/components/ui/checkbox';
	import { cn } from '$lib/utils';

	interface Props {
		checked?: boolean;
		description?: string;
		disabled?: boolean;
		onChange?: (checked: boolean) => void;
		class?: string;
		[key: string]: unknown;
	}

	let {
		checked = $bindable(false),
		description = '',
		disabled,
		onChange,
		class: className,
		...rest
	}: Props = $props();

	function handleCheckedChange(next: boolean | 'indeterminate') {
		const value = next === 'indeterminate' ? false : next;
		checked = value;
		onChange?.(value);
	}
</script>

<div class={cn('flex h-9 items-center gap-3 text-[14px]', className)}>
	<Checkbox
		{...rest as ComponentProps<typeof Checkbox>}
		bind:checked={checked as never}
		onCheckedChange={handleCheckedChange}
		{disabled}
	/>
	{#if description}
		<span class="text-muted-foreground">{description}</span>
	{/if}
</div>
