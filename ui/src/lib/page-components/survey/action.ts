import type { ActionReturn } from 'svelte/action';
import type { SurveyOptions } from './types';

/**
 * Svelte 5 action: use:survey={options}
 * 自动加载 SurveyJS 并渲染问卷到指定 DOM 节点
 */
export function survey(node: HTMLElement, options: SurveyOptions): ActionReturn<SurveyOptions> {
	let surveyModel: any = null;
	let currentOptions = options;

	async function init() {
		const { json, data, readonly, onComplete, onValueChanged, onPageChange } = currentOptions;
		if (!json) return;

		const { SurveyModel } = await import('survey-core');
		await import('survey-core/survey-core.min.css');
		await import('survey-core/i18n/simplified-chinese');
		const { renderSurvey } = await import('survey-js-ui');

		const model = new SurveyModel(json);
		if (data) model.data = data;
		model.locale = 'zh-cn';

		if (readonly) model.mode = 'display';

		if (onComplete) model.onComplete.add((sender: any) => onComplete(sender.data));
		if (onValueChanged) {
			model.onValueChanged.add((sender: any, opts: any) =>
				onValueChanged({ name: opts.name, value: opts.value, oldValue: opts.oldValue })
			);
		}
		if (onPageChange) {
			model.onCurrentPageChanged.add((sender: any) => onPageChange(sender.currentPageNo));
		}

		renderSurvey(model, node);
		surveyModel = model;
	}

	init();

	return {
		update(newOptions: SurveyOptions) {
			if (JSON.stringify(newOptions.json) !== JSON.stringify(currentOptions.json)) {
				if (surveyModel) {
					try {
						surveyModel.dispose();
					} catch {}
				}
				currentOptions = newOptions;
				init();
			} else {
				const dataChanged = JSON.stringify(newOptions.data) !== JSON.stringify(currentOptions.data);
				if (dataChanged && surveyModel) surveyModel.data = newOptions.data;
				currentOptions = newOptions;
			}
		},
		destroy() {
			if (surveyModel) {
				try {
					surveyModel.dispose();
				} catch {}
			}
		}
	};
}
