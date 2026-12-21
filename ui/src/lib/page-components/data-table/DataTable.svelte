<script lang="ts" module>
	/* eslint-disable @typescript-eslint/no-explicit-any */
	import type { Snippet } from 'svelte';

	/** 表格主键字段类型，支持单个字段或多个字段组合 */
	export type DataTableKeyField = string | string[];

	/** 列基础属性 */
	export interface DataTableColumnBase {
		/** 列对应的数据字段名 */
		key: string;
		/** 列头显示文本 */
		label: string;
		/** 列宽度，支持 CSS 宽度值，如 `120px`、`10rem` */
		width?: string;
		/** 单元格内容对齐方式 */
		align?: 'left' | 'center' | 'right';
		/** 是否显示该列，默认 true */
		visible?: boolean;
		/** 列数据类型，用于内置渲染，如 text、number、date、datetime、boolean */
		type?: string;
		/** 代码集名称，按代码集将 code 转换为 text */
		codemap?: string;
	}

	/** 列排序相关属性 */
	export interface DataTableColumnSortable {
		/** 该列是否支持点击表头排序 */
		sortable?: boolean;
	}

	/** 卡片视图列属性 */
	export interface DataTableColumnCard {
		/** 在卡片视图中是否作为标题列 */
		cardTitle?: boolean;
		/** 在卡片视图中是否作为副标题列 */
		cardSubtitle?: boolean;
	}

	/** 列行内编辑属性 */
	export interface DataTableColumnEditable {
		/** 该列是否支持行内编辑 */
		editable?: boolean;
	}

	/** 列渲染相关属性 */
	export interface DataTableColumnRender<T = any> {
		/** 格式化函数，用于将原始值转换为显示文本 */
		formatter?: (value: unknown, record: T, index: number) => string | number;
		/** 自定义单元格渲染 Snippet，参数为 (record, index) */
		cell?: Snippet<[T, number]>;
		/** 自定义表头渲染 Snippet */
		header?: Snippet;
	}

	/** 表格列配置 */
	export interface DataTableColumn<T = any>
		extends
			DataTableColumnBase,
			DataTableColumnSortable,
			DataTableColumnCard,
			DataTableColumnEditable,
			DataTableColumnRender<T> {}

	/** 排序状态 */
	export interface DataTableSort {
		/** 当前排序字段，null 表示未排序 */
		field: string | null;
		/** 排序方向，null 表示未排序 */
		direction: 'asc' | 'desc' | null;
	}

	/** 表格数据与列基础属性 */
	export interface DataTableBaseProps<T = any> {
		/** 表格数据记录数组 */
		records: T[];
		/** 列配置数组 */
		columns: DataTableColumn<T>[];
		/**
		 * 记录唯一标识字段。
		 * - 传入字符串时使用单个字段，如 `'id'`
		 * - 传入字符串数组时使用多个字段组合，如 `['id', 'name']`
		 */
		keyField?: DataTableKeyField;
		/** 是否显示行号 */
		showRowNumber?: boolean;
	}

	/** 行选择相关属性 */
	export interface DataTableSelectionProps {
		/** 是否开启行选择（复选框） */
		selectable?: boolean;
		/** 受控选中的记录 ID 列表 */
		selectedIds?: string[];
		/** 选中状态变化回调 */
		onSelectionChange?: (selectedIds: string[]) => void;
	}

	/** 分页相关属性 */
	export interface DataTablePaginationProps {
		/** 当前页码，从 1 开始 */
		pageIndex?: number;
		/** 每页条数 */
		pageSize?: number;
		/** 可选的每页条数列表 */
		pageSizeOptions?: number[];
		/** 总记录数 */
		total?: number;
		/**
		 * 分页模式。
		 * - `'client'`：前端本地分页
		 * - `'server'`：服务端分页，组件内部不做排序/切片
		 * - `false`：不分页
		 */
		pagination?: 'client' | 'server' | false;
		/** 页码变化回调 */
		onPageIndexChange?: (pageIndex: number) => void;
		/** 每页条数变化回调 */
		onPageSizeChange?: (pageSize: number) => void;
	}

	/** 排序相关属性 */
	export interface DataTableSortProps {
		/** 是否开启表头排序 */
		sortable?: boolean;
		/** 受控排序字段 */
		sortField?: string | null;
		/** 受控排序方向 */
		sortDirection?: 'asc' | 'desc' | null;
		/** 排序变化回调 */
		onSortChange?: (sort: DataTableSort) => void;
	}

	/** 视图与布局相关属性 */
	export interface DataTableViewProps {
		/** 表头是否 sticky 吸顶 */
		stickyHeader?: boolean;
		/** 是否以卡片视图展示 */
		cardView?: boolean;
		/** 是否显示表格/卡片视图切换按钮 */
		viewToggle?: boolean;
		/** 是否显示列配置下拉菜单 */
		columnConfig?: boolean;
		/** 是否支持拖拽调整列宽 */
		resizable?: boolean;
		/** 卡片视图每行展示列数 */
		cardCols?: number;
		/** 卡片视图间距（Tailwind gap 数值，如 2/3/4） */
		cardGap?: number;
	}

	/** 行内编辑相关属性 */
	export interface DataTableEditingProps<T = any> {
		/** 全局开启行内编辑 */
		editable?: boolean;
		/** 行内编辑提交回调，参数为 (record, key, value) */
		onEdit?: (record: T, key: string, value: unknown) => void;
	}

	/** 通用交互属性 */
	export interface DataTableInteractionProps<T = any> {
		/** 是否显示加载状态 */
		loading?: boolean;
		/** 无数据时显示的文本 */
		emptyText?: string;
		/** 行自定义类名，支持字符串或函数返回 */
		rowClass?: string | ((record: T, index: number) => string);
		/** 行点击回调 */
		onRowClick?: (record: T) => void;
	}

	/** 操作区与 Snippet 插槽属性 */
	export interface DataTableActionProps<T = any> {
		/** 顶部工具栏 Snippet */
		toolbar?: Snippet;
		/** 批量操作区 Snippet，选中记录后显示 */
		batchActions?: Snippet;
		/** 筛选表单区 Snippet */
		filter?: Snippet;
		/** 自定义行操作区 Snippet，参数为 record；优先级高于 rowActions */
		actions?: Snippet<[T]>;
		/** 自定义空状态 Snippet */
		empty?: Snippet;
		/** 自定义卡片项 Snippet，参数为 record */
		cardItem?: Snippet<[T]>;
		/**
		 * 自定义底部信息区 Snippet，参数为 { total, selectedCount }
		 * 未传入时使用默认展示
		 */
		footer?: Snippet<[{ total: number; selectedCount: number }]>;
		/** 行级操作配置，优先级低于 actions snippet */
		rowActions?: DataTableRowAction<T>[];
		/** 行级操作展示模式：icon 悬浮显示 label，text 直接显示文字 */
		actionsMode?: 'icon' | 'text';
	}

	/** DataTable 完整属性，由多个业务接口组合而成 */
	export interface DataTableProps<T = any>
		extends
			DataTableBaseProps<T>,
			DataTableSelectionProps,
			DataTablePaginationProps,
			DataTableSortProps,
			DataTableViewProps,
			DataTableEditingProps<T>,
			DataTableInteractionProps<T>,
			DataTableActionProps<T> {}

	/** 行级操作按钮配置 */
	export interface DataTableRowAction<T = any> {
		/** 操作唯一标识 */
		key: string;
		/** 操作按钮文本 */
		label: string;
		/** 操作按钮图标名称 */
		icon?: string;
		/** 按钮变体样式 */
		variant?: 'default' | 'outline' | 'ghost' | 'destructive' | 'secondary' | 'link';
		/** 点击回调，参数为当前记录 */
		onClick: (record: T) => void;
	}
