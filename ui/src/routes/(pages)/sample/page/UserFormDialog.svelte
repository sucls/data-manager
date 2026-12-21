<script lang="ts">
	import { z } from 'zod';
	import { DataDialog } from '$lib/page-components/dialog';
	import { DataForm, DataFormField } from '$lib/page-components/data-form';
	import { FieldInput, FieldSelect, FieldRadio } from '$lib/page-components/field';
	import type { User } from '$lib/app-types';

	interface Props {
		open: boolean;
		data?: User | null;
		onSubmit: (user: User) => void;
		onCancel: () => void;
	}

	let { open = $bindable(false), data = null, onSubmit, onCancel }: Props = $props();

	const roles = [
		{ value: '管理员', label: '管理员' },
		{ value: '编辑', label: '编辑' },
		{ value: '访客', label: '访客' }
	];

	const schema = z.object({
		username: z.string().min(2, '用户名至少 2 个字符'),
		name: z.string().min(1, '请输入姓名'),
		phone: z.string().regex(/^1[3-9]\d{9}$/, '请输入有效的手机号'),
		email: z.string().email('请输入有效的邮箱'),
		role: z.string().min(1, '请选择角色'),
		status: z.enum(['active', 'inactive'])
	});

	const initialData = $derived<Partial<User>>({
		username: data?.username ?? '',
		name: data?.name ?? '',
		phone: data?.phone ?? '',
		email: data?.email ?? '',
		role: data?.role ?? '编辑',
		status: data?.status ?? 'active'
	});

	function handleSubmit(formData: Omit<User, 'id'>) {
		onSubmit({
			id: data?.id ?? String(Date.now()),
			...formData
		});
	}
</script>

<DataDialog bind:open title={data ? '编辑用户' : '新增用户'} description="填写下方信息后点击保存。">
	<DataForm {schema} {initialData} {open} onSubmit={handleSubmit} {onCancel}>
		{#snippet body({ formData, form })}
			<DataFormField {form} name="username" label="用户名" required>
				{#snippet children({ props })}
					<FieldInput {...props} bind:value={formData.username} placeholder="请输入用户名" />
				{/snippet}
			</DataFormField>

			<DataFormField {form} name="name" label="姓名" required>
				{#snippet children({ props })}
					<FieldInput {...props} bind:value={formData.name} placeholder="请输入姓名" />
				{/snippet}
			</DataFormField>

			<DataFormField {form} name="phone" label="手机号" required>
				{#snippet children({ props })}
					<FieldInput {...props} bind:value={formData.phone} placeholder="请输入手机号" />
				{/snippet}
			</DataFormField>

			<DataFormField {form} name="email" label="邮箱" required>
				{#snippet children({ props })}
					<FieldInput
						{...props}
						type="email"
						bind:value={formData.email}
						placeholder="请输入邮箱"
					/>
				{/snippet}
			</DataFormField>

			<DataFormField {form} name="role" label="角色" required>
				{#snippet children({ props })}
					<FieldSelect {...props} bind:value={formData.role} options={roles} />
				{/snippet}
			</DataFormField>

			<DataFormField {form} name="status" label="状态" required>
				{#snippet children({ props })}
					<FieldRadio
						{...props}
						bind:value={formData.status}
						options={[
							{ value: 'active', label: '启用' },
							{ value: 'inactive', label: '停用' }
						]}
					/>
				{/snippet}
			</DataFormField>
		{/snippet}
	</DataForm>
</DataDialog>
