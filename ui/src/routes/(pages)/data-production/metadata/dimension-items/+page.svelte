<script lang="ts">
	import { page } from '$app/stores';
	import { Button } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { Input } from '$lib/components/ui/input';
	import { Label } from '$lib/components/ui/label';
	import { NativeSelect } from '$lib/components/ui/native-select';
	import { message, confirm } from '$lib/utils/message';
	import { queryClient } from '$lib/common/query/query-client';
	import { createQuery, createMutation } from '@tanstack/svelte-query';
	import { dimensionItemServices } from '$lib/app-services/data-production';
	import type { DimensionItem } from '$lib/app-types';

	let dimId = $state('');
	let dimName = $state('');

	$effect(() => {
		dimId = $page.url.searchParams.get('dimensionId') || '';
		dimName = $page.url.searchParams.get('name') || '';
	});

	const query = createQuery<DimensionItem[]>(() => ({
		queryKey: ['dimension-items', dimId],
		queryFn: () => dimensionItemServices.findByDimensionId(dimId),
		enabled: !!dimId
	}));

	let items = $state<DimensionItem[]>([]);

	$effect(() => {
		if (query.data) items = query.data;
	});

	function buildTree(): any[] {
		const map = new Map<string, any>();
		const roots: any[] = [];
		for (const item of items) {
			map.set(item.id, { ...item, children: [] });
		}
		for (const item of map.values()) {
			if (item.parentId && map.has(item.parentId)) {
				map.get(item.parentId).children.push(item);
			} else {
				roots.push(item);
			}
		}
		return roots.sort((a, b) => a.sortOrder - b.sortOrder);
	}

	let tree = $derived(buildTree());
	let showForm = $state(false);
	let editingItem: any = $state(null);
	let formName = $state('');
	let formCode = $state('');
	let formParentId = $state('');

	const saveMutation = createMutation(() => ({
		mutationFn: async (item: any) => {
			if (editingItem) {
				return dimensionItemServices.update(item);
			}
			return dimensionItemServices.save(item);
		},
		onSuccess: () => {
			message.success('保存成功');
			showForm = false;
			editingItem = null;
			queryClient.invalidateQueries({ queryKey: ['dimension-items'] });
		}
	}));

	const deleteMutation = createMutation(() => ({
		mutationFn: (id: string) => dimensionItemServices.deleteById(id),
		onSuccess: () => {
			message.success('删除成功');
			queryClient.invalidateQueries({ queryKey: ['dimension-items'] });
		}
	}));

	function openCreate(parentId?: string) {
		editingItem = null;
		formName = '';
		formCode = '';
		formParentId = parentId || '';
		showForm = true;
	}

	function openEdit(item: any) {
		editingItem = item;
		formName = item.name;
		formCode = item.code;
		formParentId = item.parentId || '';
		showForm = true;
	}

	function handleSave() {
		saveMutation.mutate({
			id: editingItem?.id,
			dimensionId: dimId,
			name: formName,
			code: formCode,
			parentId: formParentId || undefined,
			sortOrder: editingItem?.sortOrder ?? 0,
			status: 'active'
		});
	}

	async function handleDelete(id: string) {
		const ok = await confirm.open({ content: '确定删除该项及其子项？', type: 'danger' });
		if (ok) deleteMutation.mutate(id);
	}
</script>

<div class="flex flex-1 flex-col gap-4">
	<div class="flex items-center gap-3">
		<Button
			variant="outline"
			size="sm"
			class="gap-1"
			onclick={() => (window.location.href = '/data-production/metadata/dimension')}
		>
			<span>←</span><span>返回</span>
		</Button>
		<h1 class="text-sm font-semibold">{dimName || dimId} - 维度项</h1>
		<Button size="sm" class="ml-auto gap-1" onclick={() => openCreate()}>
			<Icon name="plus" size={14} /><span>新增项</span>
		</Button>
	</div>

	<div class="rounded-lg border bg-card p-4">
		{#if tree.length === 0}
			<div class="py-8 text-center text-sm text-muted-foreground">
				<p>暂无维度项，点击右上角「新增项」添加</p>
			</div>
		{:else}
			<div class="space-y-1">
				{#each tree as item}
					<div class="rounded-lg border bg-white p-3">
						<div class="flex items-center justify-between">
							<div class="flex items-center gap-2">
								<span class="text-base">📂</span>
								<span class="font-medium">{item.name}</span>
								<span class="text-xs text-muted-foreground">({item.code})</span>
							</div>
							<div class="flex gap-1">
								<Button
									variant="ghost"
									size="sm"
									class="h-7 text-xs"
									onclick={() => openCreate(item.id)}>+ 子项</Button
								>
								<Button variant="ghost" size="sm" class="h-7 text-xs" onclick={() => openEdit(item)}
									>编辑</Button
								>
								<Button
									variant="ghost"
									size="sm"
									class="h-7 text-xs text-red-500"
									onclick={() => handleDelete(item.id)}>删除</Button
								>
							</div>
						</div>
						{#if item.children?.length}
							<div class="ml-6 mt-2 space-y-1 border-l-2 border-sky-200 pl-3">
								{#each item.children as child}
									<div class="flex items-center justify-between rounded py-1.5 hover:bg-slate-50">
										<div class="flex items-center gap-2">
											<span class="text-sm">📄</span>
											<span class="text-sm">{child.name}</span>
											<span class="text-xs text-muted-foreground">({child.code})</span>
										</div>
										<div class="flex gap-1">
											<Button
												variant="ghost"
												size="sm"
												class="h-6 text-xs"
												onclick={() => openEdit(child)}>编辑</Button
											>
											<Button
												variant="ghost"
												size="sm"
												class="h-6 text-xs text-red-500"
												onclick={() => handleDelete(child.id)}>删除</Button
											>
										</div>
									</div>
								{/each}
							</div>
						{/if}
					</div>
				{/each}
			</div>
		{/if}
	</div>
</div>

{#if showForm}
	<div
		class="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
		onclick={() => (showForm = false)}
	>
		<div
			class="w-full max-w-md rounded-lg bg-white p-6 shadow-xl dark:bg-gray-900"
			onclick={(e) => e.stopPropagation()}
		>
			<h2 class="mb-4 text-lg font-semibold">{editingItem ? '编辑' : '新增'}维度项</h2>
			<form
				class="space-y-4"
				onsubmit={(e) => {
					e.preventDefault();
					handleSave();
				}}
			>
				<div><Label>名称</Label><Input bind:value={formName} class="h-9" /></div>
				<div><Label>编码</Label><Input bind:value={formCode} class="h-9" /></div>
				{#if items.length > 0}
					<div>
						<Label>父项</Label>
						<NativeSelect bind:value={formParentId} class="h-9">
							<option value="">（根节点）</option>
							{#each items as item}
								<option value={item.id}>{item.name}{item.code ? ` (${item.code})` : ''}</option>
							{/each}
						</NativeSelect>
					</div>
				{/if}
				<div class="flex justify-end gap-2">
					<Button variant="outline" onclick={() => (showForm = false)}>取消</Button>
					<Button type="submit" disabled={saveMutation.isPending}>保存</Button>
				</div>
			</form>
		</div>
	</div>
{/if}
