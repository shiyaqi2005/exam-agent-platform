# 期末考试智能复习 Agent 平台模块与技术栈设计

## 1. 项目定位

本项目定位为一个 **基于 Spring Boot + Spring AI 的期末考试智能复习 Agent 平台**。

平台围绕期末复习场景，构建从课程资料上传、知识库构建、知识点整理、Agent 问答、智能出题、自动批改、错题诊断、薄弱点建模到个性化复习规划的完整学习闭环。

核心目标是：

```text
上传资料
→ 构建知识库
→ 多模态知识检索
→ 生成知识点笔记
→ Agent 答疑
→ 智能出题
→ 在线作答
→ 自动批改
→ 错题收录
→ 薄弱点分析
→ 个性化复习计划
→ 模拟考试
→ 学习监督与数据反馈
```

---

## 2. 已确定技术选型

| 分类 | 技术选型 |
|---|---|
| 后端框架 | Spring Boot 3 |
| AI 框架 | Spring AI |
| 业务数据库 | PostgreSQL |
| 知识库 / 检索引擎 | PostgreSQL + FAISS |
| 轻量检索服务 | Python + FAISS + FastAPI / Flask |
| Agent 编排 | Java 自研 Agent 工作流 |
| 模型调用 | 大模型 API / OpenAI-compatible API |
| 文件存储 | MinIO / 本地对象存储 |
| 缓存 | Redis |
| 安全认证 | Spring Security + JWT |
| ORM | Spring Data JPA / MyBatis Plus |
| API 文档 | SpringDoc OpenAPI / Swagger |
| 部署方式 | Docker Compose，后期可扩展 Kubernetes |
| 监控 | Micrometer + Prometheus + Grafana |
| 前端 | React / Vue |
| UI 组件 | Ant Design / Element Plus |
| 图表看板 | ECharts / AntV |
| 思维导图 | Mermaid / Markmap / AntV G6 |
| 公式渲染 | KaTeX / MathJax |

其中，PostgreSQL + FAISS 在本项目中不只是“向量库”，而是作为 **课程知识库检索体系** 使用：PostgreSQL 负责 chunk 与元数据存储、过滤和回表，轻量 Python 检索服务负责接收文档 chunk、调用 embedding、构建 FAISS 索引、查询相似 chunk，并返回 chunk_id 列表给主服务。

---

## 3. 系统模块总览

平台可以拆分为 **12 个业务模块 + 4 个公共基础模块**。

### 3.1 业务模块

```text
1. 用户与课程管理模块
2. 资料上传与知识库构建模块
3. 多模态知识检索模块
4. 知识点整理模块
5. 知识图谱与思维导图模块
6. Agent 问答模块
7. 智能出题模块
8. 在线作答与自动批改模块
9. 错题本模块
10. 学习画像与薄弱点建模模块
11. 个性化复习规划模块
12. 模拟考试与学习监督看板模块
```

### 3.2 公共基础模块

```text
A. 自研 Agent 工作流模块
B. 模型 API 网关模块
C. 内容质检模块
D. 可观测性与运维模块
```

---

# 4. 业务模块设计

## 4.1 用户与课程管理模块

### 模块定位

负责管理用户、课程、考试、学习档案，是所有业务数据的基础入口。

### 内部功能

| 功能 | 说明 |
|---|---|
| 用户注册 / 登录 | 支持账号密码、JWT 登录态 |
| 用户权限管理 | 普通用户、管理员、课程创建者 |
| 课程创建 | 用户可以创建课程，例如“数字图像处理” |
| 课程资料管理 | 管理每门课上传的 PDF、PPT、Word、图片 |
| 考试信息管理 | 考试时间、考试范围、题型比例、重点章节 |
| 学习档案初始化 | 为用户创建课程学习档案 |
| 用户课程关系 | 支持一个用户多个课程，一个课程多个资料 |

### 技术栈

| 层级 | 技术 |
|---|---|
| 后端接口 | Spring Boot Web |
| 鉴权认证 | Spring Security + JWT |
| 数据访问 | Spring Data JPA / MyBatis Plus |
| 数据库 | PostgreSQL |
| 缓存 | Redis |
| 参数校验 | Jakarta Bean Validation |
| API 文档 | SpringDoc OpenAPI / Swagger |

