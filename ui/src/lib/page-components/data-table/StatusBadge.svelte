<script lang="ts">
	import { cn } from '$lib/utils';

	export interface StatusOption {
		text: string;
		class: string;
	}

	interface Props {
		status: string;
		options?: Record<string, StatusOption>;
	}

	const defaultOptions: Record<string, StatusOption> = {
		active: {
			text: '启用',
			class: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300'
		},
		inactive: {
			text: '停用',
			class: 'bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-400'
		}
	};

	let { status, options = defaultOptions }: Props = $props();

	const option = $derived(options[status] ?? { text: status, class: '' });
</script>

<span class={cn('inline-flex rounded-full px-2 py-0.5 text-xs font-medium', option.class)}>
	{option.text}
</span>
