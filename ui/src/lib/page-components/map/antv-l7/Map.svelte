<script lang="ts" module>

	export interface MapProps {
		class?: string;
		mapId?: string;
	}

</script>

<script lang="ts">

	import { onMount } from 'svelte';
	import { Scene } from "@antv/l7";
	import { cn } from '$lib/utils';
	import { createFillLayer, createLineLayer, createMap, createPointLayer } from '$lib/page-components/map/antv-l7';

	let {
		class: className,
		mapId,
	}: MapProps = $props();

	let ref: HTMLDivElement|undefined = undefined;

	const initMap = (container:HTMLDivElement):void => {
		const scene = initScene(container);

		scene.on('loaded', () => {
			console.log( '地图加载完成' )
			afterSceneLoaded(scene);
		})
	}

	const initScene = (container:HTMLDivElement):Scene => {
		const scene = new Scene({
			id: container,
			map: createMap('tmap', {}),
			logoVisible: false,
			stencil: false,
			antialias: false,
			preserveDrawingBuffer: false,
			renderer: 'regl',
		});

		scene.setEnableRender(true);
		scene.setMapStatus({
			resizeEnable: true,
			dragEnable: true,
			keyboardEnable: false,
			doubleClickZoom: true,
			zoomEnable: true,
			rotateEnable: false,
		})
		// scene.setMapStyle('light');
		return scene;
	}

	const afterSceneLoaded = (scene:Scene) =>{
		// 加载中国
		fetch(
			"https://gw.alipayobjects.com/os/bmw-prod/d6da7ac1-8b4f-4a55-93ea-e81aa08f0cf3.json"
		)
			.then(res => res.json())
			.then(data => {
				const line = createLineLayer(data);
				const fill = createFillLayer(data);
				scene.addLayer(fill);
				scene.addLayer(line);
			})

		// 加载文字
		fetch(
			"https://gw.alipayobjects.com/os/bmw-prod/c4a6aa9d-8923-4193-a695-455fd8f6638c.json"
		)
			.then(res => res.json())
			.then(data => {
				const point = createPointLayer(data);
				scene.addLayer(point);
			})
	}

	onMount(()=>{
		if( ref ){
			initMap(ref)
		}
	})

</script>

<!-- 地图容器 -->
<div class={cn(className, 'flex-1 relative')} bind:this={ref}>

</div>