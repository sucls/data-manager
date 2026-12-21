<script lang="ts">
	import { Button } from '$lib/components/ui/button';
	import { Input } from '$lib/components/ui/input';
	import { NativeSelect } from '$lib/components/ui/native-select';
	import { Checkbox } from '$lib/components/ui/checkbox';
	import { Label } from '$lib/components/ui/label';
	import { Icon } from '$lib/icons';
	import { buildLogicExpression, createQuestion, DEFAULT_PAGES, questionTypes } from './index';
	import { createSurveyStore } from './store.svelte';

	let {
		initialJson = { pages: [...DEFAULT_PAGES] },
		onsave,
		onpreview
	}: {
		initialJson?: Record<string, any>;
		onsave?: (json: Record<string, any>) => void;
		onpreview?: (json: Record<string, any>) => void;
	} = $props();

	const surveyStore = createSurveyStore();
	const questionTypeMap = new Map(questionTypes.map((t) => [t.type, t]));
	const condPlaceholder = "例: {question1} = 'yes'";

	let surveyTitle = $state('');
	let showProgressBar = $state('top');
	let showQuestionNumbers = $state('on');
	let maxTimeToFinish = $state(0);
	let themeName = $state('default');
	let colorPalette = $state('light');

	function initState(json: Record<string, any>) {
		surveyStore.initSurvey(json);
		surveyTitle = json?.title || '新建问卷';
		showProgressBar = json?.showProgressBar ?? 'top';
		showQuestionNumbers = json?.showQuestionNumbers || 'on';
		maxTimeToFinish = json?.maxTimeToFinish ? Math.round(json.maxTimeToFinish / 60) : 0;
		themeName = json?.themeName || 'default';
		colorPalette = json?.colorPalette || 'light';
	}

	$effect(() => {
		if (initialJson) initState(initialJson);
	});

	let activePage = $state(0);
	let editingQuestion: number | null = $state(null);
	let showTypePanel = $state(false);
	let showLogicPanel = $state(false);
	let triggers = $state<Record<string, any>[]>(
		initialJson?.triggers ? JSON.parse(JSON.stringify(initialJson.triggers)) : []
	);
	let addBtnEl = $state<HTMLElement | null>(null);

	const operation = {
		addPage() {
			surveyStore.addPage();
			activePage = surveyStore.pages.length - 1;
		},
		removePage(idx: number) {
			if (surveyStore.pages.length <= 1) return;
			surveyStore.removePage(idx);
			if (activePage >= surveyStore.pages.length) activePage = surveyStore.pages.length - 1;
		},
		addQuestion(type: string) {
			const question = createQuestion(type);
			surveyStore.addQuestion(question, activePage);
			if (surveyStore.pages[activePage]?.elements?.length) {
				editingQuestion = surveyStore.pages[activePage].elements.length - 1;
			}
			showTypePanel = false;
		},
		updateQuestion(q: any) {
			surveyStore.updateQuestion(q, activePage);
		},
		removeQuestion(idx: number) {
			surveyStore.removeQuestion(idx, activePage);
			editingQuestion = null;
		},
		moveQuestion(idx: number, offset: number) {
			surveyStore.moveQuestion(idx, offset, activePage);
		},
		addChoice(q: any) {
			surveyStore.addChoice(q, activePage);
		},
		removeChoice(q: any, idx: number) {
			surveyStore.removeChoice(q, activePage, idx);
		},
		updateChoiceProp(q: any, idx: number, prop: string, value: string) {
			surveyStore.updateChoiceProp(q, activePage, idx, prop, value);
		},
		addMatrixRow(q: any) {
			surveyStore.addMatrixRow(q, activePage);
		},
		removeMatrixRow(q: any, idx: number) {
			surveyStore.removeMatrixRow(q, activePage, idx);
		},
		updateMatrixRowProp(q: any, idx: number, prop: string, value: string) {
			surveyStore.updateMatrixRowProp(q, activePage, idx, prop, value);
		},
		addMatrixCol(q: any) {
			surveyStore.addMatrixCol(q, activePage);
		},
		removeMatrixCol(q: any, idx: number) {
			surveyStore.removeMatrixCol(q, activePage, idx);
		},
		addLogicRule(q: any) {
			surveyStore.addLogicRule(q, activePage);
		},
		updateLogicRule(q: any, ri: number, field: string, value: string) {
			surveyStore.updateLogicRule(q, activePage, ri, field, value);
		},
		removeLogicRule(q: any, ri: number) {
			surveyStore.removeLogicRule(q, activePage, ri);
		},
		addValidator(q: any) {
			surveyStore.updateQuestion(
				{ ...q, validators: [...(q.validators || []), { type: 'numeric', text: '' }] },
				activePage
			);
		},
		removeValidator(q: any, vi: number) {
			surveyStore.updateQuestion(
				{ ...q, validators: q.validators.filter((_: any, i: number) => i !== vi) },
				activePage
			);
		},
		updateValidator(q: any, vi: number, field: string, value: any) {
			const vs = [...(q.validators || [])];
			vs[vi] = { ...vs[vi], [field]: value };
			surveyStore.updateQuestion({ ...q, validators: vs }, activePage);
		},
		addTrigger() {
			triggers = [...triggers, { type: 'visible', expression: '', questions: [] }];
		},
		removeTrigger(idx: number) {
			triggers = triggers.filter((_, i) => i !== idx);
		}
	};

	function buildJson(): Record<string, any> {
		const cleanedPages = JSON.parse(JSON.stringify(surveyStore.pages));
		for (const page of cleanedPages) {
			for (const el of page.elements) {
				if (el._logicRules?.length) {
					const byType: Record<string, any[]> = {};
					for (const r of el._logicRules) {
						if (!byType[r.type]) byType[r.type] = [];
						byType[r.type].push(r);
					}
					for (const [type, rules] of Object.entries(byType))
						el[type] = buildLogicExpression(rules);
				}
				delete el._logicRules;
				delete el._maxSizeMb;
			}
		}
		return {
			title: surveyTitle,
			showProgressBar,
			showQuestionNumbers,
			themeName,
			colorPalette,
			maxTimeToFinish: maxTimeToFinish > 0 ? maxTimeToFinish * 60 : undefined,
			pages: cleanedPages,
			...(triggers.length ? { triggers: JSON.parse(JSON.stringify(triggers)) } : {})
		};
	}

	function handleSave() {
		onsave?.(buildJson());
	}
	function handlePreview() {
		onpreview?.(buildJson());
	}
	function toggleTypePanel(e: MouseEvent) {
		e.stopPropagation();
		showTypePanel = !showTypePanel;
	}