</script>

<script lang="ts" generics="T extends Record<string, any> = Record<string, any>">
	import { SvelteMap, SvelteSet } from 'svelte/reactivity';
	import { Button, Checkbox, Input } from '$lib/components/ui';
	import * as Table from '$lib/components/ui/table';
	import * as DropdownMenu from '$lib/components/ui/dropdown-menu';
	import * as Tooltip from '$lib/components/ui/tooltip';
	import { Icon } from '$lib/icons';
	import { cn } from '$lib/utils';
	import { getCellDisplayValue } from './cell-utils';
	import DataPagination from './DataPagination.svelte';
	import DataTableToolbar from './DataTableToolbar.svelte';
	import DataTableCard from './DataTableCard.svelte';

	let {
		records,
		columns,
		keyField = 'id',
		showRowNumber = false,
		selectable = false,
		selectedIds: controlledSelectedIds = $bindable(),
		pageIndex: controlledPageIndex = $bindable(),
		pageSize: controlledPageSize = $bindable(),
		pageSizeOptions = [10, 20, 50, 100],
		total: controlledTotal,
		pagination = 'client',
		loading = false,
		emptyText = '暂无数据',
		stickyHeader = true,
		cardView: controlledCardView = $bindable(),
		viewToggle = false,
		columnConfig = true,
		resizable = false,
		sortable = false,
		sortField: controlledSortField = $bindable(),
		sortDirection: controlledSortDirection = $bindable(),
		rowClass,
		onSelectionChange,
		onPageIndexChange,
		onPageSizeChange,
		onSortChange,
		onRowClick,
		editable = false,
		onEdit,
		toolbar,
		batchActions,
		filter,
		actions,
		empty,
		cardItem,
		footer,
		rowActions,
		actionsMode = 'icon',
		cardCols = 5,
		cardGap = 4
	}: DataTableProps<T> = $props();

	let internalSelectedIds = new SvelteSet<string>();
	let internalPageIndex = $state(1);
	let internalPageSize = $state(50);
	let internalCardView = $state(false);
	let internalSortField = $state<string | null>(null);
	let internalSortDirection = $state<'asc' | 'desc' | null>(null);
	let visibleColumnKeys = new SvelteSet<string>();
	let columnWidths = new SvelteMap<string, number>();
	let editingCell = $state<{ recordKey: string; key: string } | null>(null);
	let editingValue = $state('');

	$effect(() => {
		if (visibleColumnKeys.size === 0 && columns.length > 0) {
			columns.filter((c) => c.visible !== false).forEach((c) => visibleColumnKeys.add(c.key));
		}
	});

	const isSelectedControlled = $derived(controlledSelectedIds !== undefined);
	const isPageIndexControlled = $derived(controlledPageIndex !== undefined);
	const isPageSizeControlled = $derived(controlledPageSize !== undefined);
	const isCardViewControlled = $derived(controlledCardView !== undefined);
	const isSortControlled = $derived(
		controlledSortField !== undefined && controlledSortDirection !== undefined
	);

	const selectedSet = $derived(
		isSelectedControlled ? new SvelteSet<string>(controlledSelectedIds) : internalSelectedIds
	);
	const pageIndex = $derived(controlledPageIndex ?? internalPageIndex);
	const pageSize = $derived(controlledPageSize ?? internalPageSize);
	const cardView = $derived(controlledCardView ?? internalCardView);
	const sortField = $derived(controlledSortField ?? internalSortField);
	const sortDirection = $derived(controlledSortDirection ?? internalSortDirection);

	const visibleColumns = $derived(columns.filter((c) => visibleColumnKeys.has(c.key)));

	const processedRecords = $derived.by(() => {
		let data = records.slice();
		// 服务端分页时排序由外部处理，组件内部不做排序
		if (pagination !== 'server' && sortable && sortField && sortDirection) {
			data.sort((a, b) => {
				const av = a[sortField];
				const bv = b[sortField];
				if (av === bv) return 0;
				if (av == null) return 1;
				if (bv == null) return -1;
				const result = av > bv ? 1 : -1;
				return sortDirection === 'asc' ? result : -result;
			});
		}
		return data;
	});

	const total = $derived(controlledTotal ?? processedRecords.length);
	const totalPages = $derived(Math.max(1, Math.ceil(total / pageSize)));
	const pageRecords = $derived(
		pagination === 'client'
			? processedRecords.slice((pageIndex - 1) * pageSize, pageIndex * pageSize)
			: processedRecords
	);
	const startIndex = $derived((pageIndex - 1) * pageSize);

	const allPageSelected = $derived(
		selectable && pageRecords.length > 0 && pageRecords.every((r) => selectedSet.has(getKey(r)))
	);

	const selectedCount = $derived(selectedSet.size);

	/** 根据 keyField 获取记录唯一标识，支持多字段组合 */
	function getKey(record: T): string {
		const fields = Array.isArray(keyField) ? keyField : [keyField];
		return fields.map((f) => String(record[f])).join('|');
	}

	/** 解析单元格显示值，优先使用列定义的 formatter，其次 codemap / type */
	function getCellValue(record: T, column: DataTableColumn<T>, index: number): string | number {
		return getCellDisplayValue(record, column, index);
	}

	/** 同步选中状态到受控/非受控源，并触发回调 */
	function commitSelection(next: SvelteSet<string>) {
		const list = [...next];
		if (isSelectedControlled) {
			controlledSelectedIds = list;
		} else {
			internalSelectedIds = next;
		}
		onSelectionChange?.(list);
	}

	/** 切换当前页所有行的选中状态 */
	function toggleSelectAll() {
		const keys = pageRecords.map((r) => getKey(r));
		const next = new SvelteSet(selectedSet);
		if (allPageSelected) {
			keys.forEach((k) => next.delete(k));
		} else {
			keys.forEach((k) => next.add(k));
		}
		commitSelection(next);
	}

	/** 切换单条记录的选中状态 */
	function toggleSelect(record: T) {
		const key = getKey(record);
		const next = new SvelteSet(selectedSet);
		if (next.has(key)) {
			next.delete(key);
		} else {
			next.add(key);
		}
		commitSelection(next);
	}

	/** 设置当前页码并触发回调 */
	function setPageIndex(next: number) {
		const clamped = Math.min(totalPages, Math.max(1, next));
		if (isPageIndexControlled) {
			controlledPageIndex = clamped;
		} else {
			internalPageIndex = clamped;
		}
		onPageIndexChange?.(clamped);
	}

	/** 设置每页条数并回到第一页 */
	function setPageSize(next: number) {
		if (isPageSizeControlled) {
			controlledPageSize = next;
			controlledPageIndex = 1;
		} else {
			internalPageSize = next;
			internalPageIndex = 1;
		}
		onPageSizeChange?.(next);
	}

	/** 切换列排序状态：asc -> desc -> 取消 */
	function toggleSort(column: DataTableColumn<T>) {
		if (!sortable || !column.sortable) return;
		let nextField: string | null = column.key;
		let nextDirection: 'asc' | 'desc' | null = 'asc';
		if (sortField === column.key) {
			if (sortDirection === 'asc') nextDirection = 'desc';
			else if (sortDirection === 'desc') {
				nextField = null;
				nextDirection = null;
			}
		}
		if (isSortControlled) {
			controlledSortField = nextField;
			controlledSortDirection = nextDirection;
		} else {
			internalSortField = nextField;
			internalSortDirection = nextDirection;
		}
		onSortChange?.({ field: nextField, direction: nextDirection });
	}

	/** 切换列的显示/隐藏 */
	function toggleColumn(key: string) {
		if (visibleColumnKeys.has(key)) {
			visibleColumnKeys.delete(key);
		} else {
			visibleColumnKeys.add(key);
		}
	}

	/** 切换表格/卡片视图 */
	function toggleCardView() {
		const next = !cardView;
		if (isCardViewControlled) {
			controlledCardView = next;
		} else {
			internalCardView = next;
		}
	}

	/** 获取列样式（支持自定义拖拽宽度） */
	function getColumnStyle(column: DataTableColumn<T>): string | undefined {
		if (columnWidths.has(column.key)) {
			const w = columnWidths.get(column.key)!;
			return `width: ${w}px; min-width: ${w}px`;
		}
		if (column.width) {
			return `width: ${column.width}; min-width: ${column.width}`;
		}
		return undefined;
	}

	/** 开始拖拽调整列宽 */
	function startResize(e: MouseEvent, column: DataTableColumn<T>) {
		e.preventDefault();
		const handle = e.currentTarget as HTMLElement;
		const th = handle.closest('th');
		const startX = e.clientX;
		const startWidth = th ? th.getBoundingClientRect().width : 120;

		function onMove(ev: MouseEvent) {
			columnWidths.set(column.key, Math.max(60, startWidth + ev.clientX - startX));
		}

		function onUp() {
			window.removeEventListener('mousemove', onMove);
			window.removeEventListener('mouseup', onUp);
		}

		window.addEventListener('mousemove', onMove);
		window.addEventListener('mouseup', onUp);
	}

	/** 判断指定单元格是否处于编辑状态 */
	function isEditing(record: T, key: string): boolean {
		return editingCell?.recordKey === getKey(record) && editingCell?.key === key;
	}

	/** 开始编辑单元格 */
	function startEdit(record: T, key: string) {
		if (!editable || (record as any)[key] === undefined) return;
		editingCell = { recordKey: getKey(record), key };
		editingValue = String((record as any)[key]);
	}

	/** 提交行内编辑 */
	function commitEdit() {
		if (!editingCell) return;
		const record = pageRecords.find((r) => getKey(r) === editingCell?.recordKey);
		if (record && onEdit) {
			onEdit(record, editingCell.key, editingValue);
		}
		editingCell = null;
	}

	/** 取消行内编辑 */
	function cancelEdit() {
		editingCell = null;
	}

	/** 解析行级自定义 class */
	function resolveRowClass(record: T, index: number): string {
		if (typeof rowClass === 'function') return rowClass(record as never, index);
		return rowClass ?? '';
	}

	/** 获取列对齐对应的 Tailwind 类名 */
	function getAlignClass(align?: string): string {
		switch (align) {
			case 'center':
				return 'text-center';
			case 'right':
				return 'text-right';
			default:
				return 'text-left';
		}
	}
