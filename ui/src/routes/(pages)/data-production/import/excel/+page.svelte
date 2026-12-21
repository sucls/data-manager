<script lang="ts">
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import type { PagerRecords } from '$lib/types/common';
	import type { ImportRecord } from '$lib/app-types';
	import { createQuery } from '@tanstack/svelte-query';
	import { message } from '$lib/utils/message';
	import { DataTable, type DataTableColumn } from '$lib/page-components/data-table';
	import type { Pager } from '$lib/types/common';

	let pager = $state<Pager>({ pageIndex: 1, pageSize: 20 });

	const query = createQuery<PagerRecords<ImportRecord>>(() => ({
		queryKey: ['import-excel', pager],
		queryFn: () =>
			fetch('/api/data-production/import/findByPager', {
				method: 'POST',
				body: JSON.stringify({ pager, filter: { fileType: 'excel' } }),
				headers: { 'Content-Type': 'application/json' }
			}).then((r) => r.json())
	}));

	const columns: DataTableColumn<ImportRecord>[] = [
		{ key: 'fileName', label: '文件名', cardTitle: true },
		{ key: 'fileType', label: '类型' },
		{ key: 'rowCount', label: '行数' },
		{ key: 'status', label: '状态' },
		{ key: 'createdAt', label: '导入时间' }
	];
</script>

{#snippet toolbar()}
	<Button onclick={() => message.info('Excel 导入功能开发中')}
		><Icon name="upload" size={16} /><span>上传 Excel</span></Button
	>
{/snippet}

<div class="flex flex-1 flex-col gap-4">
	<h1 class="text-2xl font-bold">Excel 导入</h1>
	<DataTable
		records={query.data?.records ?? []}
		{columns}
		keyField="id"
		{toolbar}
		bind:pageIndex={pager.pageIndex}
		bind:pageSize={pager.pageSize}
		total={query.data?.total ?? 0}
		pagination="server"
		loading={query.isPending}
	/>
</div>
