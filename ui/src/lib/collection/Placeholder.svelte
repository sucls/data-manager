<script lang="ts">
	import { Icon } from '$lib/icons';
	let { name = '组件' }: { name?: string } = $props();
</script>

<div
	class="flex flex-1 items-center justify-center rounded-lg border-2 border-dashed p-8 text-muted-foreground"
>
	<div class="text-center">
		<Icon name="wrench" size={36} class="mx-auto mb-3 opacity-40" />
		<p class="text-sm">「{name}」开发中</p>
	</div>
</div>
