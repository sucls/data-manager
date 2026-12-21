<script lang="ts">
	import { Button, Input } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message, confirm } from '$lib/utils/message';
	import { queryClient } from '$lib/common/query/query-client';
	import {
		DataTable,
		type DataTableColumn,
		type DataTableRowAction
	} from '$lib/page-components/data-table';
	import { DataFormItem } from '$lib/page-components/data-form';
	import type { Catalog } from '$lib/app-types';
	import type { PagerRecords } from '$lib/types/common';
	import { post } from '$lib/common/http';
import { createQuery, createMutation } from '@tanstack/svelte-query';

	let dialogOpen = $state(false);
	let editingItem = $state<Catalog | null>(null);
	let formName = $state('');
	let formCode = $state('');
	let formSortOrder = $state(0);

	function openCreate() {
		editingItem = null;
		formName = '';
		formCode = '';
		formSortOrder = 0;
		dialogOpen = true;
	}

	function openEdit(item: Catalog) {
		editingItem = item;
		formName = item.name;
		formCode = item.code;
		formSortOrder = item.sortOrder;
		dialogOpen = true;
	}

	function handleSave() {
		const item: Catalog = {
			id: editingItem?.id ?? crypto.randomUUID(),
			name: formName,
			code: formCode,
			sortOrder: formSortOrder
		};
		saveMutation.mutate(item);
	}

	const query = createQuery<PagerRecords<Catalog>>(() => ({
		queryKey: ['catalogs'],
		queryFn: () =>
			post('/data-production/metadata/catalog/findAll', {})
	}));
	const records = $derived(query.data?.records ?? []);

	const saveMutation = createMutation(() => ({
		mutationFn: async (item: Catalog) => {
			return await post(`/data-production/metadata/catalog/${editingItem ? 'update' : 'save'}`, { data: item })
		},
		onSuccess: () => {
			message.success('保存成功');
			dialogOpen = false;
			editingItem = null;
			queryClient.invalidateQueries({ queryKey: ['catalogs'] });
		}
	}));

	const deleteMutation = createMutation(() => ({
		mutationFn: async (item: Catalog) => {
			await post('/data-production/metadata/catalog/deleteById', { data: { id: item.id } });
		},
		onSuccess: () => {
			message.success('删除成功');
			queryClient.invalidateQueries({ queryKey: ['catalogs'] });
		}
	}));

	const columns: DataTableColumn<Catalog>[] = [
		{ key: 'name', label: '目录名称', sortable: true, cardTitle: true },
		{ key: 'code', label: '目录编码', sortable: true },
		{ key: 'sortOrder', label: '排序号' }
	];

	const rowActions: DataTableRowAction<Catalog>[] = [
		{
			key: 'edit',
			label: '编辑',
			icon: 'edit',
			variant: 'ghost',
			onClick: (row) => openEdit(row)
		},
		{
			key: 'delete',
			label: '删除',
			icon: 'trash',
			variant: 'ghost',
			onClick: async (item) => {
				const ok = await confirm.open({
					content: `确定删除目录 "${item.name}" 吗？`,
					type: 'danger'
				});
				if (ok) deleteMutation.mutate(item);
			}
		}
	];
</script>

{#snippet toolbar()}
	<Button onclick={openCreate}><Icon name="plus" size={16} /><span>新增目录</span></Button>
{/snippet}

<div class="min-h-0 flex flex-1 flex-col gap-4">
	<DataTable {records} {columns} keyField="id" loading={query.isPending} {rowActions} {toolbar} />
</div>

{#if dialogOpen}
	<div
		class="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
		onclick={() => (dialogOpen = false)}
	>
		<div
			class="w-full max-w-lg rounded-lg bg-white p-6 shadow-xl dark:bg-gray-900"
			onclick={(e) => e.stopPropagation()}
		>
			<h2 class="mb-4 text-lg font-semibold">{editingItem ? '编辑目录' : '新增目录'}</h2>
			<form
				class="space-y-4"
				onsubmit={(e) => {
					e.preventDefault();
					handleSave();
				}}
			>
				<DataFormItem label="名称" labelWidth="5rem">
					<Input bind:value={formName} />
				</DataFormItem>
				<DataFormItem label="编码" labelWidth="5rem">
					<Input bind:value={formCode} />
				</DataFormItem>
				<DataFormItem label="排序号" labelWidth="5rem">
					<Input type="number" bind:value={formSortOrder} />
				</DataFormItem>
				<div class="flex justify-end gap-2">
					<Button variant="outline" onclick={() => (dialogOpen = false)}>取消</Button>
					<Button type="submit">保存</Button>
				</div>
			</form>
		</div>
	</div>
{/if}