### 核心数据表

```text
user
role
user_role
course
exam
course_file
user_course
study_profile
```

### 后端接口示例

```text
POST /api/auth/login
POST /api/courses
GET  /api/courses/{courseId}
POST /api/courses/{courseId}/exam
GET  /api/users/me/profile
```

---

## 4.2 资料上传与知识库构建模块

### 模块定位

负责把用户上传的复习资料转换成可检索、可问答、可出题的知识库内容。

### 内部功能

| 功能 | 说明 |
|---|---|
| 文件上传 | 支持 PDF、PPT、Word、Markdown、图片 |
| 文件存储 | 原始文件存入 MinIO |
| 文档解析 | 提取文本、标题、页码、章节结构 |
| 图片抽取 | 从 PDF/PPT 中抽取图片、公式图、流程图 |
| OCR 识别 | 识别扫描件、截图、图片中的文字 |
| 图片 Caption | 调用多模态模型生成图片描述 |
| 表格解析 | 提取表格并转换为 Markdown Table |
| 文档切分 | 按章节、标题、语义段落切 chunk |
| Embedding 生成 | 调用 embedding API 生成向量 |
| 写入知识库 | 文本、图片描述、表格、公式等写入 PostgreSQL chunk 表，并同步到 Python FAISS 检索服务 |
| 解析任务状态 | 记录 pending/running/success/failed |

### 技术栈

| 功能 | 技术 |
|---|---|
| 文件上传 | Spring Boot MultipartFile |
| 文件存储 | MinIO |
| PDF 解析 | Apache PDFBox / Apache Tika |
| Word 解析 | Apache POI |
| PPT 解析 | Apache POI |
| OCR | PaddleOCR 服务 / 云 OCR API / 多模态 API |
| 图片理解 | 多模态模型 API，例如 Qwen-VL、GPT-4o 类 API |
| 文档切分 | 自研 Chunker |
| Embedding | Spring AI EmbeddingModel / OpenAI-compatible Embedding API |
| 知识库写入 | PostgreSQL + Python 检索服务 HTTP 接口 |
| 异步处理 | Spring Task / RabbitMQ / Kafka，MVP 可先使用 Spring Task |
| 状态管理 | PostgreSQL + Redis |

### 入库流程

```text
用户上传资料
→ 文件存入 MinIO
→ PostgreSQL 记录文件元数据
→ 创建解析任务
→ 解析文本 / 表格 / 图片
→ OCR / 图片 Caption
→ 文档切分
→ 调用 Embedding API
→ 写入 PostgreSQL
→ 调用 Python 检索服务构建 / 更新 FAISS 索引
→ 更新任务状态
```

### 知识库索引设计

```json
{
  "id": "chunk_id",
  "course_id": 1,
  "file_id": 10,
  "user_id": 1001,
  "content_type": "text | image | table | formula",
  "title": "第八讲 数学形态学",
  "chapter": "边缘检测",
  "page": 12,
  "content": "Sobel 算子是一种...",
  "ocr_text": "",
  "caption": "",
  "latex": "",
  "image_url": "",
  "embedding": [0.012, 0.034],
  "created_at": "2026-06-26"
}
```

---

## 4.3 多模态知识检索模块

### 模块定位

负责支持文本、图片、公式、表格等多类型资料的统一检索，是 RAG 和多模态问答的核心检索层。

### 支持的检索方式

```text
文本搜文本
文本搜图片
图片搜文本
图片搜图片
文本搜表格
公式检索
题目截图检索
```

### 内部功能

| 功能 | 说明 |
|---|---|
| 关键词检索 | 基于 PostgreSQL 元数据和文本字段过滤候选内容 |
| 向量检索 | 基于 embedding + FAISS 做语义搜索 |
| 混合检索 | PostgreSQL 候选过滤 + FAISS 召回 + Rerank |
| 元数据过滤 | 按用户、课程、章节、文件、页码过滤 |
| 图片 OCR 检索 | 用图片中的 OCR 文本参与搜索 |
| 图片 Caption 检索 | 用图片描述参与搜索 |
| 图片向量检索 | 支持图搜图、文搜图 |
| 表格检索 | 用表格 Markdown 和摘要检索 |
| 公式检索 | 用 LaTeX 和公式解释检索 |
| Rerank 重排序 | 对召回结果重新排序 |
| 来源溯源 | 返回文件名、页码、截图、原始段落 |

