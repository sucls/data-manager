<script lang="ts" module>
	/* eslint-disable @typescript-eslint/no-explicit-any */
	import type { Snippet } from 'svelte';
	import type { DataTableColumn, DataTableKeyField } from './DataTable.svelte';

	export interface DataTableCardProps<T = any> {
		records: T[];
		columns: DataTableColumn<T>[];
		/** 记录唯一标识字段，支持单个字段或多个字段组合 */
		keyField?: DataTableKeyField;
		/** 卡片视图每行展示列数 */
		cardCols?: number;
		/** 卡片视图间距（Tailwind gap 数值，如 2/3/4） */
		cardGap?: number;
		/** 是否显示加载状态 */
		loading?: boolean;
		/** 无数据时显示的文本 */
		emptyText?: string;
		/** 自定义卡片项 Snippet，参数为 record */
		cardItem?: Snippet<[T]>;
		/** 自定义卡片操作区 Snippet，参数为 record */
		actions?: Snippet<[T]>;
		/** 自定义空状态 Snippet */
		empty?: Snippet;
	}
</script>

<script lang="ts" generics="T extends Record<string, any> = Record<string, any>">
	import * as Card from '$lib/components/ui/card';
	import { getCellDisplayValue } from './cell-utils';

	let {
		records,
		columns,
		keyField = 'id',
		cardCols = 5,
		cardGap = 4,
		loading = false,
		emptyText = '暂无数据',
		cardItem,
		actions,
		empty
	}: DataTableCardProps<T> = $props();

	const visibleColumns = $derived(columns.filter((c) => c.visible !== false));
	const cardTitleColumn = $derived(visibleColumns.find((c) => c.cardTitle) ?? visibleColumns[0]);
	const cardSubtitleColumn = $derived(visibleColumns.find((c) => c.cardSubtitle));

	function getKey(record: T): string {
		const fields = Array.isArray(keyField) ? keyField : [keyField];
		return fields.map((f) => String((record as Record<string, unknown>)[f])).join('|');
	}

	function getCellValue(record: T, column: DataTableColumn<T>, index: number): string | number {
		return getCellDisplayValue(record, column, index);
	}
</script>

{#if loading}
	<div class="flex h-32 items-center justify-center text-muted-foreground">加载中...</div>
{:else if records.length === 0}
	<div class="flex h-32 items-center justify-center text-muted-foreground">
		{#if empty}
			{@render empty()}
		{:else}
			{emptyText}
		{/if}
	</div>
{:else}
	<div
		class="grid min-w-0"
		style="gap: {cardGap * 0.25}rem; grid-template-columns: repeat({cardCols}, minmax(0, 1fr));"
	>
		{#each records as record, index (getKey(record))}
			{#if cardItem}
				{@render cardItem(record)}
			{:else}
				<Card.Root class="gap-2">
					<Card.Header>
						<div class="flex items-start justify-between gap-2">
							<div class="min-w-0 flex-1">
								<Card.Title class="truncate text-base">
									{#if cardTitleColumn?.cell}
										{@render cardTitleColumn.cell(record as never, index)}
									{:else}
										{cardTitleColumn ? getCellValue(record, cardTitleColumn, index) : ''}
									{/if}
								</Card.Title>
								{#if cardSubtitleColumn}
									<Card.Description class="truncate">
										{#if cardSubtitleColumn.cell}
											{@render cardSubtitleColumn.cell(record as never, index)}
										{:else}
											{getCellValue(record, cardSubtitleColumn, index)}
										{/if}
									</Card.Description>
								{/if}
							</div>
						</div>
					</Card.Header>
					<Card.Content class="space-y-1 text-sm">
						{#each visibleColumns.filter((c) => c !== cardTitleColumn && c !== cardSubtitleColumn) as col (col.key)}
							<p class="text-muted-foreground">
								<span class="text-foreground/80">{col.label}：</span>
								{#if col.cell}
									{@render col.cell(record as never, index)}
								{:else}
									{getCellValue(record, col, index)}
								{/if}
							</p>
						{/each}
					</Card.Content>
					{#if actions}
						<div class="flex justify-end gap-2 px-5">
							{@render actions(record)}
						</div>
					{/if}
				</Card.Root>
			{/if}
		{/each}
	</div>
{/if}
