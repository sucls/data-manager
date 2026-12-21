/** SurveyJS 核心类型定义 */

export type QuestionType =
	| 'text'
	| 'checkbox'
	| 'radiogroup'
	| 'dropdown'
	| 'comment'
	| 'rating'
	| 'ranking'
	| 'matrix'
	| 'matrixdropdown'
	| 'matrixdynamic'
	| 'boolean'
	| 'html'
	| 'expression'
	| 'imagepicker'
	| 'file'
	| 'signaturepad'
	| 'paneldynamic'
	| 'panel'
	| 'multipletext'
	| 'buttongroup';

export interface SurveyChoice {
	value: string | number;
	text?: string;
}

export interface MatrixColumn {
	name: string;
	title: string;
	cellType?: QuestionType;
	choices?: (string | SurveyChoice)[];
	isRequired?: boolean;
}

// ─── Validators ───

export type ValidatorType = 'numeric' | 'text' | 'answercount' | 'regex' | 'email' | 'expression';

export interface ValidatorBase {
	type: ValidatorType;
	text?: string;
}
export interface NumericValidator extends ValidatorBase {
	type: 'numeric';
	minValue?: number;
	maxValue?: number;
}
export interface TextValidator extends ValidatorBase {
	type: 'text';
	minLength?: number;
	maxLength?: number;
}
export interface AnswerCountValidator extends ValidatorBase {
	type: 'answercount';
	minCount?: number;
	maxCount?: number;
}
export interface RegexValidator extends ValidatorBase {
	type: 'regex';
	regex: string;
	caseInsensitive?: boolean;
}
export interface EmailValidator extends ValidatorBase {
	type: 'email';
}
export interface ExpressionValidator extends ValidatorBase {
	type: 'expression';
	expression: string;
}
export type SurveyValidator =
	| NumericValidator
	| TextValidator
	| AnswerCountValidator
	| RegexValidator
	| EmailValidator
	| ExpressionValidator;

// ─── Triggers ───

export type TriggerType =
	| 'visible'
	| 'complete'
	| 'setvalue'
	| 'skip'
	| 'runexpression'
	| 'copyvalue';
export interface TriggerBase {
	type: TriggerType;
	expression: string;
}
export interface TriggerVisible extends TriggerBase {
	type: 'visible';
	pages?: string[];
	questions?: string[];
}
export interface TriggerComplete extends TriggerBase {
	type: 'complete';
}
export interface TriggerSetValue extends TriggerBase {
	type: 'setvalue';
	setToName: string;
	setValue: any;
}
export interface TriggerSkip extends TriggerBase {
	type: 'skip';
	gotoName: string;
}
export interface TriggerRunExpression extends TriggerBase {
	type: 'runexpression';
	runExpression: string;
	setToName?: string;
}
export interface TriggerCopyValue extends TriggerBase {
	type: 'copyvalue';
	fromName: string;
	setToName: string;
}
export type SurveyTrigger =
	| TriggerVisible
	| TriggerComplete
	| TriggerSetValue
	| TriggerSkip
	| TriggerRunExpression
	| TriggerCopyValue;

// ─── Questions ───

export interface QuestionBase {
	name: string;
	type: QuestionType;
	title?: string;
	description?: string;
	isRequired?: boolean;
	visible?: boolean;
	readOnly?: boolean;
	visibleIf?: string;
	enableIf?: string;
	requiredIf?: string;
	validators?: SurveyValidator[];
}

