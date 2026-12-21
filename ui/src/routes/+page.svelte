<script lang="ts">
	import { PUBLIC_SYSTEM_TITLE } from '$env/static/public';
</script>

<div class="flex flex-col gap-4 p-6">
	<div class="overflow-auto rounded-lg border bg-card p-4 flex items-center justify-center">
		<img src="/data-flow.svg" alt="数据管理全流程架构图" class="w-full max-w-5xl" />
	</div>

	<div class="grid grid-cols-3 gap-4 text-sm text-muted-foreground">
		<div class="rounded-lg border bg-card p-3">
			<span class="font-semibold text-foreground">📦 数据生产</span>
			<p class="mt-1">元数据管理 → 采集工具设计 → 数据采集/导入</p>
		</div>
		<div class="rounded-lg border bg-card p-3">
			<span class="font-semibold text-foreground">🔄 数据管理</span>
			<p class="mt-1">数据列表 → 清洗 → 状态流转 → 数据集发布</p>
		</div>
		<div class="rounded-lg border bg-card p-3">
			<span class="font-semibold text-foreground">📊 数据可视化</span>
			<p class="mt-1">数据模型/适配器 → 表格/图表/地图 → 大屏设计</p>
		</div>
	</div>
</div>