</script>

<!-- 顶部配置栏 -->
<div class="flex flex-wrap items-end gap-3 border-b bg-slate-50 p-3">
	<div class="min-w-40 flex-1">
		<Label class="text-xs text-slate-500">问卷标题</Label>
		<Input bind:value={surveyTitle} placeholder="输入问卷标题" class="h-8" />
	</div>
	<div>
		<Label class="text-xs text-slate-500">主题</Label>
		<NativeSelect bind:value={themeName} class="h-8">
			<option value="default">默认</option>
			<option value="sharp">锐利</option>
			<option value="flat">扁平</option>
		</NativeSelect>
	</div>
	<div>
		<Label class="text-xs text-slate-500">色调</Label>
		<NativeSelect bind:value={colorPalette} class="h-8">
			<option value="light">亮色</option>
			<option value="dark">暗色</option>
		</NativeSelect>
	</div>
	<div>
		<Label class="text-xs text-slate-500">进度条</Label>
		<NativeSelect bind:value={showProgressBar} class="h-8">
			<option value="top">顶部</option>
			<option value="bottom">底部</option>
			<option value="off">关闭</option>
		</NativeSelect>
	</div>
	<div class="ml-auto flex items-end gap-2">
		<Button variant="outline" size="sm" onclick={handlePreview}
			><span>👁 预览</span></Button
		>
		<Button size="sm" onclick={handleSave}
			><Icon name="save" size={14} /><span class="ml-1">保存</span></Button
		>
	</div>
</div>

