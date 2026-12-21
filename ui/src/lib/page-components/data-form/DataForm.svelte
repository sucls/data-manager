<script lang="ts" module>
	import type { SuperForm } from 'sveltekit-superforms';

	export interface DataFormContext<T extends Record<string, unknown> = Record<string, unknown>> {
		formData: T;
		form: SuperForm<T>;
		submitting: boolean;
		errors: Partial<Record<keyof T, string[] | undefined>>;
	}
</script>

<script lang="ts" generics="T extends Record<string, unknown>">
	import type { Snippet } from 'svelte';
	import type { z } from 'zod';
	import { superForm, defaults } from 'sveltekit-superforms';
	import { zod4 } from 'sveltekit-superforms/adapters';
	import { Button } from '$lib/components/ui/button';
	import { cn } from '$lib/utils';
	import { untrack } from 'svelte';

	interface Props {
		schema: z.ZodSchema<T>;
		initialData?: Partial<T>;
		open?: boolean;
		submitText?: string;
		cancelText?: string;
		loading?: boolean;
		showFooter?: boolean;
		onSubmit: (data: T) => void;
		onCancel?: () => void;
		body: Snippet<[DataFormContext<T>]>;
		footer?: Snippet;
		class?: string;
	}

	let {
		schema,
		initialData,
		open,
		submitText = '保存',
		cancelText = '取消',
		loading = false,
		showFooter = true,
		onSubmit,
		onCancel,
		body,
		footer,
		class: className
	}: Props = $props();

	const form = superForm(defaults(zod4(untrack(() => schema))), {
		validators: zod4(untrack(() => schema)),
		SPA: true,
		resetForm: true,
		onUpdate({ form: result }) {
			if (result.valid) {
				onSubmit(result.data as T);
			}
		}
	});

	const { form: formData, enhance, submitting, reset, errors } = form;

	let formDataState = $state<T>({ ...$formData } as T);

	$effect(() => {
		const storeValue = $formData;
		untrack(() => {
			Object.assign(formDataState, storeValue);
		});
	});

	$effect(() => {
		const next = { ...formDataState };
		untrack(() => {
			formData.set(next as never, { taint: false });
		});
	});

	$effect(() => {
		if (open) {
			reset({ data: (initialData ?? {}) as NonNullable<Parameters<typeof reset>[0]>['data'] });
		}
	});

	const context = $derived<DataFormContext<T>>({
		formData: formDataState,
		form: form as unknown as SuperForm<T>,
		submitting: $submitting,
		errors: $errors as Partial<Record<keyof T, string[] | undefined>>
	});
</script>

<form method="POST" use:enhance class={cn('space-y-4', className)}>
	<div class="space-y-4">
		{@render body(context)}
	</div>

	{#if showFooter}
		{#if footer}
			{@render footer()}
		{:else}
			<div class="flex justify-end gap-2 pt-4">
				{#if onCancel}
					<Button type="button" variant="outline" onclick={onCancel}>{cancelText}</Button>
				{/if}
				<Button type="submit" disabled={loading || $submitting}>
					{$submitting || loading ? '保存中...' : submitText}
				</Button>
			</div>
		{/if}
	{/if}
</form>
