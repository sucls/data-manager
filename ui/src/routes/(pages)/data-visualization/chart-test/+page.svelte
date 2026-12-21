<script lang="ts">

	import { Chart } from '$lib/page-components/chart';
	import type { DataCube } from '$lib/common/data-struct/datacube/types';
	import type { ChartConfigOption } from '$lib/page-components/chart/type';
	import { buildChartOption } from '$lib/page-components/chart/utils';
	import { genNumber } from '$lib/utils/data';
	import { buildCubeData } from '$lib/common/data-struct/datacube/utils';
	import type { EChartsOption } from 'echarts';
	import TitleChart from '$lib/page-components/chart/TitleChart.svelte';

	const dataCube1 = buildCubeData(Array(11).fill(0).map((_,i)=>`25年${i+1}月`),['指标1','指标2'],	[()=>genNumber(300,100),()=>genNumber(500,200)])

	const dataCube2 = buildCubeData(Array(11).fill(0).map((_,i)=>`25年${i+1}月`),['指标3','指标4'],	[()=>genNumber(200, 100),()=>genNumber(200,100)])

	const dataCube3 = buildCubeData(Array(11).fill(0).map((_,i)=>`25年${i+1}月`),['指标5','指标6'],	[()=>genNumber(300,100),()=>genNumber(30,-10)])

	const chartConfig1:ChartConfigOption = {
		chartType: ["bar"]
	}
	const chartConfig2:ChartConfigOption = {
		chartType: ["line"]
	}
	const chartConfig3:ChartConfigOption = {
		chartType: ["bar","line"]
	}

	const asChartOption = (dataCube:DataCube, chartConfig:ChartConfigOption): EChartsOption => {
		const option = buildChartOption(dataCube, ()=>chartConfig);
		// console.log( option )
		return option;
	}
</script>

<div class="flex flex-1">
	<Chart class="flex-1" option={asChartOption(dataCube1, chartConfig1)}/>
	<Chart class="flex-1" option={asChartOption(dataCube2, chartConfig2)}/>
	<Chart class="flex-1" option={asChartOption(dataCube3, chartConfig3)}/>
</div>
<div class="flex flex-1">
	<TitleChart class="flex-1" option={asChartOption(dataCube1, chartConfig1)}/>
	<TitleChart class="flex-1" option={asChartOption(dataCube2, chartConfig2)}/>
	<TitleChart class="flex-1" option={asChartOption(dataCube3, chartConfig3)}/>
</div>