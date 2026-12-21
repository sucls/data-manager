export interface LngLat{
	lat: number;
	lng: number;
}

export interface Point{
	id: string;
	text: string;
}

export interface Data {
	text: string;
	value: number;
	unit?: string;
}

export interface MapPoint extends Point, Data, LngLat{
	items?: MapPoint[];
}