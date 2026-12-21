<script lang="ts">
	import type { HTMLInputAttributes } from 'svelte/elements';
	import { Input } from '$lib/components/ui/input';
	import { cn } from '$lib/utils';

	interface Props {
		accept?: string;
		multiple?: boolean;
		onSelect?: (files: FileList | null) => void;
		disabled?: boolean;
		class?: string;
		[key: string]: unknown;
	}

	let { accept, multiple = false, onSelect, disabled, class: className, ...rest }: Props = $props();

	function handleChange(e: Event & { currentTarget: HTMLInputElement }) {
		onSelect?.(e.currentTarget.files);
	}
</script>

<Input
	{...rest as Omit<HTMLInputAttributes, 'files' | 'value' | 'type'>}
	type="file"
	{accept}
	{multiple}
	onchange={handleChange}
	{disabled}
	class={cn('w-full text-[14px]', className)}
/>
