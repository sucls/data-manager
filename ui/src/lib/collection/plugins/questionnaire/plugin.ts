import type { CollectionTypePlugin } from '../../types';
import SurveyDesigner from '$lib/page-components/survey/SurveyDesigner.svelte';
import SurveyRenderer from '$lib/page-components/survey/SurveyRenderer.svelte';

export const questionnairePlugin: CollectionTypePlugin = {
	type: 'questionnaire',
	name: '问卷',
	description: '基于 SurveyJS 的调查问卷，支持多种题型和逻辑跳转',
	icon: 'questionnaire',

	defaultModel: {
		title: '新建问卷',
		pages: [{ name: 'page1', title: '第1页', elements: [] }],
		showQuestionNumbers: 'on',
		showProgressBar: 'top'
	},

	designer: SurveyDesigner,
	renderer: SurveyRenderer
};