### 技术栈

| 能力 | 技术 |
|---|---|
| 元数据过滤 | PostgreSQL user_id、course_id、file_id、chapter_id |
| 向量检索 | Python 检索服务 + FAISS |
| 混合检索 | PostgreSQL 候选过滤 + FAISS + score fusion / rerank |
| 多模态检索 | OCR / Caption / 自建图文 embedding |
| 文本 embedding | bge / text-embedding API |
| 图片 embedding | CLIP / SigLIP / 多模态 embedding API |
| Rerank | bge-reranker / Cohere Rerank / Jina Reranker / LLM rerank |
| 过滤 | user_id、course_id、file_id、content_type |
| Java 客户端 | Spring WebClient / OpenFeign 调用 Python 检索服务 |
| Spring AI | EmbeddingModel / ChatClient |

### 检索流程

```text
用户问题 / 上传截图
→ Query 解析
→ 判断检索类型：文本 / 图片 / 公式 / 表格
→ 生成 query embedding
→ PostgreSQL 候选过滤
→ Python FAISS 向量召回
→ OCR / Caption 召回
→ 元数据过滤
→ Rerank
→ 返回 TopK 证据
```

---

## 4.4 知识点整理模块

### 模块定位

负责把课程资料自动整理成结构化复习笔记。

### 内部功能

| 功能 | 说明 |
|---|---|
| 章节知识点整理 | 按课程章节生成知识点 |
| Markdown 笔记生成 | 生成可阅读、可导出的 MD 笔记 |
| 图文并茂整理 | 在笔记中插入原课件图片、表格、公式 |
| 高频考点提取 | 从课件、习题、错题中提炼重点 |
| 易混淆知识点对比 | 生成对比表，例如 Sobel vs Prewitt |
| 公式整理 | 提取公式，生成 LaTeX 和解释 |
| 章节总结 | 每章输出核心概念、常考题型、易错点 |
| 版本管理 | 笔记更新后保留历史版本 |
| 导出功能 | 导出 Markdown / PDF，后期支持 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 知识召回 | PostgreSQL + Python FAISS 检索服务 |
| 内容生成 | Spring AI ChatClient |
| Prompt 模板 | 自研 Prompt Template |
| 结构化输出 | Java Record / DTO + Jackson |
| Markdown 生成 | 后端模板生成 |
| 公式展示 | LaTeX + 前端 KaTeX / MathJax |
| 图片展示 | MinIO URL |
| 版本存储 | PostgreSQL JSONB |
| 缓存 | Redis |

### 生成流程

```text
选择课程 / 章节
→ 检索该章节相关 chunk、图片、公式、表格
→ 组装上下文
→ 调用模型生成结构化知识点
→ 生成 Markdown
→ 存入 PostgreSQL
→ 前端渲染展示
```

### 推荐输出结构

```json
{
  "chapter": "边缘检测",
  "summary": "本章主要介绍...",
  "key_points": [],
  "formulas": [],
  "tables": [],
  "common_questions": [],
  "mistakes": [],
  "source_chunks": []
}
```

---

## 4.5 知识图谱与思维导图模块

### 模块定位

把知识点之间的关系结构化，形成知识网络和可视化思维导图。

### 内部功能

| 功能 | 说明 |
|---|---|
| 知识点实体抽取 | 从资料中抽取概念、算法、公式、题型 |
| 关系抽取 | 包含、依赖、对比、应用、推导 |
| 知识点层级构建 | 课程 → 章节 → 知识点 → 子知识点 |
| 思维导图生成 | 生成树状结构、Mermaid、Markmap |
| 图谱可视化 | 前端展示节点和边 |
| 薄弱点高亮 | 根据掌握度高亮薄弱节点 |
| 复习路径推荐 | 根据依赖关系推荐学习顺序 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 实体关系抽取 | Spring AI ChatClient + Prompt |
| 结构化输出 | JSON Schema / Java DTO |
| 图谱存储 MVP | PostgreSQL node-edge 表 |
| 复杂图查询后期 | Neo4j，可选 |
| 思维导图 | Mermaid / Markmap |
| 图谱可视化 | AntV G6 / ECharts Graph |
| 薄弱点数据 | 学习画像模块提供 mastery_score |