export interface TextQuestion extends QuestionBase {
	type: 'text';
	placeHolder?: string;
	inputType?: string;
}
export interface CommentQuestion extends QuestionBase {
	type: 'comment';
	rows?: number;
	placeHolder?: string;
}
export interface RadiogroupQuestion extends QuestionBase {
	type: 'radiogroup';
	choices: (string | SurveyChoice)[];
	colCount?: number;
}
export interface CheckboxQuestion extends QuestionBase {
	type: 'checkbox';
	choices: (string | SurveyChoice)[];
	colCount?: number;
	maxSelectedChoices?: number;
}
export interface DropdownQuestion extends QuestionBase {
	type: 'dropdown';
	choices: (string | SurveyChoice)[];
}
export interface RatingQuestion extends QuestionBase {
	type: 'rating';
	rateCount?: number;
	rateMin?: number;
	rateMax?: number;
}
export interface RankingQuestion extends QuestionBase {
	type: 'ranking';
	choices: (string | SurveyChoice)[];
}
export interface MatrixQuestion extends QuestionBase {
	type: 'matrix';
	columns: (string | SurveyChoice)[];
	rows: (string | SurveyChoice)[];
}
export interface MatrixDropdownQuestion extends QuestionBase {
	type: 'matrixdropdown';
	columns: MatrixColumn[];
	rows: (string | SurveyChoice)[];
}
export interface MatrixDynamicQuestion extends QuestionBase {
	type: 'matrixdynamic';
	columns: MatrixColumn[];
	rowCount?: number;
}
export interface BooleanQuestion extends QuestionBase {
	type: 'boolean';
	labelTrue?: string;
	labelFalse?: string;
}
export interface HtmlQuestion extends QuestionBase {
	type: 'html';
	html: string;
}
export interface ExpressionQuestion extends QuestionBase {
	type: 'expression';
	expression: string;
	format?: string;
}
export interface FileQuestion extends QuestionBase {
	type: 'file';
	allowMultiple?: boolean;
	maxSize?: number;
}
export interface SignaturePadQuestion extends QuestionBase {
	type: 'signaturepad';
	penColor?: string;
}
export interface PanelDynamicQuestion extends QuestionBase {
	type: 'paneldynamic';
	templateElements: Question[];
	panelCount?: number;
}
export interface PanelQuestion extends QuestionBase {
	type: 'panel';
	elements: Question[];
}
export interface MultipleTextQuestion extends QuestionBase {
	type: 'multipletext';
	items?: { name: string; title: string }[];
}
export interface ButtonGroupQuestion extends QuestionBase {
	type: 'buttongroup';
	choices: (string | SurveyChoice)[];
}

export type Question =
	| TextQuestion
	| CommentQuestion
	| RadiogroupQuestion
	| CheckboxQuestion
	| DropdownQuestion
	| RatingQuestion
	| RankingQuestion
	| MatrixQuestion
	| MatrixDropdownQuestion
	| MatrixDynamicQuestion
	| BooleanQuestion
	| HtmlQuestion
	| ExpressionQuestion
	| FileQuestion
	| SignaturePadQuestion
	| PanelDynamicQuestion
	| PanelQuestion
	| MultipleTextQuestion
	| ButtonGroupQuestion;

// ─── Survey Structure ───

export interface SurveyPage {
	name: string;
	title?: string;
	description?: string;
	elements: Question[];
	visible?: boolean;
}

export interface SurveyJson {
	title?: string;
	description?: string;
	pages: SurveyPage[];
	showQuestionNumbers?: 'on' | 'off' | 'onPage';
	showProgressBar?: 'off' | 'top' | 'bottom' | 'both';
	firstPageIsStarted?: boolean;
	showPreviewBeforeComplete?: boolean;
	mode?: 'edit' | 'display';
	locale?: string;
	completeText?: string;
	triggers?: SurveyTrigger[];
}

// ─── Runtime ───

export interface SurveyResultData {
	id: string;
	title: string;
	data: Record<string, any>;
	submittedAt: string;
}

export interface CustomSurvey {
	id: string;
	json: SurveyJson | Record<string, any>;
	createdAt: string;
}

export interface SurveyLogicRule {
	type: 'visibleIf' | 'enableIf' | 'requiredIf';
	target: string;
	operator: '=' | '!=' | '>' | '<' | 'contains' | 'empty' | 'notempty';
	value: string;
}

export type SurveyRow = SurveyChoice;

export interface SurveyOptions {
	json: SurveyJson | Record<string, any>;
	data?: Record<string, any>;
	readonly?: boolean;
	onComplete?: (data: Record<string, any>) => void;
	onValueChanged?: (detail: { name: string; value: any; oldValue: any }) => void;
	onPageChange?: (page: number) => void;
}
