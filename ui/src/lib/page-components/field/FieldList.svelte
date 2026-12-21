<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';
	import { Input } from '$lib/components/ui/input';
	import { Button } from '$lib/components/ui/button';
	import { Icon } from '$lib/icons';
	import { cn } from '$lib/utils';

	interface Props {
		value?: string[];
		placeholder?: string;
		disabled?: boolean;
		onChange?: (value: string[]) => void;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable([]),
		placeholder = '',
		disabled,
		onChange,
		class: className,
		...rest
	}: Props = $props();

	const baseId = $derived((rest.id as string) ?? (rest.name as string));
	const baseName = $derived((rest.name as string) ?? undefined);

	function notify(next: string[]) {
		value = next;
		onChange?.(next);
	}

	function add() {
		notify([...(value ?? []), '']);
	}

	function remove(index: number) {
		notify((value ?? []).filter((_, i) => i !== index));
	}

	function update(index: number, next: string) {
		notify((value ?? []).map((v, i) => (i === index ? next : v)));
	}
</script>

<div class={cn('flex w-full flex-col gap-2', className)}>
	{#each value ?? [] as item, index (index)}
		<div class="flex items-center gap-2">
			<Input
				{...rest as Omit<HTMLInputAttributes, 'files' | 'value' | 'type'>}
				id="{baseId}-{index}"
				name={baseName ? `${baseName}[${index}]` : undefined}
				type="text"
				value={item}
				oninput={(e) => update(index, e.currentTarget.value)}
				{placeholder}
				{disabled}
				class="flex-1 text-[14px]"
			/>
			<Button type="button" variant="outline" size="icon" {disabled} onclick={() => remove(index)}>
				<Icon name="trash" size={14} />
			</Button>
		</div>
	{/each}
	<Button type="button" variant="outline" size="sm" class="w-fit" {disabled} onclick={add}>
		<Icon name="plus" size={14} />
		添加
	</Button>
</div>
