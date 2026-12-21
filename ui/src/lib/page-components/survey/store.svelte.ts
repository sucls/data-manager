/**
 * SurveyJS 问卷设计器状态管理
 * SurveyJS JSON 结构高度动态，全部使用 any 类型
 */

export function createSurveyStore() {
	let pages = $state<any[]>([]);

	function updatePageElements(pageIndex: number, updater: (els: any[]) => any[]) {
		const page = pages[pageIndex];
		if (!page) return;
		pages[pageIndex] = { ...page, elements: updater(page.elements || []) };
	}

	function updateQuestionProps(q: any, pageIndex: number, updater: (el: any) => any) {
		const page = pages[pageIndex];
		if (!page) return;
		pages[pageIndex] = {
			...page,
			elements: (page.elements || []).map((el: any) => (el.name === q.name ? updater(el) : el))
		};
	}

	return {
		get pages() {
			return pages;
		},

		initSurvey(initialJson?: any) {
			if (initialJson) pages = initialJson.pages || [];
		},

		addPage(page?: any) {
			pages = [
				...pages,
				page || { name: `page${pages.length + 1}`, title: `第${pages.length + 1}页`, elements: [] }
			];
		},

		removePage(idx: number) {
			pages = pages.filter((_: any, i: number) => i !== idx);
		},

		addQuestion(question: any, pageIndex: number) {
			updatePageElements(pageIndex, (els) => [...els, question]);
		},

		updateQuestion(question: any, pageIndex: number) {
			updateQuestionProps(question, pageIndex, (el) => ({ ...el, ...question }));
		},

		removeQuestion(idx: number, pageIndex: number) {
			updatePageElements(pageIndex, (els) => els.filter((_: any, j: number) => j !== idx));
		},

		moveQuestion(idx: number, offset: number, pageIndex: number) {
			const page = pages[pageIndex];
			if (!page) return;
			const newIdx = idx + offset;
			if (newIdx < 0 || newIdx >= (page.elements || []).length) return;
			const elements = [...(page.elements || [])];
			[elements[idx], elements[newIdx]] = [elements[newIdx], elements[idx]];
			updatePageElements(pageIndex, () => elements);
		},

		addChoice(q: any, pageIndex: number, choice?: any) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				choices: [
					...(el.choices || []),
					choice || { value: `选项${(el.choices?.length || 0) + 1}` }
				]
			}));
		},

		removeChoice(q: any, pageIndex: number, idx: number) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				choices: el.choices?.filter((_: any, j: number) => j !== idx)
			}));
		},

		updateChoiceProp(q: any, pageIndex: number, idx: number, prop: string, value: string) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				choices: el.choices?.map((c: any, j: number) => (j === idx ? { ...c, [prop]: value } : c))
			}));
		},

		addMatrixRow(q: any, pageIndex: number, row?: any) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				rows: [...(el.rows || []), row || { value: `项目${(el.rows?.length || 0) + 1}` }]
			}));
		},

		removeMatrixRow(q: any, pageIndex: number, idx: number) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				rows: el.rows?.filter((_: any, j: number) => j !== idx)
			}));
		},

		updateMatrixRowProp(q: any, pageIndex: number, idx: number, prop: string, value: string) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				rows: el.rows?.map((r: any, j: number) => (j === idx ? { ...r, [prop]: value } : r))
			}));
		},

		addMatrixCol(q: any, pageIndex: number) {
			updateQuestionProps(q, pageIndex, (el: any) => {
				const newCol =
					el.type === 'matrix'
						? `列${(el.columns?.length || 0) + 1}`
						: { name: `col${Date.now()}`, title: '新列', cellType: 'text' };
				return { ...el, columns: [...(el.columns || []), newCol] };
			});
		},

		removeMatrixCol(q: any, pageIndex: number, idx: number) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				columns: el.columns?.filter((_: any, j: number) => j !== idx)
			}));
		},

		addLogicRule(q: any, pageIndex: number) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				_logicRules: [
					...(el._logicRules || []),
					{ type: 'visibleIf', target: '', operator: '=', value: '' }
				]
			}));
		},

		updateLogicRule(
			q: any,
			pageIndex: number,
			idx: number,
			fieldOrRule: string | any,
			value?: string
		) {
			updateQuestionProps(q, pageIndex, (el: any) => {
				const rules = [...(el._logicRules || [])];
				if (typeof fieldOrRule === 'string') {
					rules[idx] = { ...rules[idx], [fieldOrRule]: value };
				} else {
					rules[idx] = fieldOrRule;
				}
				return { ...el, _logicRules: rules };
			});
		},

		removeLogicRule(q: any, pageIndex: number, idx: number) {
			updateQuestionProps(q, pageIndex, (el: any) => ({
				...el,
				_logicRules: el._logicRules?.filter((_: any, j: number) => j !== idx)
			}));
		}
	};
}