### 数据表设计

```text
knowledge_node
- id
- course_id
- name
- type
- chapter
- importance
- description

knowledge_edge
- id
- course_id
- source_node_id
- target_node_id
- relation_type
```

### 输出示例

```text
图像处理
├── 图像增强
│   ├── 空域增强
│   ├── 频域增强
│   └── 图像锐化
└── 图像分割
    ├── 阈值分割
    ├── 边缘检测
    └── 区域生长
```

---

## 4.6 Agent 问答模块

### 模块定位

用户可以基于课程资料向 Agent 提问，Agent 通过 RAG 检索资料后回答。

### 内部功能

| 功能 | 说明 |
|---|---|
| 课程资料问答 | 回答基于用户上传资料 |
| 多轮追问 | 支持上下文连续对话 |
| 来源引用 | 返回文件名、页码、章节、图片来源 |
| 图文问答 | 问题中可包含图片、公式截图 |
| 错题追问 | 用户可以问“这题为什么错” |
| 不同解释风格 | 简单版、考试版、例题版、速记版 |
| 流式回答 | 像 ChatGPT 一样逐字输出 |
| 对话历史 | 保存每次问答和检索证据 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 大模型调用 | Spring AI ChatClient |
| RAG 检索 | PostgreSQL + Python FAISS 检索服务 |
| 多模态输入 | 图片 OCR + 多模态模型 API |
| 对话状态 | PostgreSQL + Redis |
| 流式输出 | SSE / WebSocket |
| Prompt 管理 | 自研 Prompt 模板 |
| Agent 编排 | 自研工作流 |
| 来源溯源 | PostgreSQL chunk metadata |

### 问答流程

```text
用户提问
→ 保存用户消息
→ Query 改写
→ 知识库混合检索
→ Rerank
→ 构造 Prompt
→ 调用模型 API
→ 流式返回
→ 保存回答和引用来源
```

### 回答约束

Agent 问答应遵循：

```text
必须优先基于课程资料回答
资料不足时明确说明
尽量返回来源页码
对考试复习场景给出简洁结论
```

---

## 4.7 智能出题模块

### 模块定位

根据课程资料、知识点和用户薄弱点自动生成练习题。

### 内部功能

| 功能 | 说明 |
|---|---|
| 按课程出题 | 选择某门课生成题目 |
| 按章节出题 | 选择某一章出题 |
| 按知识点出题 | 针对具体知识点训练 |
| 按薄弱点出题 | 根据用户薄弱知识点强化 |
| 按题型出题 | 选择题、判断题、填空题、简答题、计算题 |
| 按难度出题 | 简单、中等、困难 |
| 变式题生成 | 根据错题生成同类题 |
| 标准答案生成 | 生成答案和解析 |
| 题目质检 | 检查答案是否唯一、解析是否合理 |
| 题库入库 | 结构化保存生成题目 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 知识点召回 | PostgreSQL + Python FAISS 检索服务 |
| 出题模型 | Spring AI ChatClient |
| 结构化输出 | Java DTO / Record / Jackson |
| 题目存储 | PostgreSQL JSONB |
| 题目去重 | PostgreSQL + FAISS 相似检索 / embedding |
| 内容质检 | LLM Judge + 规则校验 |
| 异步生成 | Spring Task / RabbitMQ |
| 缓存 | Redis |

### 出题流程

```text
用户选择章节 / 知识点 / 难度 / 题型
→ 检索相关资料
→ 组装出题 Prompt
→ LLM 生成题目 JSON
→ 格式校验
→ 质检 Agent 检查
→ 存入题库
→ 返回给用户
```

### 题目结构

```json
{
  "question_type": "short_answer",
  "difficulty": "medium",
  "knowledge_points": ["Sobel算子", "边缘检测"],
  "question": "简述 Sobel 算子的基本思想。",
  "answer": "Sobel算子通过加权平均差分近似图像梯度...",
  "explanation": "它相比简单差分具有一定平滑效果...",
  "score": 10,
  "rubric": []
}
```

---

## 4.8 在线作答与自动批改模块

### 模块定位

负责用户在线答题、自动评分、生成解析和错因分析。

### 内部功能

