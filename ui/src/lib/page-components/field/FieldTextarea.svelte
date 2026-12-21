<script lang="ts">
	import type { HTMLTextareaAttributes } from 'svelte/elements';
	import { Textarea } from '$lib/components/ui/textarea';
	import { cn } from '$lib/utils';

	interface Props extends Omit<HTMLTextareaAttributes, 'value'> {
		value?: string | null;
		class?: string;
	}

	let { value = $bindable(''), rows = 3, class: className, ...rest }: Props = $props();
</script>

<Textarea
	{...rest as Omit<HTMLTextareaAttributes, 'value'>}
	bind:value={value as never}
	{rows}
	class={cn('w-full text-[14px]', className)}
/>
