<script lang="ts">
	import type { ComponentProps } from 'svelte';
	import { Switch } from '$lib/components/ui/switch';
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

	function handleCheckedChange(next: boolean) {
		checked = next;
		onChange?.(next);
	}
</script>

<div class={cn('flex h-9 items-center gap-3 text-[14px]', className)}>
	<Switch
		{...rest as ComponentProps<typeof Switch>}
		bind:checked={checked as never}
		onCheckedChange={handleCheckedChange}
		{disabled}
	/>
	{#if description}
		<span class="text-muted-foreground">{description}</span>
	{/if}
</div>