| 功能 | 说明 |
|---|---|
| 在线答题 | 支持练习模式和考试模式 |
| 答案提交 | 记录用户答案和提交时间 |
| 客观题批改 | 选择题、判断题规则匹配 |
| 填空题批改 | 关键词 + 语义相似度 |
| 主观题批改 | Rubric + LLM 评分 |
| 计算题批改 | 结果校验 + 步骤分析 |
| 扣分点分析 | 告诉用户为什么扣分 |
| 标准答案展示 | 展示答案和解析 |
| 自动加入错题本 | 错题自动流转到错题模块 |
| 批改日志记录 | 记录模型评分过程，便于追踪 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 答题接口 | Spring Boot REST |
| 批改逻辑 | Java 规则引擎 + Spring AI |
| 主观题评分 | ChatClient + Rubric Prompt |
| 答题记录 | PostgreSQL |
| 幂等控制 | Redis token / 分布式锁 |
| 异步批改 | Spring Task / RabbitMQ |
| 防重复提交 | Redis |
| 结果缓存 | Redis |

### 批改策略

```text
选择题 / 判断题：
标准答案匹配

填空题：
标准答案 + 同义词 + embedding 相似度

简答题：
评分 Rubric + LLM 批改

计算题：
最终结果校验 + 关键步骤识别 + LLM 解释
```

### 批改结果结构

```json
{
  "score": 7,
  "total_score": 10,
  "is_correct": false,
  "error_reason": "表达不完整",
  "deductions": [
    "没有说明加权平均差分思想",
    "没有提到抗噪性"
  ],
  "suggestion": "建议重新复习 Sobel 与 Prewitt 的区别。"
}
```

---

## 4.9 错题本模块

### 模块定位

负责收集、分类、复习和强化用户错题，是复习闭环的关键模块。

### 内部功能

| 功能 | 说明 |
|---|---|
| 自动收录错题 | 批改后错误题目自动进入错题本 |
| 手动收藏错题 | 用户可主动加入错题 |
| 错题分类 | 按课程、章节、知识点、题型、难度 |
| 错因标签 | 概念不清、公式错误、计算错误、审题错误 |
| 错题重做 | 支持重新作答 |
| 变式训练 | 根据错题生成相似题 |
| 掌握状态 | 未掌握、复习中、已掌握 |
| 下次复习时间 | 根据遗忘曲线或规则安排 |
| 错题导出 | 导出 Markdown / PDF，后期支持 |
| 错题统计 | 统计高频错题和高频错因 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 错题存储 | PostgreSQL |
| 错因分析 | Spring AI ChatClient |
| 错题检索 | PostgreSQL + FAISS |
| 变式题生成 | 智能出题模块复用 |
| 复习调度 | Spring Scheduler |
| 缓存统计 | Redis |
| 导出 | Markdown 模板 / PDF 导出工具 |

### 核心数据表

```text
wrong_question
- id
- user_id
- course_id
- question_id
- knowledge_point_id
- user_answer
- correct_answer
- error_reason
- mastery_status
- wrong_count
- review_count
- last_review_time
- next_review_time
```

### 状态流转

```text
答错
→ 自动加入错题本
→ 标记未掌握
→ 推荐复习
→ 用户重做
→ 再次批改
→ 更新掌握状态
→ 生成变式题强化
```

---

## 4.10 学习画像与薄弱点建模模块

### 模块定位

根据用户学习行为、答题表现和错题情况，构建用户知识点掌握模型。

### 内部功能

| 功能 | 说明 |
|---|---|
| 学习行为采集 | 记录看笔记、问答、做题、复习、模拟考 |
| 答题表现统计 | 正确率、耗时、错因、题型表现 |
| 知识点掌握度 | 给每个知识点计算掌握分 |
| 薄弱点识别 | 找出低掌握度知识点 |
| 错因分布分析 | 分析用户主要错误类型 |
| 遗忘曲线建模 | 根据时间衰减掌握度 |
| 复习优先级计算 | 根据重要性、薄弱度、遗忘程度排序 |
| 画像更新事件 | 做题后实时更新画像 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 行为日志 | PostgreSQL / 后期 ClickHouse |
| 掌握度模型 | Java 规则模型 |
| 实时统计 | Redis |
| 事件驱动 | Spring Event / RabbitMQ |
| 数据聚合 | SQL 聚合 |
| 画像解释 | Spring AI 生成自然语言诊断 |

