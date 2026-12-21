export interface QuestionTypeDef {
	type: string;
	label: string;
	icon: string;
}

export const questionTypes: QuestionTypeDef[] = [
	{ type: 'text', label: '单行文本', icon: '📝' },
	{ type: 'comment', label: '多行文本', icon: '📄' },
	{ type: 'radiogroup', label: '单选', icon: '🔘' },
	{ type: 'checkbox', label: '多选', icon: '☑️' },
	{ type: 'dropdown', label: '下拉选择', icon: '📋' },
	{ type: 'rating', label: '评分', icon: '⭐' },
	{ type: 'boolean', label: '是/否', icon: '✅' },
	{ type: 'ranking', label: '排序', icon: '🔢' },
	{ type: 'matrix', label: '矩阵单选', icon: '📊' },
	{ type: 'matrixdropdown', label: '矩阵下拉', icon: '📈' },
	{ type: 'matrixdynamic', label: '矩阵动态', icon: '📋' },
	{ type: 'multipletext', label: '多文本', icon: '📝' },
	{ type: 'file', label: '文件上传', icon: '📎' },
	{ type: 'signaturepad', label: '签名', icon: '✍️' },
	{ type: 'panel', label: '面板', icon: '📦' },
	{ type: 'paneldynamic', label: '动态面板', icon: '🔄' },
	{ type: 'html', label: 'HTML', icon: '🌐' },
	{ type: 'expression', label: '表达式', icon: '🔣' }
];

export const DEFAULT_PAGES = [{ name: 'page1', title: '第1页', elements: [] }];

export function createQuestion(type: string): Record<string, any> {
	const base: Record<string, any> = { type, name: `q${Date.now()}`, title: '新题目' };
	if (['radiogroup', 'checkbox', 'dropdown', 'ranking'].includes(type)) {
		base.choices = [
			{ value: 'opt1', text: '选项1' },
			{ value: 'opt2', text: '选项2' },
			{ value: 'opt3', text: '选项3' }
		];
	}
	if (type === 'rating') base.rateCount = 5;
	if (type === 'matrix') {
		base.columns = ['非常满意', '满意', '一般', '不满意'];
		base.rows = [
			{ value: 'row1', text: '项目1' },
			{ value: 'row2', text: '项目2' }
		];
	}
	if (type === 'matrixdropdown') {
		base.columns = [{ name: 'col1', title: '评分', cellType: 'rating', rateCount: 5 }];
		base.rows = [
			{ value: 'opt1', text: '项目1' },
			{ value: 'opt2', text: '项目2' }
		];
	}
	if (type === 'comment') base.rows = 4;
	if (type === 'text') base.placeHolder = '请输入...';
	if (type === 'file') {
		base.allowMultiple = false;
		base.maxSize = 10485760;
	}
	if (type === 'html') base.html = '<p>请在此输入说明文字...</p>';
	if (type === 'panel') {
		base.title = '题目组';
		base.elements = [];
	}
	return base;
}

export function buildLogicExpression(rules: Array<Record<string, any>>): string {
	if (!rules || rules.length === 0) return '';
	return rules
		.map((r) => {
			if (!r.target) return '';
			if (r.operator === 'empty') return `{${r.target}} empty`;
			if (r.operator === 'notempty') return `{${r.target}} notempty`;
			return `{${r.target}} ${r.operator} '${r.value}'`;
		})
		.filter(Boolean)
		.join(' and ');
}