<!-- 主体 -->
<div class="flex min-h-[500px]">
	<!-- 左侧页面面板 -->
	<div class="w-40 shrink-0 border-r bg-slate-50">
		<div
			class="flex items-center justify-between border-b px-3 py-2 text-xs font-bold text-slate-500"
		>
			<span>页面</span>
			<Button variant="ghost" class="h-6 w-6 p-0" onclick={operation.addPage}
				><Icon name="plus" size={14} /></Button
			>
		</div>
		{#each surveyStore.pages || [] as page, i}
			<div
				class="flex cursor-pointer items-center justify-between border-b px-3 py-2 text-sm hover:bg-slate-100 {activePage ===
					i && !showLogicPanel
					? 'border-l-[3px] border-l-sky-500 bg-white font-semibold'
					: ''}"
				onclick={() => {
					activePage = i;
					showLogicPanel = false;
				}}
			>
				<span class="truncate">{page.title || page.name}</span>
				{#if surveyStore.pages.length > 1}
					<Button
						variant="ghost"
						class="h-5 w-5 p-0 text-red-500 hover:bg-red-50"
						onclick={(e) => {
							e.stopPropagation();
							operation.removePage(i);
						}}>✕</Button
					>
				{/if}
			</div>
		{/each}
		<div class="border-b px-3 py-2 text-xs font-bold text-slate-500">逻辑</div>
		<div
			class="flex cursor-pointer items-center px-3 py-2 text-sm hover:bg-slate-100 {showLogicPanel
				? 'border-l-[3px] border-l-sky-500 bg-white font-semibold'
				: ''}"
			onclick={() => (showLogicPanel = true)}
		>
			🔀 触发器 ({triggers.length})
		</div>
	</div>

	<!-- 右侧内容区 -->
	<div class="relative flex-1 overflow-y-auto p-4">
		{#if showLogicPanel}
			<div class="mb-4">
				<h3 class="text-base font-bold">问卷触发器</h3>
				<p class="mb-4 text-xs text-slate-500">当表达式为真时自动执行操作</p>
			</div>
			{#each triggers as trig, ti}
				<div class="mb-3 rounded-lg border bg-white">
					<div class="flex items-center justify-between border-b bg-slate-50 px-3 py-2">
						<NativeSelect bind:value={trig.type} class="h-8 flex-1">
							<option value="visible">显示题目</option>
							<option value="complete">完成问卷</option>
							<option value="setvalue">设置值</option>
							<option value="skip">跳转</option>
							<option value="runexpression">执行表达式</option>
							<option value="copyvalue">复制值</option>
						</NativeSelect>
						<Button
							variant="ghost"
							class="h-6 w-6 p-0 text-red-500"
							onclick={() => operation.removeTrigger(ti)}>✕</Button
						>
					</div>
					<div class="space-y-2 p-3">
						<div>
							<Label class="text-xs">触发条件</Label><Input
								bind:value={trig.expression}
								placeholder={condPlaceholder}
								class="h-8"
							/>
						</div>
						{#if trig.type === 'visible'}
							<div>
								<Label class="text-xs">目标题目</Label><Input
									value={trig.questions?.join(', ') || ''}
									oninput={(e) => {
										const v = (e.target as HTMLInputElement).value;
										trig.questions = v
											.split(',')
											.map((s: string) => s.trim())
											.filter(Boolean);
									}}
									placeholder="q1, q2"
									class="h-8"
								/>
							</div>
						{/if}
					</div>
				</div>
			{/each}
			<Button variant="outline" class="w-full" onclick={operation.addTrigger}>+ 添加触发器</Button>
		{:else}
			<!-- 添加题目按钮 + 页面标题 -->
			<div class="mb-4 flex items-start gap-3">
				<div class="relative shrink-0">
					<Button ref={addBtnEl} onclick={toggleTypePanel} class="gap-1">
						<Icon name="plus" size={14} /><span>添加题目</span>
					</Button>
					{#if showTypePanel}
						<div
							class="absolute left-0 top-full z-50 mt-2 w-[540px] rounded-xl border bg-white p-4 shadow-xl"
							onclick={() => (showTypePanel = false)}
							onkeydown={() => {}}
						>
							<div class="grid grid-cols-5 gap-2">
								{#each questionTypes as t}
									<button
										class="flex cursor-pointer flex-col items-center gap-1 rounded-lg border border-transparent px-2 py-3 text-xs transition-all hover:border-sky-200 hover:bg-sky-50 hover:shadow-sm active:scale-95"
										onclick={() => operation.addQuestion(t.type)}
									>
										<span class="text-xl">{t.icon}</span>
										<span class="text-center text-[11px] leading-tight text-slate-600"
											>{t.label}</span
										>
									</button>
								{/each}
							</div>
						</div>
					{/if}
				</div>
				<div class="flex-1">
					<Input
						value={surveyStore.pages[activePage]?.title || ''}
						oninput={(e) => {
							const p = surveyStore.pages[activePage];
							if (p) p.title = (e.target as HTMLInputElement).value;
						}}
						placeholder="当前页面标题"
						class="w-full border-dashed text-base font-semibold"
					/>
				</div>
			</div>

			<!-- 题目列表 -->
			{#each surveyStore.pages[activePage]?.elements || [] as q, i}
				<div
					class="mb-3 overflow-hidden rounded-lg border bg-white {editingQuestion === i
						? 'border-sky-500 shadow-sm'
						: ''}"
				>
					<div
						class="flex cursor-pointer items-center gap-2 px-3 py-2 hover:bg-slate-50"
						onclick={() => (editingQuestion = editingQuestion === i ? null : i)}
					>
						<span class="text-lg">{questionTypeMap.get(q.type)?.icon || '?'}</span>
						<span class="flex-1 text-sm font-medium">{q.title || q.name}</span>
						<span class="rounded bg-slate-100 px-1.5 py-0.5 text-xs text-slate-500">{q.type}</span>
						<Button
							variant="ghost"
							class="h-5 w-6 p-0 text-slate-400 hover:text-sky-600 hover:bg-slate-100"
							onclick={(e) => {
								e.stopPropagation();
								operation.moveQuestion(i, -1);
							}}><Icon name="moveUp" size={12} /></Button
						>
						<Button
							variant="ghost"
							class="h-5 w-6 p-0 text-slate-400 hover:text-sky-600 hover:bg-slate-100"
							onclick={(e) => {
								e.stopPropagation();
								operation.moveQuestion(i, 1);
							}}><Icon name="moveDown" size={12} /></Button
						>
						<Button
							variant="ghost"
							class="h-6 w-6 p-0 text-red-500"
							onclick={(e) => {
								e.stopPropagation();
								operation.removeQuestion(i);
							}}><Icon name="trash" size={14} /></Button
						>
					</div>
					{#if editingQuestion === i}
						<div class="space-y-3 border-t bg-slate-50 p-3">
							<div class="flex gap-3">
								<div class="flex-1">
									<Label class="text-xs">字段名</Label><Input
										bind:value={q.name}
										oninput={() => operation.updateQuestion(q)}
										class="h-8"
									/>
								</div>
								<div class="flex-1">
									<Label class="text-xs">标题</Label><Input
										bind:value={q.title}
										oninput={() => operation.updateQuestion(q)}
										class="h-8"
									/>
								</div>
							</div>
							{#if q.type !== 'html'}
								<div>
									<Label class="text-xs">说明</Label><Input
										bind:value={q.description}
										oninput={() => operation.updateQuestion(q)}
										placeholder="补充说明..."
										class="h-8"
									/>
								</div>
							{/if}
							<div class="flex items-center gap-2">
								<Checkbox
									checked={q.isRequired}
									onCheckedChange={(c) => {
										q.isRequired = c;
										operation.updateQuestion(q);
									}}
									id={'req-' + i}
								/>
								<Label for={'req-' + i}>必填</Label>
							</div>
							{#if q.choices}
								<div class="space-y-1">
									<div
										class="flex items-center justify-between text-xs font-semibold text-slate-500"
									>
										<span>选项</span>
										<Button
											variant="ghost"
											class="h-5 w-5 p-0"
											onclick={() => operation.addChoice(q)}><Icon name="plus" size={12} /></Button
										>
									</div>
									{#each q.choices as choice, ci}
										<div class="flex gap-1">
											<Input
												bind:value={choice.value}
												oninput={(e) =>
													operation.updateChoiceProp(
														q,
														ci,
														'value',
														(e.target as HTMLInputElement).value
													)}
												placeholder="值"
												class="h-7 flex-1 text-xs"
											/>
											<Input
												bind:value={choice.text}
												oninput={(e) =>
													operation.updateChoiceProp(
														q,
														ci,
														'text',
														(e.target as HTMLInputElement).value
													)}
												placeholder="文本"
												class="h-7 flex-1 text-xs"
											/>
											<Button
												variant="ghost"
												class="h-7 w-7 p-0 text-red-500"
												onclick={() => operation.removeChoice(q, ci)}
												>✕</Button
											>
										</div>
									{/each}
								</div>
							{/if}
							{#if q.rows && (q.type === 'matrix' || q.type === 'matrixdropdown' || q.type === 'matrixdynamic')}
								<div class="space-y-1">
									<div
										class="flex items-center justify-between text-xs font-semibold text-slate-500"
									>
										<span>行</span>
										<Button
											variant="ghost"
											class="h-5 w-5 p-0"
											onclick={() => operation.addMatrixRow(q)}
											><Icon name="plus" size={12} /></Button
										>
									</div>
									{#each q.rows as row, ri}
										<div class="flex gap-1">
											<Input
												bind:value={row.value}
												oninput={(e) =>
													operation.updateMatrixRowProp(
														q,
														ri,
														'value',
														(e.target as HTMLInputElement).value
													)}
												placeholder="值"
												class="h-7 flex-1 text-xs"
											/>
											<Input
												bind:value={row.text}
												oninput={(e) =>
													operation.updateMatrixRowProp(
														q,
														ri,
														'text',
														(e.target as HTMLInputElement).value
													)}
												placeholder="文本"
												class="h-7 flex-1 text-xs"
											/>
											<Button
												variant="ghost"
												class="h-7 w-7 p-0 text-red-500"
												onclick={() => operation.removeMatrixRow(q, ri)}
												>✕</Button
											>
										</div>
									{/each}
								</div>
							{/if}
						</div>
					{/if}
				</div>
			{/each}
		{/if}
	</div>
</div>
