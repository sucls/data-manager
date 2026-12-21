<script lang="ts">
	import * as Select from '$lib/components/ui/select';
	import { getConvert } from '$lib/common/code-map';
	import { cn } from '$lib/utils';
	import type { FieldOption } from './types';

	interface Props {
		value?: string | string[] | null;
		placeholder?: string;
		options?: FieldOption[];
		codemap?: string;
		multiple?: boolean;
		disabled?: boolean;
		onChange?: (value: string | string[]) => void;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable(''),
		placeholder = '请选择',
		options = [],
		codemap,
		multiple = false,
		disabled,
		onChange,
		class: className,
		...rest
	}: Props = $props();

	const selectType = $derived(multiple ? 'multiple' : ('single' as const));
	const codeMapItems = $derived(codemap ? getConvert(codemap).items : []);
	const resolvedOptions = $derived<FieldOption[]>(
		codemap ? codeMapItems.map((item) => ({ value: item.code, label: item.text })) : options
	);

	function getTriggerLabel(): string {
		if (multiple && Array.isArray(value)) {
			if (value.length === 0) return placeholder;
			return value.map((v) => resolvedOptions.find((o) => o.value === v)?.label ?? v).join(', ');
		}
		return resolvedOptions.find((o) => o.value === value)?.label ?? placeholder;
	}

	function handleValueChange(next: unknown) {
		value = next as never;
		onChange?.(next as string | string[]);
	}
</script>

<Select.Root
	type={selectType}
	bind:value={value as never}
	name={(rest.name as string) ?? undefined}
	onValueChange={handleValueChange}
	{disabled}
>
	<Select.Trigger id={(rest.id as string) ?? undefined} class={cn('w-full text-[14px]', className)}>
		{getTriggerLabel()}
	</Select.Trigger>
	<Select.Content>
		{#each resolvedOptions as option (option.value)}
			<Select.Item value={option.value} label={option.label} disabled={option.disabled} />
		{/each}
	</Select.Content>
</Select.Root>
