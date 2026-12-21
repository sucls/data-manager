
/**
 * 随机数
 */
export const genNumber = (max: number, min: number, fixed = 0, weight?: number): number => {
	if (weight) {
		const maxWidget = 5;
		const avg = (max - min) / maxWidget;
		const _min = weight == 1 ? min : avg * (weight - 1);
		const _max = weight == maxWidget ? max : avg * weight;
		return genNumber(_max, _min, fixed);
	}
	return Number((Math.random() * (max - min) + min).toFixed(fixed));
};
