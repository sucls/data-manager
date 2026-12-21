<script lang="ts">
	import type { HTMLInputAttributes, HTMLInputTypeAttribute } from 'svelte/elements';
	import { Input } from '$lib/components/ui/input';
	import { cn } from '$lib/utils';

	interface Props extends Omit<HTMLInputAttributes, 'type' | 'value'> {
		value?: string | number | null;
		type?: Exclude<HTMLInputTypeAttribute, 'file'>;
		class?: string;
	}

	let { value = $bindable(''), type = 'text', class: className, ...rest }: Props = $props();
</script>

<Input
	{...rest as Omit<HTMLInputAttributes, 'files' | 'value' | 'type'>}
	type={type as never}
	bind:value={value as never}
	class={cn('w-full text-[14px]', className)}
/>
