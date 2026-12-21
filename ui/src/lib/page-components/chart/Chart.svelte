<script lang="ts" module>
	import type { EChartsType, EChartsOption } from 'echarts';

	export interface ChartProps{
		class?: string;
		id?: string;
		option: EChartsOption;
		onSeriesClick?: (params: any, instance?: EChartsType) => void;
	}
</script>
<script lang="ts">
	import { onMount } from 'svelte';
	import * as echarts from 'echarts';
	import { cn } from '$lib/utils';
	import './theme';

	import {
		BarChart,
		LineChart,
		PieChart,
		RadarChart,
		GaugeChart,
		FunnelChart,
		ScatterChart
	} from 'echarts/charts';
	import {
		TitleComponent,
		TooltipComponent,
		GridComponent,
		LegendComponent,
		ToolboxComponent,
		DataZoomComponent,
		VisualMapComponent
	} from 'echarts/components';
	import { LabelLayout, UniversalTransition } from 'echarts/features';
	import { CanvasRenderer } from 'echarts/renderers';

	echarts.use([
		BarChart,
		LineChart,
		PieChart,
		RadarChart,
		GaugeChart,
		FunnelChart,
		ScatterChart,
		TitleComponent,
		TooltipComponent,
		GridComponent,
		LegendComponent,
		ToolboxComponent,
		DataZoomComponent,
		VisualMapComponent,
		LabelLayout,
		UniversalTransition,
		CanvasRenderer
	]);

	let {
		class: className,
		id = '',
		option,
		onSeriesClick
	}: ChartProps = $props();

	let ref: HTMLDivElement;
	let instance: EChartsType | undefined;

	onMount(() => {
		instance = echarts.init(ref, 'default', { renderer: 'canvas' });
		if (option) instance.setOption(option);
		if (onSeriesClick) {
			instance.on('click', (params: any) => onSeriesClick(params, instance));
		}

		const onResize = () => {
			if (instance && !instance.isDisposed()) instance.resize();
		};

		window.addEventListener('resize', onResize);
		const observer = new ResizeObserver(() => onResize());
		observer.observe(ref);

		return () => {
			window.removeEventListener('resize', onResize);
			observer.disconnect();
			instance?.dispose();
			instance = undefined;
		};
	});

	$effect(() => {
		if (instance && option) instance.setOption(option, true);
	});
</script>

<div {id} class={cn('size-full', className)} bind:this={ref}></div>
