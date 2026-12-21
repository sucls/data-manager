import { LineLayer, PointLayer, PolygonLayer } from '@antv/l7';
import { GaodeMap, Map, MapLibre, TMap } from '@antv/l7-maps';
import type { GeoJSON } from 'geojson';
import type { IMapWrapper } from '@antv/l7-core/es/services/map/IMapService';

type MapType = 'gaode' | 'maplibre' | 'tmap' | 'custom';

export const createMap = (mapType: MapType, option: Record<string, any>): IMapWrapper => {
	if (mapType === 'gaode') {
		return new GaodeMap({
			style: 'dark',
			center: [107.054293, 35.246265],
			zoom: 5,
			token: 'b67cb3218de9c06b3ed393bf56d3cf60'
		});
	} else if (mapType === 'maplibre') {
		return new MapLibre({
			zoom: 10,
			style: 'https://api.maptiler.com/maps/streets/style.json?key=YbCPLULzWdf1NplssEIc', // style URL
			minZoom: 0,
			maxZoom: 18
		});
	} else if (mapType === 'tmap') {
		return new TMap({
			token: '7fc1e8a44596d6b1acd5015996fccffc',
			style: 'light',
			center: [107.054293, 35.246265],
			zoom: 5
		});
	} else if (mapType === 'custom') {
		// todo
		const mapInstance = undefined;
		return new Map({
			mapInstance
		});
	} else {
		const type: never = mapType;
		console.log(type);
		return new Map({});
	}
};

export const createPointLayer = (data: GeoJSON) => {
	return new PointLayer({
		zIndex: 5
	})
		.source(data, {
			parser: {
				type: 'json',
				coordinates: 'center'
			}
		})
		.color('#fff')
		.shape('name', 'text')
		.size(12)
		.style({
			opacity: 1,
			stroke: '#fff',
			strokeWidth: 0,
			padding: [5, 5],
			textAllowOverlap: false
		});
};

export const createLineLayer = (data: GeoJSON) => {
	return new LineLayer({
		zIndex: 2
	})
		.source(data)
		.color('rgb(93,112,146)')
		.size(0.6)
		.style({
			opacity: 1
		});
};

export const createPolygonLayer = (data: GeoJSON) => {
	return new PolygonLayer({
		autoFit: true
	})
		.source(data)
		.shape('extrude')
		.style({
			opacity: 1
		});
};

export const createFillLayer = (data: GeoJSON) => {
	return new PolygonLayer({
		autoFit: true
	})
		.source(data)
		.color('name', [
			'rgb(239,243,255)',
			'rgb(189,215,231)',
			'rgb(107,174,214)',
			'rgb(49,130,189)',
			'rgb(8,81,156)'
		])
		.shape('fill')
		.active(true)
		.active({ color: 'red' })
		.style({
			opacity: 1
		});
};
