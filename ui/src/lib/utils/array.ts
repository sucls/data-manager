/** 数组右补齐 */
export function fillArray<T>(
	records: T[] | undefined,
	count: number,
	fillValue: T = {} as T
): void {
	if (!records || records.length >= count) return;
	for (let i = records.length; i < count; i++) records.push(fillValue);
}
