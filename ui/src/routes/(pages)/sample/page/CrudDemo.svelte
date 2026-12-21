<script lang="ts">
	import { Button, Input } from '$lib/components/ui';
	import { Icon } from '$lib/icons';
	import { message, confirm } from '$lib/utils/message';
	import { queryClient } from '$lib/common/query/query-client';
	import {
		DataTable,
		StatusBadge,
		type DataTableColumn,
		type DataTableRowAction,
		type DataTableSort
	} from '$lib/page-components/data-table';
	import { DataFormItem } from '$lib/page-components/data-form';
	import { userServices } from '$lib/app-services/system';
	import type { User } from '$lib/app-types';
	import type { Pager, PagerRecords } from '$lib/types/common';
	import { createQuery, createMutation } from '@tanstack/svelte-query';
	import UserFormDialog from './UserFormDialog.svelte';

	let filterUser = $state<Partial<User>>({});
	let pager = $state<Pager>({ pageIndex: 1, pageSize: 30 });
	let selectedIds = $state<string[]>([]);
	let sortBy = $state<Partial<User>>({});

	let dialogOpen = $state(false);
	let editingUser = $state<User | null>(null);

	const queryKey = $derived([
		'users',
		{ pageIndex: pager.pageIndex, pageSize: pager.pageSize },
		{ ...filterUser },
		{ ...sortBy }
	]);

	const usersQuery = createQuery<PagerRecords<User>>(() => ({
		queryKey,
		queryFn: () => userServices.findByPager(pager, filterUser, sortBy)
	}));

	const records = $derived(usersQuery.data?.records ?? []);
	const total = $derived(usersQuery.data?.total ?? 0);

	const saveMutation = createMutation(() => ({
		mutationFn: async (user: User) => {
			if (editingUser) {
				const updated = await userServices.update(user);
				if (!updated) throw new Error('用户不存在');
				return updated;
			}
			return userServices.save(user);
		},
		onSuccess: (_, user) => {
			message.success(editingUser ? '保存成功' : '新增成功', {
				description: `用户 "${user.name}" 已${editingUser ? '更新' : '创建'}`
			});
			dialogOpen = false;
			editingUser = null;
			queryClient.invalidateQueries({ queryKey: ['users'] });
		},
		onError: (err) => message.error(err instanceof Error ? err.message : '操作失败')
	}));

	const editMutation = createMutation(() => ({
		mutationFn: ({ user, key, value }: { user: User; key: string; value: unknown }) =>
			userServices.update({ ...user, [key]: value }),
		onSuccess: () => {
			message.success('已保存');
			queryClient.invalidateQueries({ queryKey: ['users'] });
		},
		onError: () => message.error('保存失败')
	}));

	const deleteMutation = createMutation(() => ({
		mutationFn: (user: User) => userServices.deleteById(user.id),
		onSuccess: (_, user) => {
			message.success('删除成功');
			selectedIds = selectedIds.filter((id) => id !== user.id);
			queryClient.invalidateQueries({ queryKey: ['users'] });
		},
		onError: () => message.error('删除失败')
	}));

	const batchDeleteMutation = createMutation(() => ({
		mutationFn: (ids: string[]) => userServices.deleteAll({ ids }),
		onSuccess: (_, ids) => {
			message.success('批量删除成功', { description: `共删除 ${ids.length} 条记录` });
			selectedIds = [];
			queryClient.invalidateQueries({ queryKey: ['users'] });
		},
		onError: () => message.error('批量删除失败')
	}));

	const columns: DataTableColumn<User>[] = [
		{ key: 'username', label: '用户名', sortable: true },
		{ key: 'name', label: '姓名', sortable: true, cardTitle: true },
		{ key: 'phone', label: '手机号', sortable: true, cardSubtitle: true },
		{ key: 'email', label: '邮箱', sortable: true },
		{ key: 'role', label: '角色', sortable: true },
		{ key: 'status', label: '状态', cell: statusCell }
	];

	const rowActions: DataTableRowAction<User>[] = [
		{ key: 'edit', label: '编辑', icon: 'edit', variant: 'ghost', onClick: openEdit },
		{ key: 'delete', label: '删除', icon: 'trash', variant: 'ghost', onClick: handleDelete }
	];

	function resetFilter() {
		filterUser = {};
		pager = { pageIndex: 1, pageSize: pager.pageSize };
	}

	function openCreate() {
		editingUser = null;
		dialogOpen = true;
	}

	function openEdit(user: User) {
		editingUser = user;
		dialogOpen = true;
	}

	function handleSubmit(user: User) {
		saveMutation.mutate(user);
	}

	function handleEdit(user: User, key: string, value: unknown) {
		editMutation.mutate({ user, key, value });
	}

	function handleSortChange(sort: DataTableSort) {
		sortBy = sort.field ? ({ [sort.field]: sort.direction } as Partial<User>) : {};
	}

	async function handleDelete(user: User) {
		const ok = await confirm.open({
			content: `确定删除用户 "${user.name}" 吗？删除后不可恢复。`,
			type: 'danger'
		});
		if (ok) deleteMutation.mutate(user);
	}

	async function handleBatchDelete() {
		if (selectedIds.length === 0) return;
		const ok = await confirm.open({
			title: '确认批量删除',
			content: `确定删除选中的 ${selectedIds.length} 条记录吗？`,
			type: 'danger'
		});
		if (ok) batchDeleteMutation.mutate(selectedIds);
	}

	function handleExport() {
		const data = records.map(({ id, username, name, phone, email, role, status }) => ({
			id,
			username,
			name,
			phone,
			email,
			role,
			status: status === 'active' ? '启用' : '停用'
		}));
		const json = JSON.stringify(data, null, 2);
		const blob = new Blob([json], { type: 'application/json' });
		const url = URL.createObjectURL(blob);
		const a = document.createElement('a');
		a.href = url;
		a.download = `users-${Date.now()}.json`;
		a.click();
		URL.revokeObjectURL(url);
		message.success('导出成功');
	}

	function handleImport() {
		message.info('导入功能示例', { description: '实际项目中可接入文件上传接口' });
	}
