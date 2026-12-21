<script lang="ts">
	import { Button, Input } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message, confirm } from '$lib/utils/message';
	import { queryClient } from '$lib/common/query/query-client';
	import {
		DataTable,
		type DataTableColumn,
		type DataTableRowAction,
		type DataTableSort
	} from '$lib/page-components/data-table';
	import { DataFormItem } from '$lib/page-components/data-form';
	import type { Dimension } from '$lib/app-types';
	import type { Pager, PagerRecords } from '$lib/types/common';
	import { post } from '$lib/common/http';
import { createQuery, createMutation } from '@tanstack/svelte-query';

	let filterData = $state<Partial<Dimension>>({});
	let pager = $state<Pager>({ pageIndex: 1, pageSize: 30 });
	let selectedIds = $state<string[]>([]);
	let sortBy = $state<Partial<Dimension>>({});

	let dialogOpen = $state(false);
	let editingItem = $state<Dimension | null>(null);
	// 表单绑定变量
	let formName = $state('');
	let formCode = $state('');
	let formDesc = $state('');
	let formDataType: Dimension['dataType'] = $state('string');
	let formStatus: 'active' | 'inactive' = $state('active');

	const queryKey = $derived([
		'dimensions',
		{ pageIndex: pager.pageIndex, pageSize: pager.pageSize },
		{ ...filterData },
		{ ...sortBy }
	]);

	const query = createQuery<PagerRecords<Dimension>>(() => ({
		queryKey,
		queryFn: () =>
			post('/data-production/metadata/dimension/findByPager', { data: { pager, filter: filterData, sort: sortBy } })
	}));

	const records = $derived(query.data?.records ?? []);
	const total = $derived(query.data?.total ?? 0);

	const saveMutation = createMutation(() => ({
		mutationFn: async (item: Dimension) => {
			return await post(`/data-production/metadata/dimension/${editingItem ? 'update' : 'save'}`, { data: item })
		},
		onSuccess: () => {
			message.success('保存成功');
			dialogOpen = false;
			editingItem = null;
			queryClient.invalidateQueries({ queryKey: ['dimensions'] });
		},
		onError: () => message.error('保存失败')
	}));

	const deleteMutation = createMutation(() => ({
		mutationFn: async (item: Dimension) => {
			await post('/data-production/metadata/dimension/deleteById', { data: { id: item.id } });
		},
		onSuccess: () => {
			message.success('删除成功');
			queryClient.invalidateQueries({ queryKey: ['dimensions'] });
		},
		onError: () => message.error('删除失败')
	}));

	const columns: DataTableColumn<Dimension>[] = [
		{ key: 'name', label: '维度名称', sortable: true, cardTitle: true },
		{ key: 'code', label: '维度编码', sortable: true },
		{ key: 'dataType', label: '数据类型', sortable: true, cardSubtitle: true },
		{ key: 'status', label: '状态' }
	];

	const rowActions: DataTableRowAction<Dimension>[] = [
		{
			key: 'items',
			label: '项管理',
			icon: 'list',
			variant: 'ghost',
			onClick: (row) => {
				window.location.href = '/data-production/metadata/dimension-items?dimensionId=' + row.id + '&name=' + encodeURIComponent(row.name);
			}
		},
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
			onClick: handleDelete
		}
	];

	function resetFilter() {
		filterData = {};
		pager = { pageIndex: 1, pageSize: pager.pageSize };
	}

	function openCreate() {
		editingItem = null;
		formName = '';
		formCode = '';
		formDesc = '';
		formDataType = 'string';
		formStatus = 'active';
		dialogOpen = true;
	}

	function openEdit(item: Dimension) {
		editingItem = item;
		formName = item.name;
		formCode = item.code;
		formDesc = item.description;
		formDataType = item.dataType;
		formStatus = item.status;
		dialogOpen = true;
	}

	function handleSubmit() {
		const item: Dimension = {
			id: editingItem?.id ?? crypto.randomUUID(),
			name: formName,
			code: formCode,
			description: formDesc,
			dataType: formDataType,
			sortOrder: editingItem?.sortOrder ?? 0,
			status: formStatus,
			createdAt: editingItem?.createdAt ?? new Date().toISOString()
		};
		saveMutation.mutate(item);
	}

	async function handleDelete(item: Dimension) {
		const ok = await confirm.open({ content: `确定删除维度 "${item.name}" 吗？`, type: 'danger' });
		if (ok) deleteMutation.mutate(item);
	}

	function handleSortChange(sort: DataTableSort) {
		sortBy = sort.field ? ({ [sort.field]: sort.direction } as Partial<Dimension>) : {};
	}
</script>

{#snippet toolbar()}
	<Button onclick={openCreate}>
		<Icon name="plus" size={16} />
		<span>新增维度</span>
	</Button>
{/snippet}

{#snippet filterSection()}
	<form
		class="flex flex-wrap items-end gap-4 rounded-lg border bg-card p-4"
		onsubmit={(e) => e.preventDefault()}
	>
		<DataFormItem label="名称" labelWidth="4rem">
			<Input
				type="text"
				placeholder="请输入维度名称"
				class="h-8 w-48 text-[14px]"
				bind:value={filterData.name}
			/>
		</DataFormItem>
		<DataFormItem label="编码" labelWidth="4rem">
			<Input
				type="text"
				placeholder="请输入维度编码"
				class="h-8 w-48 text-[14px]"
				bind:value={filterData.code}
			/>
		</DataFormItem>
		<div class="flex items-center gap-2">
			<Button onclick={() => (pager = { pageIndex: 1, pageSize: pager.pageSize })}>
				<Icon name="search" size={16} />查询
			</Button>
			<Button variant="outline" onclick={resetFilter}>
				<Icon name="refresh" size={16} />重置
			</Button>
		</div>
	</form>
{/snippet}

<div class="min-h-0 flex flex-1 flex-col gap-4">
	<DataTable
		{records}
		{columns}
		keyField="id"
		showRowNumber
		selectable
		bind:selectedIds
		bind:pageIndex={pager.pageIndex}
		bind:pageSize={pager.pageSize}
		{total}
		pagination="server"
		loading={query.isPending}
		sortable
		resizable
		onSortChange={handleSortChange}
		{rowActions}
		{toolbar}
		filter={filterSection}
	/>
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
			<h2 class="mb-4 text-lg font-semibold">{editingItem ? '编辑维度' : '新增维度'}</h2>
			<form
				class="space-y-4"
				onsubmit={(e) => {
					e.preventDefault();
					handleSubmit();
				}}
			>
				<DataFormItem label="名称" labelWidth="5rem">
					<Input bind:value={formName} />
				</DataFormItem>
				<DataFormItem label="编码" labelWidth="5rem">
					<Input bind:value={formCode} />
				</DataFormItem>
				<DataFormItem label="数据类型" labelWidth="5rem">
					<select class="h-9 w-full rounded-md border px-3 text-sm" bind:value={formDataType}>
						<option value="string">文本</option>
						<option value="number">数字</option>
						<option value="date">日期</option>
						<option value="boolean">布尔</option>
					</select>
				</DataFormItem>
				<DataFormItem label="状态" labelWidth="5rem">
					<select class="h-9 w-full rounded-md border px-3 text-sm" bind:value={formStatus}>
						<option value="active">启用</option>
						<option value="inactive">停用</option>
					</select>
				</DataFormItem>
				<div class="flex justify-end gap-2">
					<Button variant="outline" onclick={() => (dialogOpen = false)}>取消</Button>
					<Button type="submit" disabled={saveMutation.isPending}>保存</Button>
				</div>
			</form>
		</div>
	</div>
{/if}