### 掌握度模型 MVP

```text
掌握度 =
正确率 × 0.45
+ 最近表现 × 0.25
+ 复习完成度 × 0.15
+ 主观题得分率 × 0.15
```

### 薄弱优先级

```text
薄弱优先级 =
知识点重要性 × 错误频率 × 遗忘程度 × 考试相关性
```

### 核心数据表

```text
user_knowledge_mastery
- user_id
- course_id
- knowledge_point_id
- mastery_score
- correct_count
- wrong_count
- practice_count
- last_practice_time
- last_review_time
- next_review_time
```

---

## 4.11 个性化复习规划模块

### 模块定位

根据考试时间、课程重点、薄弱知识点和错题情况，生成动态复习计划。

### 内部功能

| 功能 | 说明 |
|---|---|
| 每日复习计划 | 生成每天要复习的章节、知识点、题目 |
| 考前冲刺计划 | 根据考试倒计时安排重点强化 |
| 错题重练计划 | 定期安排错题复习 |
| 薄弱点强化 | 优先复习低掌握度知识点 |
| 间隔重复 | 根据遗忘曲线安排复习时间 |
| 动态调整 | 根据最新做题情况调整计划 |
| 复习任务生成 | 生成笔记阅读、练习题、错题重做、模拟考任务 |
| 计划解释 | Agent 解释为什么这样安排 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 计划生成 | Java 规则引擎 + Spring AI |
| 任务调度 | Spring Scheduler / Quartz |
| 数据存储 | PostgreSQL |
| 缓存 | Redis |
| 复习建议生成 | ChatClient |
| 前端日历 | FullCalendar / Ant Design Calendar |

### 计划生成流程

```text
读取考试时间
→ 读取考试范围
→ 读取知识点重要性
→ 读取用户掌握度
→ 读取错题本
→ 计算复习优先级
→ 生成每日任务
→ 调用 LLM 生成复习建议
```

### 复习任务类型

```text
review_note       阅读知识点笔记
practice          做练习题
wrong_review      错题重做
mock_exam         模拟考试
ask_agent         向 Agent 提问
mindmap_review    看思维导图
```

---

## 4.12 模拟考试与学习监督看板模块

### 模块定位

模拟真实期末考试流程，并通过数据看板监督复习进度。

### 内部功能：模拟考试

| 功能 | 说明 |
|---|---|
| 自动组卷 | 按考试范围、题型比例、难度比例生成试卷 |
| 限时考试 | 前端倒计时，后端记录开始时间 |
| 自动交卷 | 时间到自动提交 |
| 试卷批改 | 客观题同步，主观题异步 |
| 考后报告 | 总分、题型得分、章节得分 |
| 考后诊断 | 分析薄弱知识点和失分原因 |
| 冲刺建议 | 根据模拟考结果生成复习建议 |

### 内部功能：学习监督看板

| 功能 | 说明 |
|---|---|
| 复习打卡 | 每天完成任务后打卡 |
| 番茄钟 | 记录专注学习时长 |
| 任务提醒 | 提醒完成今日复习计划 |
| 学习日报 | 自动总结当天复习表现 |
| 学习周报 | 总结一周学习趋势 |
| 数据看板 | 正确率、完成率、错题数、掌握度趋势 |
| 考试倒计时 | 展示距离考试剩余天数 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 组卷算法 | Java 规则算法 |
| 考试状态 | PostgreSQL + Redis |
| 限时控制 | 前端 Timer + 后端开始时间校验 |
| 自动交卷 | Spring Scheduler |
| 批改 | 自动批改模块复用 |
| 报告生成 | SQL 聚合 + Spring AI |
| 数据看板 | ECharts / AntV |
| 通知提醒 | 站内通知 / 邮件 / WebSocket |
| 日报周报 | Spring Scheduler + ChatClient |

### 考试状态机

```text
未开始
→ 进行中
→ 已提交
→ 批改中
→ 已完成
→ 已生成报告
```

---

# 5. 公共基础模块设计

## 5.1 自研 Agent 工作流模块

### 模块定位

用于统一编排资料解析、知识整理、RAG 问答、出题、批改、诊断、复习规划等 Agent 任务。

### 内部功能

