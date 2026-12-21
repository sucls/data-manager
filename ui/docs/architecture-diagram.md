# 数据管理系统 — 全流程架构图

```mermaid
flowchart TB
    %% ===== 样式定义 =====
    classDef metadata fill:#e1f5fe,stroke:#0288d1,color:#01579b
    classDef design fill:#f3e5f5,stroke:#7b1fa2,color:#4a148c
    classDef collect fill:#e8f5e9,stroke:#388e3c,color:#1b5e20
    classDef manage fill:#fff3e0,stroke:#f57c00,color:#e65100
    classDef dataset fill:#fce4ec,stroke:#c62828,color:#b71c1c
    classDef model fill:#f1f8e9,stroke:#558b2f,color:#33691e
    classDef adapter fill:#ede7f6,stroke:#4527a0,color:#311b92
    classDef viz fill:#e0f7fa,stroke:#00838f,color:#006064
    classDef registry fill:#fff8e1,stroke:#f9a825,color:#f57f17
    classDef storage fill:#f5f5f5,stroke:#9e9e9e,color:#424242

    %% ===== 数据生产：元数据 =====
    subgraph prod_metadata["① 数据生产 · 元数据管理"]
        direction TB
        MD_DIM["维度管理<br/>Dimension<br/>string/number/date/boolean"]
        MD_MEA["度量管理<br/>Measure<br/>integer/decimal/percentage"]
        MD_CAT["目录管理<br/>Catalog<br/>树形分类结构"]
    end

    %% ===== 数据生产：采集工具设计 =====
    subgraph prod_design["① 数据生产 · 采集工具设计"]
        direction TB
        CD["采集设计器<br/>CollectionDesigner.svelte"]

        subgraph registry["采集工具注册表 (InstrumentTypeRegistry)"]
            RT_FORM["form<br/>表单设计器"]
            RT_QUES["questionnaire<br/>问卷设计器"]
            RT_EXCEL["excel-template<br/>Excel模板设计器"]
            RT_CUSTOM["custom<br/>扩展点..."]
        end

        CD -->|"按 instrumentType 分发"| registry

        RF["FormDesigner<br/>FieldPalette + FormCanvas<br/>+ PropertyPanel"]
        RF2["QuestionnaireDesigner<br/>分节/分页设计"]
        RF3["ExcelTemplateDesigner<br/>列定义 + 格式"]
        RT_FORM --> RF
        RT_QUES --> RF2
        RT_EXCEL --> RF3

        MD_DIM -.->|"关联维度"| RF
        MD_MEA -.->|"关联度量"| RF
    end

    %% ===== 数据生产：数据采集/导入 =====
    subgraph prod_collect["① 数据生产 · 数据采集与导入"]
        direction TB

        subgraph collection_runtime["采集运行时"]
            RENDER_FORM["FormRenderer<br/>表单渲染器"]
            RENDER_QUES["QuestionnaireRenderer<br/>问卷渲染器"]
            RENDER_EXCEL["ExcelTemplateRenderer<br/>Excel填表渲染器"]
        end

        subgraph import_flow["数据导入"]
            UPLOAD["UploadZone<br/>文件拖拽上传"]
            PARSE["ParsePreview<br/>解析预览"]
            MAPPER["FieldMapper<br/>列 → 维度/度量 映射"]
            CONFIRM["ImportSummary<br/>确认导入"]
        end

        RENDER_FORM -->|"提交"| COLLECTED_DATA
        RENDER_QUES -->|"提交"| COLLECTED_DATA
        RENDER_EXCEL -->|"提交"| COLLECTED_DATA
        UPLOAD --> PARSE --> MAPPER --> CONFIRM --> COLLECTED_DATA

        COLLECTED_DATA["📦 原始数据<br/>CollectedData<br/>统一存储格式"]
    end

    %% ===== 数据管理 =====
    subgraph mgmt["② 数据管理"]
        direction TB
        DL["数据列表<br/>DataTable + 状态筛选"]
        SW["状态流转<br/>草稿→待审→批准→发布→归档"]
        BA["BatchActionBar<br/>批量操作"]
        CL["数据清洗<br/>CleaningRule<br/>去重/格式化/替换/填充"]
        AR["数据归档"]

        DL --> SW
        DL --> BA
        DL --> CL
        DL --> AR
    end

    %% ===== 数据集 =====
    subgraph ds["③ 数据集"]
        direction TB
        DS_LIST["数据集列表<br/>DataSet"]
        DS_PUB["发布管理<br/>选择源 → 配置列 → 发布"]
        DS_VER["版本管理<br/>DataSetVersion"]
        DS_QUERY["查询API<br/>DataSetQuery"]

        DS_LIST --> DS_PUB
        DS_PUB --> DS_VER
        DS_VER --> DS_QUERY
    end

    %% ===== 数据模型 =====
    subgraph dm["④ 数据模型"]
        direction TB
        DM_LIST["模型列表<br/>DataModel"]
        DM_EDIT["模型编辑器<br/>DataModelEditor"]
        DM_MAP["字段映射<br/>ModelMapping<br/>datasetField → modelField"]
        DM_CALC["计算字段<br/>ComputedField<br/>表达式引擎"]
        DM_PREVIEW["模型预览"]
        DM_TEMPLATE["模型模板<br/>ModelTemplate"]

        DM_LIST --> DM_EDIT
        DM_EDIT --> DM_MAP
        DM_EDIT --> DM_CALC
        DM_MAP --> DM_PREVIEW
        DM_CALC --> DM_PREVIEW
        DM_TEMPLATE -.->|"一键应用"| DM_EDIT
    end

    %% ===== 数据适配器 =====
    subgraph da["⑤ 数据适配器"]
        direction TB

        subgraph adapter_registry["适配器注册表 (DataAdapterRegistry)"]
            A1["string-to-number<br/>类型转换"]
            A2["date-format<br/>日期格式化"]
            A3["json-to-csv<br/>格式转换"]
            A4["自定义脚本"]
        end

        DA_LIST["适配器列表<br/>DataAdapter"]
        DA_EDIT["适配器编辑器<br/>FieldMappingEditor"]
        DA_TEST["测试面板<br/>AdapterTestPanel"]
        DA_RULES["转换规则<br/>ConversionRule"]

        DA_LIST --> DA_EDIT
        DA_EDIT --> adapter_registry
        DA_EDIT --> DA_TEST
        DA_EDIT --> DA_RULES
    end

    %% ===== 数据可视化 =====
    subgraph dv["⑥ 数据可视化"]
        direction TB

        subgraph viz_views["展示方式"]
            V_TABLE["数据表格<br/>DataTable + 列配置"]
            V_CHART["数据图表<br/>ChartConfigurator<br/>layerchart / echarts"]
            V_MAP["数据地图<br/>MapConfigurator<br/>svelte-maplibre"]
        end

        subgraph dashboard["大屏设计器"]
            DASH["DashboardBuilder"]
            WP["WidgetPalette<br/>组件面板"]
            DC["DashboardCanvas<br/>网格布局"]
            WIDGETS["Widget 组件库<br/>Table/Chart/Map/Metric/Text/Image"]

            DASH --> WP
            DASH --> DC
            WP --> WIDGETS
            DC --> WIDGETS
        end

        V_TABLE --> DASH
        V_CHART --> DASH
        V_MAP --> DASH
    end

    %% ===== 核心数据流连接 =====
    MD_DIM --> CD
    MD_MEA --> CD
    MD_CAT --> CD

    CD --> collection_runtime

    COLLECTED_DATA --> DL
    DL --> DS_LIST
    DS_QUERY --> DM_LIST
    DS_QUERY --> V_TABLE
    DS_QUERY --> V_CHART
    DS_QUERY --> V_MAP
    DM_LIST --> DA_LIST
    DM_EDIT --> V_CHART
    DM_EDIT --> V_TABLE
    DA_LIST --> V_CHART
    DA_LIST --> V_TABLE

    %% ===== 底部说明 =====
    class MD_DIM,MD_MEA,MD_CAT metadata
    class CD,RF,RF2,RF3 design
    class RENDER_FORM,RENDER_QUES,RENDER_EXCEL,UPLOAD,PARSE,MAPPER,CONFIRM,COLLECTED_DATA collect
    class DL,SW,BA,CL,AR manage
    class DS_LIST,DS_PUB,DS_VER,DS_QUERY dataset
    class DM_LIST,DM_EDIT,DM_MAP,DM_CALC,DM_PREVIEW,DM_TEMPLATE model
    class DA_LIST,DA_EDIT,DA_TEST,DA_RULES adapter
    class V_TABLE,V_CHART,V_MAP,DASH,WP,DC,WIDGETS viz
    class registry,adapter_registry registry
```

## 数据流向总览

```
① 数据生产
   元数据定义 ──→ 采集工具设计 ──→ 发布采集 → 数据入库
                                     文件导入 ──┘
                                          ↓
② 数据管理 ──→ 数据清洗、状态流转、归档
                      ↓
③ 数据集 ──→ 发布为标准化数据资产
                 ↓
          ┌──────┴──────┐
          ↓              ↓
④ 数据模型        ⑥ 数据可视化
  字段映射          表格/图表/地图
  计算字段              ↓
          ↓         大屏设计器
⑤ 数据适配器           ↑
  类型/格式转换  ──────┘
```

## 两个注册表架构

| 注册表               | 位置                                    | 作用                          |
| -------------------- | --------------------------------------- | ----------------------------- |
| **采集工具注册表**   | `src/lib/collection/registry.svelte.ts` | 采集类型 → 设计器/渲染器 映射 |
| **数据适配器注册表** | `src/lib/adapters/registry.svelte.ts`   | 内置/自定义转换器管理         |
