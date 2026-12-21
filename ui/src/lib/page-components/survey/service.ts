import { browser } from '$app/environment';
import type { SurveyJson, SurveyResultData, CustomSurvey } from './types';

const RESULTS_KEY = 'survey-results';
const SURVEYS_KEY = 'custom-surveys';

/** 问卷结果服务（localStorage 存储） */
export const surveyResultService = {
	getAll(): SurveyResultData[] {
		if (!browser) return [];
		try {
			return JSON.parse(localStorage.getItem(RESULTS_KEY) || '[]');
		} catch {
			return [];
		}
	},

	save(surveyId: string, title: string, data: Record<string, any>): SurveyResultData[] {
		const results = this.getAll();
		results.push({ id: surveyId, title, data, submittedAt: new Date().toISOString() });
		if (browser) localStorage.setItem(RESULTS_KEY, JSON.stringify(results));
		return results;
	},

	clear(): void {
		if (browser) localStorage.removeItem(RESULTS_KEY);
	}
};

/** 自定义问卷服务（localStorage 存储） */
export const customSurveyService = {
	getAll(): CustomSurvey[] {
		if (!browser) return [];
		try {
			return JSON.parse(localStorage.getItem(SURVEYS_KEY) || '[]');
		} catch {
			return [];
		}
	},

	getById(id: string): CustomSurvey | undefined {
		return this.getAll().find((s) => s.id === id);
	},

	create(json: SurveyJson | Record<string, any>): CustomSurvey {
		const surveys = this.getAll();
		const id = `survey-${Date.now()}`;
		const newSurvey: CustomSurvey = { id, json, createdAt: new Date().toISOString() };
		surveys.push(newSurvey);
		if (browser) localStorage.setItem(SURVEYS_KEY, JSON.stringify(surveys));
		return newSurvey;
	},

	update(id: string, json: SurveyJson | Record<string, any>): CustomSurvey | null {
		const surveys = this.getAll();
		const idx = surveys.findIndex((s) => s.id === id);
		if (idx === -1) return null;
		surveys[idx] = { ...surveys[idx], json };
		if (browser) localStorage.setItem(SURVEYS_KEY, JSON.stringify(surveys));
		return surveys[idx];
	},

	remove(id: string): boolean {
		const surveys = this.getAll();
		const filtered = surveys.filter((s) => s.id !== id);
		if (filtered.length === surveys.length) return false;
		if (browser) localStorage.setItem(SURVEYS_KEY, JSON.stringify(filtered));
		return true;
	}
};
