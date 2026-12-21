export interface MenuItem {
	id: string;
	name: string;
	text: string;
	icon?: string;
	url?: string;
	type?: 'window' | 'page' | 'link';
	children?: MenuItem[];
}

export type { User } from './system';
export type { UserInfo } from './auth';

/* ===== 平台通用类型（引用 types/common） ===== */
export type {
	PageRequest,
	SortRequest,
	PageQuery,
	PageResponse,
	SaveResponse,
	DeleteResponse,
	BatchResponse,
	FilterCondition,
	FilterOperator,
	DataStatus,
	ActiveStatus
} from '$lib/types/common';

export {
	DataStatusValues,
	DataStatusLabels,
	DataStatusColors,
	ActiveStatusValues,
	ActiveStatusLabels
} from '$lib/types/common';

/* ===== 数据生产 ===== */
export type {
	Dimension,
	DimensionDataType,
	DimensionSaveRequest,
	DimensionQuery,
	DimensionPageResponse,
	DimensionItem,
	DimensionItemSaveRequest,
	Measure,
	MeasureDataType,
	AggregationMethod,
	MeasureSaveRequest,
	MeasureQuery,
	Catalog,
	CatalogSaveRequest,
	CollectionInstrument,
	InstrumentStatus,
	InstrumentSaveRequest,
	InstrumentPublishRequest,
	FormField,
	FormFieldType,
	FieldValidation,
	FieldOption,
	CollectionSubmitRequest,
	CollectionSubmitResponse,
	ImportRecord,
	ImportColumn,
	FileType,
	ImportStatus,
	FileUploadRequest,
	ColumnMappingConfirmRequest
} from './data-production';

/* ===== 数据管理 ===== */
export type {
	CollectedData,
	DataQuery,
	DataBatchRequest,
	CleaningRule,
	CleaningRuleType,
	CleaningRuleConfig,
	CleaningJob,
	CleaningJobCreateRequest,
	CleaningJobResult,
	ArchivePolicy,
	DataPageResponse
} from './data-management';

export { DATA_STATUS_FLOW } from './data-management';

/* ===== 数据集 ===== */
export type {
	DataSet,
	DataSetColumn,
	ColumnDataType,
	ColumnSemanticType,
	DataSetSourceType,
	DataSetStatus,
	DataSetCreateRequest,
	DataSetVersion,
	DataSetPublishRequest,
	DataSetRollbackRequest,
	DataSetDataQuery,
	DataSetDataResponse,
	DataSetPageResponse
} from './data-sets';

/* ===== 数据模型 ===== */
export type {
	DataModel,
	ModelStatus,
	DataModelSaveRequest,
	ModelMapping,
	ComputedField,
	ComputeFunction,
	ModelTemplate,
	ModelTemplateCategory,
	ApplyTemplateRequest,
	ModelDataQuery,
	ModelDataResponse,
	DataModelPageResponse
} from './data-models';

/* ===== 数据适配器 ===== */
export type {
	DataAdapter,
	AdapterType,
	AdapterDirection,
	AdapterStatus,
	AdapterSaveRequest,
	ConversionRule,
	AdapterExecuteRequest,
	AdapterExecuteResult,
	AdapterTestRequest,
	BuiltInAdapter,
	AdapterPageResponse
} from './data-adapters';

export { BUILT_IN_ADAPTERS } from './data-adapters';

/* ===== 数据可视化 ===== */
export type {
	Dashboard,
	DashboardStatus,
	DashboardSaveRequest,
	DashboardWidget,
	VizType,
	VizDataSource,
	WidgetConfig,
	TableWidgetConfig,
	ChartWidgetConfig,
	ChartType,
	ChartSeriesConfig,
	MapWidgetConfig,
	MapType,
	MetricWidgetConfig,
	TextWidgetConfig,
	ImageWidgetConfig,
	DashboardPageResponse
} from './data-visualization';
