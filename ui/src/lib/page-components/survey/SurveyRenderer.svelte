<script lang="ts">
	import { survey } from './action';
	import type { SurveyOptions } from './types';

	let {
		json,
		data,
		readonly = false,
		oncomplete,
		onvaluechange,
		onpagechange
	}: {
		json: SurveyOptions['json'];
		data?: Record<string, any>;
		readonly?: boolean;
		oncomplete?: (data: Record<string, any>) => void;
		onvaluechange?: (detail: { name: string; value: any; oldValue: any }) => void;
		onpagechange?: (page: number) => void;
	} = $props();
</script>

<div
	use:survey={{
		json,
		data,
		readonly,
		onComplete: oncomplete,
		onValueChanged: onvaluechange,
		onPageChange: onpagechange
	}}
	class="min-h-[200px]"
></div>
