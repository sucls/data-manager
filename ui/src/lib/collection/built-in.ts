import { collectionTypeManager } from './manager.svelte';
import { questionnairePlugin } from './plugins/questionnaire/plugin';

/**
 * 注册所有内置采集类型插件
 * 应用初始化时调用
 */
export function registerBuiltInCollectionTypes(): void {
	// 问卷 — SurveyJS
	collectionTypeManager.register(questionnairePlugin);

	// 表单式采集 — x-data-spreadsheet（待实现）
	// 通过空壳占位，后续 Phase 实现
	collectionTypeManager.register({
		type: 'form',
		name: '表单式采集',
		description: '类似 Excel 的表格化数据采集',
		icon: 'form',
		defaultModel: { columns: [], rows: [] },
		designer: null as unknown as any,
		renderer: null as unknown as any
	});

	// Excel 采集（待实现）
	collectionTypeManager.register({
		type: 'excel',
		name: 'Excel采集',
		description: '以 Excel 模板形式定义采集格式',
		icon: 'fileText',
		defaultModel: { columns: [] },
		designer: null as unknown as any,
		renderer: null as unknown as any
	});
}
