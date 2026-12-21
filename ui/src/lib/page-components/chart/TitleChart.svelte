<script lang="ts">

	import { Chart } from '$lib/page-components/chart';

	let {
		title = '',
		... props
	} = $props();
</script>

<div class="flex flex-1">
	<div class="w-full">
		{title}
	</div>
	<Chart class="flex-1" {...props} />
</div>