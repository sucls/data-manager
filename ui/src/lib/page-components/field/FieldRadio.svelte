<script lang="ts">
	import type { ComponentProps } from 'svelte';
	import * as RadioGroup from '$lib/components/ui/radio-group';
	import { cn } from '$lib/utils';
	import type { FieldOption } from './types';

	interface Props {
		value?: string | null;
		options?: FieldOption[];
		direction?: 'row' | 'column';
		disabled?: boolean;
		onChange?: (value: string) => void;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable(''),
		options = [],
		direction = 'row',
		disabled,
		onChange,
		class: className,
		...rest
	}: Props = $props();

	const rootId = $derived((rest.id as string) ?? (rest.name as string));

	function handleValueChange(next: unknown) {
		value = next as never;
		onChange?.(next as string);
	}
</script>

<RadioGroup.Root
	{...rest as ComponentProps<typeof RadioGroup.Root>}
	bind:value={value as never}
	onValueChange={handleValueChange}
	{disabled}
	class={cn(
		'flex w-full flex-wrap items-center gap-4 text-[14px]',
		direction === 'column' ? 'flex-col items-start' : 'flex-row',
		className
	)}
>
	{#each options as option (option.value)}
		<div class="flex items-center gap-2">
			<RadioGroup.Item value={option.value} id="{rootId}-{option.value}" />
			<label for="{rootId}-{option.value}" class="text-[14px]">{option.label}</label>
		</div>
	{/each}
</RadioGroup.Root>