</script>

{#snippet statusCell(user: User)}
	<StatusBadge status={user.status} />
{/snippet}

{#snippet toolbar()}
	<Button title="新增用户" onclick={openCreate}>
		<Icon name="plus" size={16} />
		<span>新增</span>
	</Button>
	<Button variant="outline" title="导入数据" onclick={handleImport}>
		<Icon name="upload" size={16} />
		<span>导入</span>
	</Button>
	<Button variant="outline" title="导出当前数据" onclick={handleExport}>
		<Icon name="download" size={16} />
		<span>导出</span>
	</Button>
{/snippet}

{#snippet batchActions()}
	<Button variant="destructive" title="批量删除" onclick={handleBatchDelete}>
		<Icon name="trash" size={16} />
		<span>批量删除 ({selectedIds.length})</span>
	</Button>
{/snippet}

{#snippet filter()}
	<form
		class="flex flex-wrap items-end gap-4 rounded-lg border bg-card p-4"
		onsubmit={(e) => e.preventDefault()}
	>
		<DataFormItem label="用户名" labelWidth="4rem">
			<Input
				type="text"
				placeholder="请输入用户名"
				class="h-8 w-48 text-[14px]"
				bind:value={filterUser.username}
			/>
		</DataFormItem>
		<DataFormItem label="姓名" labelWidth="4rem">
			<Input
				type="text"
				placeholder="请输入姓名"
				class="h-8 w-48 text-[14px]"
				bind:value={filterUser.name}
			/>
		</DataFormItem>
		<DataFormItem label="手机号" labelWidth="4rem">
			<Input
				type="text"
				placeholder="请输入手机号"
				class="h-8 w-48 text-[14px]"
				bind:value={filterUser.phone}
			/>
		</DataFormItem>
		<div class="flex items-center gap-2">
			<Button onclick={() => (pager = { pageIndex: 1, pageSize: pager.pageSize })}>
				<Icon name="search" size={16} />
				查询
			</Button>
			<Button variant="outline" onclick={resetFilter}>
				<Icon name="refresh" size={16} />
				重置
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
		loading={usersQuery.isPending}
		sortable
		resizable
		editable
		onEdit={handleEdit}
		onSortChange={handleSortChange}
		viewToggle
		{rowActions}
		{toolbar}
		{batchActions}
		{filter}
	/>
</div>

<UserFormDialog
	bind:open={dialogOpen}
	data={editingUser}
	onSubmit={handleSubmit}
	onCancel={() => (dialogOpen = false)}
/>