| 功能 | 说明 |
|---|---|
| Agent 定义 | 每个 Agent 负责一个任务 |
| Workflow 定义 | 定义执行步骤 |
| 上下文传递 | 在步骤之间传递 state |
| 工具调用 | 检索、出题、批改、画像更新等工具 |
| 失败重试 | 模型调用失败、检索失败时重试 |
| 执行日志 | 记录每个步骤输入输出 |
| 状态持久化 | 长任务可恢复 |
| 人工中断 / 继续 | 后期支持 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 工作流核心 | Java 自研状态机 |
| Agent 接口 | Java Interface |
| 上下文对象 | AgentContext |
| 状态存储 | PostgreSQL JSONB |
| 临时状态 | Redis |
| 异步执行 | Spring Task / RabbitMQ |
| 日志 | Logback + PostgreSQL |
| 模型调用 | Spring AI ChatClient |
| 工具调用 | Java Service Bean |

### Agent 类型

```text
DocumentParseAgent
KnowledgeOrganizeAgent
KnowledgeGraphAgent
RetrievalAgent
QuestionGenerationAgent
GradingAgent
DiagnosisAgent
ReviewPlanAgent
SupervisionAgent
QualityCheckAgent
```

### 工作流示例

资料入库工作流：

```text
DocumentParseAgent
→ OCRAgent
→ ChunkingAgent
→ EmbeddingAgent
→ IndexingAgent
→ QualityCheckAgent
```

答题批改工作流：

```text
AnswerSubmitAgent
→ GradingAgent
→ ErrorDiagnosisAgent
→ WrongQuestionAgent
→ MasteryUpdateAgent
→ ReviewPlanUpdateAgent
```

---

## 5.2 模型 API 网关模块

### 模块定位

统一管理所有大模型、Embedding 模型和多模态模型调用，避免业务模块直接调用外部 API。

### 内部功能

| 功能 | 说明 |
|---|---|
| Chat 模型调用 | 问答、总结、出题、批改 |
| Embedding 模型调用 | 文本、图片向量生成 |
| 多模态模型调用 | 图片理解、题目截图解析 |
| 模型路由 | 不同任务选择不同模型 |
| API Key 管理 | 多 Key 轮询、限流 |
| 降级策略 | 主模型失败切备用模型 |
| 调用日志 | 记录 token、耗时、错误 |
| 成本统计 | 统计每个用户/课程消耗 |
| Prompt 模板管理 | 不同模块复用 Prompt |

### 技术栈

| 功能 | 技术 |
|---|---|
| 模型接入 | Spring AI ChatClient |
| OpenAI-compatible | Spring AI OpenAI Model |
| Embedding | Spring AI EmbeddingModel |
| 配置管理 | Spring ConfigurationProperties |
| 限流 | Redis |
| 重试 | Resilience4j / Spring Retry |
| 日志 | PostgreSQL / 后期 ClickHouse |
| Prompt 管理 | YAML / 数据库模板 |

### 模型路由示例

```text
知识点总结：高质量 Chat API
智能出题：高质量 Chat API
自动批改：稳定低温 Chat API
错因分析：低温 Chat API
Embedding：Embedding API
图片理解：多模态 API
```

---

## 5.3 内容质检模块

### 模块定位

AI 生成内容可能出现格式错误、答案错误、幻觉或重复，因此需要对笔记、题目、答案、批改结果进行质量控制。

### 内部功能

| 功能 | 说明 |
|---|---|
| 格式校验 | 检查 JSON 字段是否完整 |
| 来源校验 | 知识点是否来自课程资料 |
| 答案一致性校验 | 题目、答案、解析是否一致 |
| 重复题检测 | 通过相似度搜索检测重复 |
| 难度校验 | 判断题目难度是否符合设置 |
| 幻觉检测 | 回答是否脱离资料 |
| 用户反馈 | 用户可标记“答案错误” |
| 版本回滚 | 内容错误时回退旧版本 |

### 技术栈

| 功能 | 技术 |
|---|---|
| JSON 校验 | Jackson + Bean Validation |
| 来源校验 | PostgreSQL chunk 证据匹配 |
| 一致性校验 | LLM Judge |
| 重复检测 | embedding + FAISS |
| 用户反馈 | PostgreSQL |
| 版本管理 | PostgreSQL JSONB |
| 人工审核 | 管理后台，后期支持 |

