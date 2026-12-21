<script lang="ts" generics="T extends Record<string, unknown>">
	import type { Snippet } from 'svelte';
	import * as Form from '$lib/components/ui/form';
	import DataFormItem from './DataFormItem.svelte';
	import type { SuperForm, FormPath } from 'sveltekit-superforms';

	interface Props {
		form: SuperForm<T>;
		name: FormPath<T>;
		label: string;
		required?: boolean;
		errorsClass?: string;
		class?: string;
		children: Snippet<[{ props: { id: string; name: string } }]>;
	}

	let {
		form,
		name,
		label,
		required = false,
		errorsClass = 'pl-[5.75rem]',
		class: className,
		children: inputSnippet
	}: Props = $props();
</script>

<Form.Field {form} {name}>
	<Form.Control children={control} />
	<Form.FieldErrors class={errorsClass} />
</Form.Field>

{#snippet control({ props }: { props: { id: string; name: string } })}
	<DataFormItem {label} for={props.id} {required} class={className}>
		{@render inputSnippet({ props })}
	</DataFormItem>
{/snippet}
