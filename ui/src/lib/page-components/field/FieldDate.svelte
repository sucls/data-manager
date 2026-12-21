<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';
	import { Input } from '$lib/components/ui/input';
	import { cn } from '$lib/utils';

	interface Props {
		value?: string | null;
		mode?: 'date' | 'datetime-local' | 'time';
		placeholder?: string;
		disabled?: boolean;
		class?: string;
		[key: string]: unknown;
	}

	let {
		value = $bindable(''),
		mode = 'date',
		placeholder,
		disabled,
		class: className,
		...rest
	}: Props = $props();
</script>

<Input
	{...rest as Omit<HTMLInputAttributes, 'files' | 'value' | 'type'>}
	type={mode}
	bind:value={value as never}
	{placeholder}
	{disabled}
	class={cn('w-full text-[14px]', className)}
/>