---

## 5.4 可观测性与运维模块

### 模块定位

保证系统稳定运行，方便定位 RAG、模型调用、批改、检索等问题。

### 内部功能

| 功能 | 说明 |
|---|---|
| 接口日志 | 记录请求路径、耗时、状态码 |
| 模型调用日志 | 记录模型、token、耗时、错误 |
| RAG 检索日志 | 记录 query、召回 chunk、score |
| Agent 执行日志 | 记录每个 Agent step 输入输出 |
| 异常监控 | 记录系统异常 |
| 指标监控 | QPS、错误率、响应时间 |
| 链路追踪 | 跟踪一次问答完整链路 |
| 配置管理 | 区分开发、测试、生产环境 |

### 技术栈

| 功能 | 技术 |
|---|---|
| 日志 | Logback |
| 指标 | Micrometer |
| 监控 | Prometheus + Grafana |
| 链路追踪 | OpenTelemetry |
| 错误上报 | Sentry，可选 |
| 部署 | Docker Compose |
| 网关 | Nginx |
| 配置 | Spring Profiles |

---

# 6. 推荐开发顺序

| 阶段 | 模块 | 原因 |
|---|---|---|
| 第一阶段 | 用户与课程管理 | 所有数据挂靠用户和课程 |
| 第一阶段 | 资料上传与知识库构建 | RAG 基础 |
| 第一阶段 | 多模态知识检索 | 平台核心检索层 |
| 第一阶段 | Agent 问答 | 最容易展示效果 |
| 第二阶段 | 知识点整理 | 形成复习资料生产能力 |
| 第二阶段 | 智能出题 | 形成训练能力 |
| 第二阶段 | 在线批改 | 形成练习闭环 |
| 第二阶段 | 错题本 | 形成复习闭环 |
| 第三阶段 | 学习画像 | 实现个性化 |
| 第三阶段 | 复习规划 | 实现自适应复习 |
| 第三阶段 | 模拟考试 | 提升考试场景完整度 |
| 第三阶段 | 监督看板 | 提升产品展示效果 |

---

# 7. 项目介绍

本项目基于 Spring Boot + Spring AI 构建期末考试智能复习 Agent 平台，使用 PostgreSQL 存储用户、课程、题库、错题、学习画像和文档 chunk 等业务数据，使用轻量 Python 检索服务维护 FAISS 索引，支持 PostgreSQL 元数据过滤、FAISS 向量召回、Rerank 以及 OCR/Caption/Embedding 驱动的多模态知识搜索。

系统通过自研 Agent 工作流编排资料解析、知识点整理、RAG 问答、智能出题、自动批改、错题诊断和个性化复习规划等任务，形成从资料上传、知识结构化、练习批改到薄弱点强化的完整复习闭环。

---

# 8. 项目亮点

```text
1. 使用 Spring Boot + Spring AI 构建企业级 AI 后端架构。
2. 使用 PostgreSQL + FAISS + 轻量 Python 检索服务实现课程知识检索。
3. 支持 OCR、图片 Caption、图片 Embedding 的多模态知识检索。
4. 自研 Agent 工作流，编排资料解析、知识整理、出题、批改、诊断等任务。
5. 通过 PostgreSQL 建模用户、课程、题库、错题、学习画像等核心业务数据。
6. 通过错题本、薄弱点建模和复习规划形成个性化学习闭环。
7. 通过内容质检模块降低 AI 生成题目、答案、笔记时的幻觉和错误风险。
8. 通过日志、指标、链路追踪提升系统可观测性。
```

---

# 9. 可扩展方向

```text
1. 引入 Neo4j，增强知识图谱复杂关系查询能力。
2. 引入 RabbitMQ / Kafka，实现更完整的异步事件驱动架构。
3. 引入 ClickHouse，支持大规模学习行为分析。
4. 引入 Kubernetes，支持多服务弹性部署。
5. 引入多模型路由，根据任务自动选择不同模型。
6. 引入更强的多模态模型，实现题目截图、公式截图、流程图的深度理解。
7. 引入 BKT / IRT / DKT 等知识追踪算法，增强学习画像建模能力。
8. 支持移动端、小程序端和 Web 端多端同步。
```
