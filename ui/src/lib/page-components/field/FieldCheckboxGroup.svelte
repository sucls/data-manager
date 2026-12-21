<script lang="ts">
	import { Checkbox } from '$lib/components/ui/checkbox';
	import { cn } from '$lib/utils';
	import type { FieldOption } from './types';

	interface Props {
		value?: string[];
		options?: FieldOption[];
		direction?: 'row' | 'column';
		disabled?: boolean;
		onChange?: (value: string[]) => void;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable([]),
		options = [],
		direction = 'row',
		disabled,
		onChange,
		class: className,
		...rest
	}: Props = $props();

	const baseId = $derived((rest.id as string) ?? (rest.name as string));
	const baseName = $derived((rest.name as string) ?? undefined);

	function toggle(optionValue: string) {
		const current = value ?? [];
		value = current.includes(optionValue)
			? current.filter((v) => v !== optionValue)
			: [...current, optionValue];
		onChange?.(value);
	}
</script>

<div
	class={cn(
		'flex w-full flex-wrap gap-4 text-[14px]',
		direction === 'column' ? 'flex-col' : 'flex-row',
		className
	)}
>
	{#each options as option (option.value)}
		<div class="flex items-center gap-2">
			<Checkbox
				id="{baseId}-{option.value}"
				name={baseName ? `${baseName}[]` : undefined}
				checked={value.includes(option.value)}
				onCheckedChange={() => toggle(option.value)}
				disabled={option.disabled || disabled}
			/>
			<label for="{baseId}-{option.value}" class="text-[14px]">{option.label}</label>
		</div>
	{/each}
</div>
