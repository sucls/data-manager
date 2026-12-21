/**
 *
 * @param option
 * @param prop
 * @param val
 */
export function updateOptionValue(option: object, prop: string, val:any) {
	const path = prop.split('.');
	let current = option;

	for (let i = 0; i < path.length - 1; i++) {
		const key = path[i];
		if (!current[key]) {
			// 如果当前属性不存在，检查下一个属性是否为数组索引
			const nextKey = path[i + 1];
			if (/^\d+$/.test(nextKey)) {
				// 如果下一个属性是数组索引，创建一个数组
				current[key] = [];
			} else {
				// 否则创建一个对象
				current[key] = {};
			}
		}
		current = current[key];
	}

	const lastKey = path[path.length - 1];
	current[lastKey] = val;

	return option;
}