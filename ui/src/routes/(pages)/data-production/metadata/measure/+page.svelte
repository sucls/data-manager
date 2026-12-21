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
	import type { Measure } from '$lib/app-types';
	import type { Pager, PagerRecords } from '$lib/types/common';
	import { post } from '$lib/common/http';
import { createQuery, createMutation } from '@tanstack/svelte-query';

	let filterData = $state<Partial<Measure>>({});
	let pager = $state<Pager>({ pageIndex: 1, pageSize: 30 });
	let selectedIds = $state<string[]>([]);

	let dialogOpen = $state(false);
	let editingItem = $state<Measure | null>(null);
	let formName = $state('');
	let formCode = $state('');
	let formDesc = $state('');
	let formDataType: Measure['dataType'] = $state('integer');
	let formAgg: Measure['aggregationMethod'] = $state('sum');
	let formUnit = $state('');
	let formStatus: 'active' | 'inactive' = $state('active');

	const queryKey = $derived([
		'measures',
		{ pageIndex: pager.pageIndex, pageSize: pager.pageSize },
		{ ...filterData }
	]);
	const query = createQuery<PagerRecords<Measure>>(() => ({
		queryKey,
		queryFn: () =>
			fetch('/api/data-production/metadata/measure/findByPager', {
				method: 'POST',
				body: JSON.stringify({ pager, filter: filterData }),
				headers: { 'Content-Type': 'application/json' }
			}).then((r) => r.json())
	}));
	const records = $derived(query.data?.records ?? []);
	const total = $derived(query.data?.total ?? 0);

	const saveMutation = createMutation(() => ({
		mutationFn: async (item: Measure) => {
			const res = await fetch(
				`/api/data-production/metadata/measure/${editingItem ? 'update' : 'save'}`,
				{
					method: 'POST',
					body: JSON.stringify(item),
					headers: { 'Content-Type': 'application/json' }
				}
			);
			return res.json();
		},
		onSuccess: () => {
			message.success('保存成功');
			dialogOpen = false;
			editingItem = null;
			queryClient.invalidateQueries({ queryKey: ['measures'] });
		},
		onError: () => message.error('保存失败')
	}));

	const deleteMutation = createMutation(() => ({
		mutationFn: async (item: Measure) => {
			await fetch('/api/data-production/metadata/measure/deleteById', {
				method: 'POST',
				body: JSON.stringify({ id: item.id }),
				headers: { 'Content-Type': 'application/json' }
			});
		},
		onSuccess: () => {
			message.success('删除成功');
			queryClient.invalidateQueries({ queryKey: ['measures'] });
		},
		onError: () => message.error('删除失败')
	}));

	const columns: DataTableColumn<Measure>[] = [
		{ key: 'name', label: '度量名称', sortable: true, cardTitle: true },
		{ key: 'code', label: '度量编码', sortable: true },
		{ key: 'dataType', label: '数据类型', sortable: true },
		{ key: 'aggregationMethod', label: '聚合方式' },
		{ key: 'unit', label: '单位' },
		{ key: 'status', label: '状态' }
	];

	const rowActions: DataTableRowAction<Measure>[] = [
		{ key: 'edit', label: '编辑', icon: 'edit', variant: 'ghost', onClick: (row) => openEdit(row) },
		{
			key: 'delete',
			label: '删除',
			icon: 'trash',
			variant: 'ghost',
			onClick: async (item) => {
				const ok = await confirm.open({
					content: `确定删除度量 "${item.name}" 吗？`,
					type: 'danger'
				});
				if (ok) deleteMutation.mutate(item);
			}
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
		formDataType = 'integer';
		formAgg = 'sum';
		formUnit = '';
		formStatus = 'active';
		dialogOpen = true;
	}

	function openEdit(item: Measure) {
		editingItem = item;
		formName = item.name;
		formCode = item.code;
		formDesc = item.description;
		formDataType = item.dataType;
		formAgg = item.aggregationMethod;
		formUnit = item.unit ?? '';
		formStatus = item.status;
		dialogOpen = true;
	}

	function handleSubmit() {
		const item: Measure = {
			id: editingItem?.id ?? crypto.randomUUID(),
			name: formName,
			code: formCode,
			description: formDesc,
			dataType: formDataType,
			aggregationMethod: formAgg,
			unit: formUnit || undefined,
			decimalPlaces: editingItem?.decimalPlaces ?? 2,
			sortOrder: editingItem?.sortOrder ?? 0,
			status: formStatus,
			createdAt: editingItem?.createdAt ?? new Date().toISOString()
		};
		saveMutation.mutate(item);
	}
</script>

{#snippet toolbar()}
	<Button onclick={openCreate}><Icon name="plus" size={16} /><span>新增度量</span></Button>
{/snippet}

{#snippet filterSection()}
	<form
		class="flex flex-wrap items-end gap-4 rounded-lg border bg-card p-4"
		onsubmit={(e) => e.preventDefault()}
	>
		<DataFormItem label="名称" labelWidth="4rem"
			><Input
				type="text"
				placeholder="请输入度量名称"
				class="h-8 w-48 text-[14px]"
				bind:value={filterData.name}
			/></DataFormItem
		>
		<div class="flex items-center gap-2">
			<Button onclick={() => (pager = { pageIndex: 1, pageSize: pager.pageSize })}
				><Icon name="search" size={16} />查询</Button
			>
			<Button variant="outline" onclick={resetFilter}><Icon name="refresh" size={16} />重置</Button>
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
			<h2 class="mb-4 text-lg font-semibold">{editingItem ? '编辑度量' : '新增度量'}</h2>
			<form
				class="space-y-4"
				onsubmit={(e) => {
					e.preventDefault();
					handleSubmit();
				}}
			>
				<DataFormItem label="名称" labelWidth="5rem"><Input bind:value={formName} /></DataFormItem>
				<DataFormItem label="编码" labelWidth="5rem"><Input bind:value={formCode} /></DataFormItem>
				<DataFormItem label="数据类型" labelWidth="5rem">
					<select class="h-9 w-full rounded-md border px-3 text-sm" bind:value={formDataType}>
						<option value="integer">整数</option><option value="decimal">小数</option><option
							value="percentage">百分比</option
						><option value="currency">货币</option>
					</select>
				</DataFormItem>
				<DataFormItem label="聚合方式" labelWidth="5rem">
					<select class="h-9 w-full rounded-md border px-3 text-sm" bind:value={formAgg}>
						<option value="sum">求和</option><option value="avg">平均</option><option value="count"
							>计数</option
						><option value="max">最大</option><option value="min">最小</option><option value="none"
							>无</option
						>
					</select>
				</DataFormItem>
				<DataFormItem label="单位" labelWidth="5rem"><Input bind:value={formUnit} /></DataFormItem>
				<div class="flex justify-end gap-2">
					<Button variant="outline" onclick={() => (dialogOpen = false)}>取消</Button>
					<Button type="submit" disabled={saveMutation.isPending}>保存</Button>
				</div>
			</form>
		</div>
	</div>
{/if}
