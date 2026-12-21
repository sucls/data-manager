/**
 * ============================================================
 * 采集工具核心类型
 *
 * 采集工具是数据采集的"形式"，不同类型的采集工具拥有不同的模型定义。
 * 系统通过 CollectionTypePlugin 接口支持可扩展的采集类型。
 * ============================================================
 */

/**
 * 采集工具类型插件
 *
 * 每种采集形式（表单、问卷、Excel等）实现此接口注册到系统。
 * 注册后，采集设计器根据 type 自动加载对应的 Designer 和 Renderer。
 */
export interface CollectionTypePlugin {
	/** 类型唯一标识，如 'form' / 'questionnaire' / 'excel' */
	type: string;
	/** 显示名称，如 '表单式采集' */
	name: string;
	description: string;
	/** 图标名称（引用 $lib/icons/svgs/） */
	icon: string;

	/**
	 * 该类型的默认模型定义（JSON Schema 格式）
	 * 用户在设计器中编辑后会更新 model，最终存入 CollectionCollectionInstrument.model
	 */
	defaultModel: unknown;

	/** 设计器组件 —— 用于采集工具设计页（/collection/design） */
	designer: any;

	/** 运行时渲染器组件 —— 用于数据采集页，接收 model 渲染采集界面 */
	renderer: any;
}

/**
 * 采集工具状态
 * draft: 设计中，不可用于采集
 * published: 已发布，可采集数据
 * closed: 已关闭，停止采集
 */
export type InstrumentStatus = 'draft' | 'published' | 'closed';