</script>

<div class="min-h-0 flex flex-1 flex-col gap-4">
	{#if filter}
		<div class="shrink-0">
			{@render filter()}
		</div>
	{/if}

	{#if toolbar || viewToggle || columnConfig}
		<DataTableToolbar class="shrink-0">
			{#if toolbar}
				{@render toolbar()}
			{/if}

			{#snippet extra()}
				{#if viewToggle}
					<Tooltip.Root>
						<Tooltip.Trigger>
							{#snippet child({ props })}
								<Button {...props} variant="outline" title="切换视图" onclick={toggleCardView}>
									<Icon name={cardView ? 'table' : 'layout'} size={16} />
								</Button>
							{/snippet}
						</Tooltip.Trigger>
						<Tooltip.Content>
							<p>{cardView ? '表格视图' : '卡片视图'}</p>
						</Tooltip.Content>
					</Tooltip.Root>
				{/if}

				{#if columnConfig}
					<Tooltip.Root>
						<Tooltip.Trigger>
							{#snippet child({ props: tooltipProps })}
								<DropdownMenu.Root>
									<DropdownMenu.Trigger>
										{#snippet child({ props: dropdownProps })}
											<Button
												{...tooltipProps}
												{...dropdownProps}
												variant="outline"
												title="展示列配置"
											>
												<Icon name="settings" size={16} />
											</Button>
										{/snippet}
									</DropdownMenu.Trigger>
									<DropdownMenu.Content class="w-40" align="end">
										<DropdownMenu.Label>展示列</DropdownMenu.Label>
										<DropdownMenu.Separator />
										{#each columns as col (col.key)}
											<DropdownMenu.CheckboxItem
												checked={visibleColumnKeys.has(col.key)}
												onCheckedChange={() => toggleColumn(col.key)}
											>
												{col.label}
											</DropdownMenu.CheckboxItem>
										{/each}
									</DropdownMenu.Content>
								</DropdownMenu.Root>
							{/snippet}
						</Tooltip.Trigger>
						<Tooltip.Content>
							<p>列配置</p>
						</Tooltip.Content>
					</Tooltip.Root>
				{/if}
			{/snippet}
		</DataTableToolbar>
	{/if}

	{#if selectedCount > 0 && batchActions}
		<div class="flex shrink-0 items-center justify-between gap-3 rounded-lg border bg-card p-3">
			<span class="text-sm text-muted-foreground">已选中 {selectedCount} 项</span>
			<div class="flex items-center gap-2">
				{@render batchActions()}
			</div>
		</div>
	{/if}

	{#snippet rowActionsSnippet(record: T)}
		{#if actions}
			{@render actions(record as never)}
		{:else if rowActions?.length}
			<div class="flex justify-center gap-2">
				{#each rowActions as action (action.key)}
					{#if actionsMode === 'text'}
						<Button
							variant={action.variant ?? 'ghost'}
							size="sm"
							onclick={() => action.onClick(record)}
						>
							{action.label}
						</Button>
					{:else}
						<Tooltip.Root>
							<Tooltip.Trigger>
								{#snippet child({ props })}
									<Button
										{...props}
										variant={action.variant ?? 'ghost'}
										size="icon"
										onclick={() => action.onClick(record)}
									>
										{#if action.icon}
											<Icon name={action.icon} size={14} />
										{:else}
											{action.label.slice(0, 1)}
										{/if}
									</Button>
								{/snippet}
							</Tooltip.Trigger>
							<Tooltip.Content>
								<p>{action.label}</p>
							</Tooltip.Content>
						</Tooltip.Root>
					{/if}
				{/each}
			</div>
		{/if}
	{/snippet}

	{#if cardView}
		<div class="min-h-0 flex-1 overflow-auto rounded-lg border bg-card p-4">
			<DataTableCard
				records={pageRecords}
				{columns}
				{keyField}
				{cardCols}
				{cardGap}
				{loading}
				{emptyText}
				{cardItem}
				actions={rowActionsSnippet}
				{empty}
			/>
		</div>
	{:else}
		<div class="min-h-0 rounded-lg border bg-card flex-1 overflow-auto">
			<Table.Root>
				<Table.Header class={cn('bg-card', stickyHeader && 'sticky top-0 z-10')}>
					<Table.Row>
						{#if selectable}
							<Table.Head class="w-12">
								<Checkbox
									checked={allPageSelected}
									onCheckedChange={toggleSelectAll}
									aria-label="全选"
								/>
							</Table.Head>
						{/if}
						{#if showRowNumber}
							<Table.Head class="w-14 text-center">#</Table.Head>
						{/if}
						{#each visibleColumns as col (col.key)}
							<Table.Head
								class={cn(
									'relative',
									getAlignClass(col.align),
									sortable && col.sortable && 'cursor-pointer select-none'
								)}
								style={getColumnStyle(col)}
								onclick={() => toggleSort(col)}
							>
								{#if col.header}
									{@render col.header()}
								{:else}
									<span class="flex items-center justify-start gap-1">
										{col.label}
										{#if sortable && col.sortable}
											{#if sortField === col.key}
												<Icon
													name={sortDirection === 'asc' ? 'chevron-up' : 'chevron-down'}
													size={14}
													class="text-primary"
												/>
											{:else}
												<Icon name="chevrons-up-down" size={14} class="text-muted-foreground/60" />
											{/if}
										{/if}
									</span>
								{/if}
								{#if resizable}
									<!-- svelte-ignore a11y_no_noninteractive_element_interactions -->
									<div
										class="absolute right-0 top-0 z-10 h-full w-1 cursor-col-resize hover:bg-primary/50"
										onmousedown={(e) => startResize(e, col)}
										role="separator"
										aria-orientation="vertical"
									></div>
								{/if}
							</Table.Head>
						{/each}
						{#if actions || rowActions?.length}
							<Table.Head class="w-32 text-center">操作</Table.Head>
						{/if}
					</Table.Row>
				</Table.Header>
				<Table.Body>
					{#if loading}
						<Table.Row>
							<Table.Cell
								colspan={visibleColumns.length +
									(selectable ? 1 : 0) +
									(showRowNumber ? 1 : 0) +
									(actions ? 1 : 0)}
								class="py-8 text-center text-muted-foreground"
							>
								加载中...
							</Table.Cell>
						</Table.Row>
					{:else if pageRecords.length === 0}
						<Table.Row>
							<Table.Cell
								colspan={visibleColumns.length +
									(selectable ? 1 : 0) +
									(showRowNumber ? 1 : 0) +
									(actions ? 1 : 0)}
								class="py-8 text-center text-muted-foreground"
							>
								{#if empty}
									{@render empty()}
								{:else}
									{emptyText}
								{/if}
							</Table.Cell>
						</Table.Row>
					{:else}
						{#each pageRecords as record, index (getKey(record))}
							<Table.Row
								class={cn('group', onRowClick && 'cursor-pointer', resolveRowClass(record, index))}
								onclick={() => onRowClick?.(record as never)}
							>
								{#if selectable}
									<Table.Cell>
										<Checkbox
											checked={selectedSet.has(getKey(record))}
											onCheckedChange={() => toggleSelect(record)}
											aria-label="选择"
										/>
									</Table.Cell>
								{/if}
								{#if showRowNumber}
									<Table.Cell class="text-center text-muted-foreground">
										{startIndex + index + 1}
									</Table.Cell>
								{/if}
								{#each visibleColumns as col (col.key)}
									<Table.Cell
										class={cn(
											getAlignClass(col.align),
											editable && col.editable !== false && 'cursor-text'
										)}
										style={getColumnStyle(col)}
										ondblclick={() => startEdit(record, col.key)}
									>
										{#if isEditing(record, col.key)}
											<Input
												type="text"
												bind:value={editingValue}
												onblur={commitEdit}
												onkeydown={(e) => {
													if (e.key === 'Enter') commitEdit();
													if (e.key === 'Escape') cancelEdit();
												}}
												class="h-7 px-1"
											/>
										{:else if col.cell}
											{@render col.cell(record as never, index)}
										{:else}
											{getCellValue(record, col, index)}
										{/if}
									</Table.Cell>
								{/each}
								{#if actions || rowActions?.length}
									<Table.Cell class="text-center">
										{@render rowActionsSnippet(record)}
									</Table.Cell>
								{/if}
							</Table.Row>
						{/each}
					{/if}
				</Table.Body>
			</Table.Root>
		</div>
	{/if}

	{#if pagination !== false}
		<div class="flex shrink-0 flex-col items-center justify-between gap-3 sm:flex-row">
			{#if footer}
				{@render footer({ total, selectedCount })}
			{:else}
				<div class="text-sm text-muted-foreground">
					共 <span class="font-medium text-foreground">{total}</span> 条记录
					{#if selectedCount > 0}
						，已选中 <span class="font-medium text-foreground">{selectedCount}</span> 条
					{/if}
				</div>
			{/if}

			<div class="flex items-center gap-2">
				{#if pageSizeOptions.length > 0}
					<DropdownMenu.Root>
						<DropdownMenu.Trigger>
							{#snippet child({ props })}
								<Button {...props} variant="outline" size="sm">
									每页 {pageSize} 条
									<Icon name="chevron-down" size={14} />
								</Button>
							{/snippet}
						</DropdownMenu.Trigger>
						<DropdownMenu.Content class="w-24" align="end">
							{#each pageSizeOptions as size (size)}
								<DropdownMenu.CheckboxItem
									checked={pageSize === size}
									onCheckedChange={() => setPageSize(size)}
								>
									{size} 条
								</DropdownMenu.CheckboxItem>
							{/each}
						</DropdownMenu.Content>
					</DropdownMenu.Root>
				{/if}
				<DataPagination {pageIndex} {total} {pageSize} onChange={setPageIndex} />
			</div>
		</div>
	{/if}
</div>
