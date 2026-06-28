期末考试智能复习 Agent 平台开发计划

1. 项目目标

本项目是一个基于 Spring Boot + Spring AI 的期末考试智能复习 Agent 平台，目标不是做一个简单 Demo，而是构建一个完整、可扩展、可长期维护的智能复习系统。

平台核心闭环为：

资料上传
→ 文档解析
→ 知识库构建
→ 多模态知识检索
→ 知识点整理
→ Agent 答疑
→ 智能出题
→ 在线作答
→ 自动批改
→ 错题收录
→ 薄弱点分析
→ 个性化复习计划
→ 模拟考试
→ 学习监督与数据反馈

系统最终要支持用户围绕某一门课程完成从“资料输入”到“考试复习”的完整学习流程。

⸻

2. 业务场景分析

2.1 用户核心使用场景

用户上传课程 PDF、PPT、Markdown、图片等复习资料后，系统自动解析课程内容，构建知识库，并围绕资料生成复习笔记、知识图谱、练习题和个性化复习计划。

典型场景包括：

场景 1：上传课件，自动生成知识点笔记
场景 2：基于课程资料向 Agent 提问
场景 3：按章节、知识点、难度自动出题
场景 4：用户在线作答，系统自动批改
场景 5：错题自动进入错题本
场景 6：系统根据错题和答题记录分析薄弱点
场景 7：根据考试时间生成每日复习计划
场景 8：考前自动生成模拟试卷和冲刺建议

2.2 系统建设重点

本项目最重要的不是单点功能，而是构建学习闭环：

课程资料 → 知识结构 → 练习题 → 作答记录 → 错题 → 薄弱点 → 复习计划 → 再练习

因此后端设计必须重点关注：

1. 课程、知识点、题目、错题、用户画像之间的数据关系
2. 文档解析、RAG 检索、Agent 问答、出题、批改之间的链路打通
3. AI 生成内容的结构化、可追踪、可质检
4. 用户学习行为的持续记录和分析
5. 后续扩展模拟考试、看板、监督提醒等能力

⸻

3. 总体技术栈

3.1 后端技术栈

类型	技术
后端框架	Spring Boot 3
AI 框架	Spring AI
开发语言	Java
API 风格	RESTful API
鉴权认证	Spring Security + JWT
ORM	Spring Data JPA 或 MyBatis Plus
业务数据库	PostgreSQL
缓存	Redis
知识库检索	PostgreSQL + FAISS
文件存储	MinIO / 本地对象存储
模型调用	OpenAI-compatible API
Agent 编排	Java 自研工作流
异步任务	Spring Task，后期 RabbitMQ / Kafka
API 文档	SpringDoc OpenAPI / Swagger
监控	Micrometer + Prometheus + Grafana
部署	Docker Compose，后期 Kubernetes
轻量检索服务	Python + FAISS + FastAPI / Flask

3.2 前端技术栈

类型	技术
前端框架	React / Vue
UI 组件	Ant Design / Element Plus
图表	ECharts / AntV
知识图谱	AntV G6 / ECharts Graph
思维导图	Mermaid / Markmap
公式渲染	KaTeX / MathJax
流式回答	SSE / WebSocket

3.3 AI 能力技术栈

能力	技术
Chat 模型	Spring AI ChatClient
Embedding	Spring AI EmbeddingModel / OpenAI-compatible Embedding API
多模态理解	OCR + 多模态模型 API
RAG 检索	PostgreSQL 元数据过滤 + FAISS 向量召回 + Rerank
题目生成	Prompt + 结构化 JSON 输出
主观题批改	Rubric Prompt + LLM 评分
内容质检	规则校验 + LLM Judge
Agent 编排	自研 Agent Workflow

⸻

4. 系统总体架构

4.1 分层架构

建议采用清晰的企业级分层结构：

前端层
  └── Web / H5 / 管理后台
接口层
  └── Controller / REST API / SSE API
业务服务层
  └── UserService
  └── CourseService
  └── KnowledgeBaseService
  └── QuestionService
  └── AnswerEvaluationService
  └── WrongQuestionService
  └── WeaknessAnalysisService
  └── ReviewPlanService
  └── AgentQaService
AI 编排层
  └── AgentWorkflowEngine
  └── PromptTemplateService
  └── ModelGatewayService
  └── RagRetrievalService
  └── QualityCheckService
基础设施层
  └── PostgreSQL
  └── Redis
  └── Python Retrieval Service
  └── FAISS Index
  └── MinIO
  └── Model API
  └── OCR / Multimodal API

4.2 后端包结构建议

com.examagent
├── common
│   ├── config
│   ├── exception
│   ├── response
│   ├── security
│   └── utils
├── user
├── course
├── file
├── knowledgebase
├── retrieval
├── note
├── graph
├── question
├── answer
├── wrongquestion
├── mastery
├── reviewplan
├── mockexam
├── agent
│   ├── core
│   ├── workflow
│   ├── tools
│   └── prompts
├── model
│   ├── gateway
│   ├── chat
│   ├── embedding
│   └── multimodal
└── observability

4.3 核心设计原则

1. Controller 只负责参数接收和返回，不写业务逻辑。
2. Service 负责业务流程编排。
3. Agent Workflow 负责 AI 多步骤任务编排。
4. Model Gateway 统一封装所有模型调用。
5. Retrieval Service 统一封装 PostgreSQL 元数据检索和 Python FAISS 检索服务调用。
6. 文件解析、Embedding、索引构建必须异步化。
7. 所有 AI 生成内容必须结构化入库。
8. 所有 RAG 回答、出题、批改结果都要保留来源和执行日志。
9. 不写 mock 数据、不硬编码课程内容、不隐藏异常。

⸻

5. 模块拆分与开发内容

5.1 用户与课程管理模块

模块目标

提供平台基础身份、课程、考试范围和用户学习档案能力。

功能内容

1. 用户注册、登录、JWT 鉴权
2. 用户信息管理
3. 课程创建与查询
4. 章节管理
5. 知识点管理
6. 考试信息管理
7. 用户课程绑定
8. 用户学习档案初始化

核心表设计

users
roles
user_roles
courses
chapters
knowledge_points
knowledge_point_edges
exams
user_courses
study_profiles

API 示例

POST /api/auth/register
POST /api/auth/login
GET  /api/users/me
POST /api/courses
GET  /api/courses
GET  /api/courses/{courseId}
PUT  /api/courses/{courseId}
POST /api/courses/{courseId}/chapters
GET  /api/courses/{courseId}/chapters
POST /api/courses/{courseId}/knowledge-points
GET  /api/courses/{courseId}/knowledge-points
POST /api/courses/{courseId}/exam
GET  /api/courses/{courseId}/exam

⸻

5.2 资料上传与知识库构建模块

模块目标

把用户上传的课程资料转换为可检索、可问答、可出题的知识库内容。

功能内容

1. PDF / PPT / Markdown / Word / 图片上传
2. 原始文件存储到 MinIO
3. 文件元数据入 PostgreSQL
4. 创建文档解析任务
5. 文本解析
6. 表格解析
7. 图片抽取
8. OCR 识别
9. 图片 Caption 生成
10. 文档结构化切分
11. Embedding 生成
12. 写入 PostgreSQL Chunk 表
13. 调用 Python 检索服务建 FAISS 索引
14. 解析任务状态追踪

文档处理原则

不能只按固定字符长度切分文档。应优先按：

标题
章节
页码
段落
知识点
PPT 页
表格
公式
图片说明

进行结构感知切分。

PPT 可以以 slide 为基础 chunk。PDF 可以以章节、标题、页码、段落为基础 chunk。图片、公式、表格不能直接丢弃，应尽量转成可索引内容。

核心表设计

course_files
file_parse_tasks
document_chunks
document_images
document_tables
document_formulas
retrieval_index_sync_logs

FAISS 检索索引输入结构

{
  "chunk_id": "string",
  "user_id": "long",
  "course_id": "long",
  "file_id": "long",
  "chapter_id": "long",
  "knowledge_point_ids": ["long"],
  "content_type": "text | image | table | formula",
  "title": "string",
  "chapter_title": "string",
  "page_no": 12,
  "slide_no": 3,
  "content": "string",
  "ocr_text": "string",
  "caption": "string",
  "latex": "string",
  "image_url": "string",
  "embedding": [],
  "created_at": "datetime"
}

API 示例

POST /api/courses/{courseId}/files
GET  /api/courses/{courseId}/files
GET  /api/files/{fileId}
GET  /api/files/{fileId}/parse-task
POST /api/files/{fileId}/reparse
GET  /api/courses/{courseId}/chunks

⸻

5.3 多模态知识检索模块

模块目标

为 RAG 问答、知识点整理、出题、批改解释提供统一检索能力。

检索能力

1. 文本搜文本
2. 文本搜图片
3. 文本搜表格
4. 文本搜公式
5. 图片搜文本
6. 图片搜图片
7. 截图题目检索
8. 按课程、章节、文件、知识点过滤
9. 来源溯源

检索流程

用户问题 / 截图
→ Query 解析
→ 判断检索类型
→ PostgreSQL 关键词候选过滤
→ Python FAISS 向量召回
→ OCR / Caption 召回
→ 元数据过滤
→ Rerank
→ 返回 TopK 证据

技术实现

元数据过滤：PostgreSQL 按 user_id、course_id、file_id、chapter_id 过滤候选范围
向量检索：Python 检索服务使用 FAISS 建索引并执行 TopK 相似召回
检索服务职责：接收 chunk、调用 embedding、维护 FAISS 索引、查询相似 chunk、返回 chunk_id 列表
图片检索：OCR 文本 + Caption + 图片 Embedding
表格检索：Markdown Table + 表格摘要
公式检索：LaTeX + 公式解释文本
Rerank：bge-reranker / Jina Reranker / LLM rerank

API 示例

POST /api/retrieval/search
POST /api/retrieval/search-image
POST /api/retrieval/rag-context

⸻

5.4 知识点整理模块

模块目标

将课程资料整理成结构化、图文并茂、可复习的 Markdown 笔记。

功能内容

1. 按课程生成总复习笔记
2. 按章节生成知识点总结
3. 按知识点生成详细解释
4. 自动提取公式
5. 自动提取高频考点
6. 自动整理易混淆概念
7. 插入原始图片、表格、公式
8. 笔记版本管理
9. Markdown / PDF 导出

生成流程

用户选择课程 / 章节
→ 检索相关 chunk、图片、表格、公式
→ 组装上下文
→ 调用 LLM 生成结构化 JSON
→ 转换为 Markdown
→ 保存 note 和 note_version
→ 前端渲染

核心表设计

knowledge_notes
knowledge_note_versions
note_source_chunks

API 示例

POST /api/courses/{courseId}/notes/generate
GET  /api/courses/{courseId}/notes
GET  /api/notes/{noteId}
POST /api/notes/{noteId}/regenerate
GET  /api/notes/{noteId}/versions

⸻

5.5 知识图谱与思维导图模块

模块目标

将课程知识点之间的关系结构化，生成可视化复习路径。

功能内容

1. 知识点实体抽取
2. 关系抽取
3. 课程 → 章节 → 知识点层级构建
4. 依赖关系构建
5. 对比关系构建
6. Mermaid / Markmap 生成
7. 前端图谱展示
8. 薄弱点高亮
9. 推荐复习路径

关系类型

contains      包含
depends_on    依赖
similar_to    相似
confused_with 易混淆
applies_to    应用
derived_from  推导

核心表设计

knowledge_nodes
knowledge_edges
knowledge_graph_versions

API 示例

POST /api/courses/{courseId}/knowledge-graph/generate
GET  /api/courses/{courseId}/knowledge-graph
GET  /api/courses/{courseId}/mindmap

⸻

5.6 Agent 问答模块

模块目标

用户可以基于课程资料、错题、复习计划向 Agent 提问。

功能内容

1. 课程资料问答
2. 多轮追问
3. 来源引用
4. 图文问答
5. 错题解释
6. 薄弱点答疑
7. 复习计划答疑
8. 流式输出
9. 对话历史保存

RAG 问答流程

用户提问
→ 保存用户消息
→ Query 改写
→ 混合检索
→ Rerank
→ 构造 Prompt
→ 调用 Chat Model
→ SSE 流式返回
→ 保存回答和引用来源

回答约束

1. 优先基于用户课程资料回答。
2. 资料不足时明确说明。
3. 尽量返回文件名、页码、章节。
4. 面向期末复习场景，回答要简洁、可背诵、可考试。
5. 不要编造资料中不存在的内容。

核心表设计

chat_sessions
chat_messages
chat_message_sources
agent_execution_logs

API 示例

POST /api/agent/chat/sessions
GET  /api/agent/chat/sessions
GET  /api/agent/chat/sessions/{sessionId}
POST /api/agent/chat
POST /api/agent/chat/stream

⸻

5.7 智能出题模块

模块目标

基于课程资料、章节、知识点、薄弱点自动生成题目。

支持题型

1. 单选题
2. 多选题
3. 判断题
4. 填空题
5. 简答题
6. 计算题
7. 综合题

功能内容

1. 按课程出题
2. 按章节出题
3. 按知识点出题
4. 按题型出题
5. 按难度出题
6. 根据薄弱点强化出题
7. 根据错题生成变式题
8. 题目质检
9. 题目去重
10. 题库入库

出题流程

选择章节 / 知识点 / 题型 / 难度
→ 检索相关资料
→ 构造出题 Prompt
→ LLM 输出题目 JSON
→ JSON 格式校验
→ 题目质量校验
→ 相似题去重
→ 存入题库
→ 返回给用户

核心表设计

questions
question_options
question_knowledge_points
question_sources
question_quality_checks

API 示例

POST /api/questions/generate
GET  /api/questions
GET  /api/questions/{questionId}
POST /api/questions/{questionId}/regenerate
POST /api/questions/{questionId}/quality-check

⸻

5.8 在线作答与自动批改模块

模块目标

支持用户在线答题，并自动给出分数、解析、错因和改进建议。

功能内容

1. 创建练习记录
2. 提交答案
3. 客观题自动批改
4. 填空题相似度批改
5. 主观题 Rubric 批改
6. 计算题步骤分析
7. 扣分点分析
8. 自动生成改进建议
9. 错题自动流转
10. 更新知识点掌握度

批改策略

选择题 / 判断题：
标准答案精确匹配。
填空题：
标准答案 + 同义词 + Embedding 相似度。
简答题：
评分 Rubric + LLM 批改。
计算题：
最终结果校验 + 关键步骤识别 + LLM 解释。

核心表设计

practice_sessions
answer_records
grading_results
grading_logs

API 示例

POST /api/practice/sessions
GET  /api/practice/sessions/{sessionId}
POST /api/practice/sessions/{sessionId}/submit
GET  /api/answers/{answerId}/grading-result

⸻

5.9 错题本模块

模块目标

形成用户错题闭环，支持错题复习、错因分析和变式训练。

功能内容

1. 自动收录错题
2. 手动收藏错题
3. 按课程、章节、知识点、题型分类
4. 错因标签
5. 错题重做
6. 掌握状态更新
7. 下次复习时间计算
8. 根据错题生成变式题
9. 错题统计
10. 错题导出

错题状态流转

答错
→ 自动加入错题本
→ 标记未掌握
→ 推荐复习
→ 用户重做
→ 再次批改
→ 更新掌握状态
→ 生成变式题强化

核心表设计

wrong_questions
wrong_question_reviews
wrong_question_tags

API 示例

GET  /api/wrong-questions
POST /api/wrong-questions
GET  /api/wrong-questions/{id}
POST /api/wrong-questions/{id}/redo
POST /api/wrong-questions/{id}/generate-variant
PUT  /api/wrong-questions/{id}/mastery-status

⸻

5.10 学习画像与薄弱点建模模块

模块目标

根据用户学习行为、答题表现和错题情况，计算每个知识点的掌握度。

功能内容

1. 学习行为采集
2. 答题正确率统计
3. 答题耗时统计
4. 错因分布统计
5. 知识点掌握度计算
6. 薄弱点识别
7. 遗忘曲线建模
8. 复习优先级计算
9. 画像自然语言诊断

掌握度计算模型

初期可以使用规则模型：

掌握度 =
正确率 × 0.45
+ 最近表现 × 0.25
+ 复习完成度 × 0.15
+ 主观题得分率 × 0.15

薄弱优先级

薄弱优先级 =
知识点重要性 × 错误频率 × 遗忘程度 × 考试相关性

核心表设计

learning_events
user_knowledge_mastery
weakness_reports

API 示例

GET  /api/users/me/mastery
GET  /api/courses/{courseId}/weakness
POST /api/courses/{courseId}/weakness/analyze
GET  /api/courses/{courseId}/diagnosis-report

⸻

5.11 个性化复习规划模块

模块目标

根据考试时间、课程重点、薄弱点、错题和用户进度生成动态复习计划。

功能内容

1. 每日复习计划
2. 阶段复习计划
3. 考前冲刺计划
4. 错题重练计划
5. 薄弱点强化任务
6. 间隔重复安排
7. 动态调整计划
8. 复习任务打卡
9. Agent 解释计划原因

任务类型

review_note       阅读知识点笔记
practice          做练习题
wrong_review      错题重做
mock_exam         模拟考试
ask_agent         向 Agent 提问
mindmap_review    看思维导图

核心表设计

review_plans
review_tasks
review_task_records
study_checkins

API 示例

POST /api/review-plans/generate
GET  /api/review-plans/current
GET  /api/review-tasks/today
POST /api/review-tasks/{taskId}/complete
POST /api/review-plans/adjust

⸻

5.12 模拟考试与学习监督看板模块

模块目标

模拟真实考试，并通过数据看板展示学习状态。

模拟考试功能

1. 自动组卷
2. 限时考试
3. 自动交卷
4. 自动批改
5. 考后报告
6. 章节得分分析
7. 题型得分分析
8. 薄弱点诊断
9. 冲刺建议

学习监督功能

1. 每日打卡
2. 番茄钟
3. 任务提醒
4. 学习日报
5. 学习周报
6. 正确率趋势
7. 完成率趋势
8. 错题数量趋势
9. 掌握度趋势

核心表设计

mock_exams
mock_exam_papers
mock_exam_questions
mock_exam_records
study_statistics
study_reports

API 示例

POST /api/mock-exams/generate
POST /api/mock-exams/{examId}/start
POST /api/mock-exams/{examId}/submit
GET  /api/mock-exams/{examId}/report
GET  /api/dashboard/overview
GET  /api/dashboard/mastery-trend
GET  /api/dashboard/wrong-question-trend

⸻

6. 公共基础模块设计

6.1 自研 Agent 工作流模块

模块目标

统一管理所有 AI 任务的多步骤执行流程。

Agent 类型

DocumentParseAgent
OcrAgent
CaptionAgent
ChunkingAgent
EmbeddingAgent
IndexingAgent
RetrievalAgent
KnowledgeOrganizeAgent
KnowledgeGraphAgent
QuestionGenerationAgent
GradingAgent
DiagnosisAgent
WrongQuestionAgent
MasteryUpdateAgent
ReviewPlanAgent
QualityCheckAgent

工作流示例：资料入库

DocumentParseAgent
→ OcrAgent
→ CaptionAgent
→ ChunkingAgent
→ EmbeddingAgent
→ IndexingAgent
→ QualityCheckAgent

工作流示例：答题批改

AnswerSubmitAgent
→ GradingAgent
→ ErrorDiagnosisAgent
→ WrongQuestionAgent
→ MasteryUpdateAgent
→ ReviewPlanUpdateAgent

核心表设计

agent_workflows
agent_workflow_runs
agent_step_runs
agent_execution_logs

⸻

6.2 模型 API 网关模块

模块目标

统一封装 Chat、Embedding、多模态模型调用，避免业务模块直接依赖模型 API。

功能内容

1. Chat 模型调用
2. Embedding 模型调用
3. 多模态模型调用
4. 模型路由
5. API Key 管理
6. 限流
7. 重试
8. 调用日志
9. 成本统计
10. Prompt 模板管理

模型路由建议

知识点总结：高质量 Chat API
智能出题：高质量 Chat API
自动批改：稳定低温 Chat API
错因分析：低温 Chat API
Embedding：Embedding API
图片理解：多模态 API
OCR：OCR 服务或多模态 API

核心表设计

model_call_logs
prompt_templates
model_usage_statistics

⸻

6.3 内容质检模块

模块目标

避免 AI 生成内容出现格式错误、答案错误、幻觉和重复题。

功能内容

1. JSON 格式校验
2. 必填字段校验
3. 来源一致性校验
4. 答案一致性校验
5. 题目重复检测
6. 难度合理性校验
7. 幻觉检测
8. 用户反馈收集
9. 版本回滚

质检对象

知识点笔记
思维导图
题目
标准答案
解析
批改结果
错因分析
复习计划建议
Agent 回答

⸻

6.4 可观测性与运维模块

模块目标

保证系统可排查、可监控、可追踪。

监控内容

1. 接口 QPS
2. 接口耗时
3. 接口错误率
4. 模型调用耗时
5. 模型调用 token 消耗
6. RAG 召回数量
7. RAG 召回分数
8. Agent step 执行状态
9. 文档解析任务成功率
10. 出题、批改、计划生成失败率

技术实现

日志：Logback
指标：Micrometer
监控：Prometheus + Grafana
链路追踪：OpenTelemetry
错误上报：Sentry，可选
部署：Docker Compose
网关：Nginx
配置：Spring Profiles

⸻

7. 数据库设计总览

7.1 用户与课程域

users
roles
user_roles
courses
chapters
knowledge_points
knowledge_point_edges
exams
user_courses
study_profiles

7.2 文件与知识库域

course_files
file_parse_tasks
document_chunks
document_images
document_tables
document_formulas
retrieval_index_sync_logs

7.3 笔记与图谱域

knowledge_notes
knowledge_note_versions
note_source_chunks
knowledge_nodes
knowledge_edges
knowledge_graph_versions

7.4 问答与 Agent 域

chat_sessions
chat_messages
chat_message_sources
agent_workflows
agent_workflow_runs
agent_step_runs
agent_execution_logs

7.5 题目与作答域

questions
question_options
question_knowledge_points
question_sources
practice_sessions
answer_records
grading_results
grading_logs

7.6 错题与画像域

wrong_questions
wrong_question_reviews
wrong_question_tags
learning_events
user_knowledge_mastery
weakness_reports

7.7 复习计划与模拟考试域

review_plans
review_tasks
review_task_records
study_checkins
mock_exams
mock_exam_papers
mock_exam_questions
mock_exam_records
study_statistics
study_reports

7.8 模型与质检域

model_call_logs
prompt_templates
model_usage_statistics
question_quality_checks
content_feedbacks

⸻

8. API 设计规范

8.1 RESTful 风格

统一使用：

GET     查询
POST    创建 / 执行动作
PUT     全量更新
PATCH   局部更新
DELETE  删除

8.2 统一返回结构

{
  "code": 0,
  "message": "success",
  "data": {},
  "traceId": "string"
}

8.3 分页结构

{
  "items": [],
  "page": 1,
  "pageSize": 20,
  "total": 100
}

8.4 异步任务结构

文档解析、批量出题、笔记生成、图谱生成、模拟考报告等任务建议使用异步任务。

{
  "taskId": "string",
  "status": "pending | running | success | failed",
  "progress": 60,
  "errorMessage": ""
}

⸻

9. AI / Agent / RAG 实现方案

9.1 RAG 实现方式

核心流程

Query 输入
→ Query 改写
→ 课程范围过滤
→ PostgreSQL 关键词候选过滤
→ FAISS 向量语义召回
→ OCR / Caption 内容召回
→ Rerank
→ Prompt 组装
→ LLM 生成答案
→ 返回答案和来源

Prompt 输入内容

用户问题
课程信息
考试场景
检索到的资料片段
图片描述
表格内容
公式内容
回答风格要求
引用来源要求

RAG 重点

1. 必须支持 course_id 过滤，避免不同课程资料串库。
2. 必须支持 user_id 过滤，避免不同用户资料泄露。
3. 返回结果必须包含 source_chunks。
4. Agent 回答必须保存检索证据。
5. 资料不足时明确说明，不强行编造。

⸻

9.2 Agent 编排实现方式

建议自研轻量 Agent Workflow，而不是引入 LangChain / LangGraph。

核心接口设计

public interface AgentStep<I, O> {
    O execute(I input, AgentContext context);
}
public class AgentContext {
    private Long userId;
    private Long courseId;
    private String workflowRunId;
    private Map<String, Object> state;
}

工作流执行模型

WorkflowDefinition
→ StepDefinition
→ WorkflowRun
→ StepRun
→ ExecutionLog

典型工作流

资料解析工作流
出题工作流
批改工作流
错题分析工作流
复习计划生成工作流
Agent 问答工作流

⸻

9.3 出题 Agent

输入：
课程 ID、章节 ID、知识点 ID、题型、难度、数量
步骤：
1. 检索相关知识片段
2. 组装出题 Prompt
3. 生成题目 JSON
4. 校验 JSON
5. 质检答案和解析
6. 相似题去重
7. 存入题库

⸻

9.4 批改 Agent

输入：
question_id、user_answer
步骤：
1. 读取标准答案和 rubric
2. 判断题型
3. 客观题规则批改
4. 主观题 LLM 批改
5. 生成扣分点
6. 生成错因分析
7. 写入 grading_result
8. 错题流转
9. 更新掌握度

⸻

9.5 复习规划 Agent

输入：
user_id、course_id、exam_date
步骤：
1. 读取考试时间
2. 读取考试范围
3. 读取知识点重要性
4. 读取用户掌握度
5. 读取错题记录
6. 计算复习优先级
7. 生成每日任务
8. 调用 LLM 生成解释
9. 写入 review_plan 和 review_task

⸻

10. 开发阶段规划

第一阶段：项目基础架构搭建

目标

完成后端工程基础结构和核心基础设施，保证后续模块可以稳定开发。

开发内容

1. Spring Boot 3 项目初始化
2. PostgreSQL 接入
3. Redis 接入
4. Spring Security + JWT
5. 统一返回结构
6. 全局异常处理
7. 参数校验
8. Swagger / OpenAPI
9. Docker Compose
10. 基础日志配置

交付物

1. 可启动的后端服务
2. 用户注册登录接口
3. 统一 API 规范
4. 数据库迁移脚本
5. Docker Compose 启动环境

⸻

第二阶段：用户、课程、考试基础模块

目标

建立平台业务数据基础。

开发内容

1. 用户模块
2. 课程模块
3. 章节模块
4. 知识点模块
5. 考试信息模块
6. 用户课程绑定
7. 学习档案初始化

交付物

1. 用户可以创建课程
2. 用户可以维护章节和知识点
3. 用户可以设置考试时间和考试范围
4. 系统可以初始化用户学习档案

⸻

第三阶段：资料上传与文档解析

目标

打通资料上传、存储、解析和任务状态管理。

开发内容

1. 文件上传接口
2. MinIO 文件存储
3. 文件元数据表
4. 文档解析任务表
5. PDF / PPT / Markdown / Word 文本解析
6. 表格解析
7. 图片抽取
8. OCR 接入
9. 图片 Caption 接入
10. 解析任务状态追踪

交付物

1. 用户可以上传课程资料
2. 系统可以异步解析资料
3. 前端可以查看解析进度
4. 解析结果可以入库

⸻

第四阶段：知识库索引与检索

目标

构建 PostgreSQL + FAISS 知识库检索能力。

开发内容

1. 文档 Chunk 设计
2. 文档 Chunk 入 PostgreSQL
3. Embedding API 接入
4. 轻量 Python 检索服务搭建
5. FAISS 索引结构设计
6. Chunk 推送到检索服务建索引
7. 查询接口调用检索服务
8. PostgreSQL 元数据过滤
9. Rerank
10. 来源引用

交付物

1. 课程资料可以被检索
2. 支持按 course_id、user_id、file_id 过滤
3. 支持 TopK 召回
4. 返回来源文件、页码、章节、chunk

⸻

第五阶段：Agent 问答模块

目标

完成基于课程知识库的 RAG 问答。

开发内容

1. Chat Session
2. Chat Message
3. RAG Context 构造
4. Prompt 模板
5. Spring AI ChatClient 接入
6. SSE 流式输出
7. 对话历史保存
8. 引用来源保存

交付物

1. 用户可以围绕课程资料提问
2. Agent 可以基于资料回答
3. 回答可以返回引用来源
4. 支持多轮追问

⸻

第六阶段：知识点整理与思维导图

目标

把资料转换成结构化复习内容。

开发内容

1. 章节知识点总结
2. Markdown 笔记生成
3. 公式整理
4. 表格整理
5. 高频考点提取
6. 易混淆知识点对比
7. 知识点实体抽取
8. 知识点关系抽取
9. Mermaid / Markmap 生成
10. 笔记版本管理

交付物

1. 用户可以生成章节复习笔记
2. 用户可以查看知识图谱或思维导图
3. 笔记支持来源追踪
4. 笔记可以重新生成和版本回滚

⸻

第七阶段：智能出题模块

目标

完成基于资料和知识点的题目生成。

开发内容

1. 题目数据模型
2. 题型结构设计
3. 按章节出题
4. 按知识点出题
5. 按难度出题
6. 标准答案生成
7. 解析生成
8. Rubric 生成
9. 题目质检
10. 相似题去重

交付物

1. 用户可以选择章节、知识点、题型、难度生成题目
2. 题目可以结构化入库
3. 题目包含答案、解析、来源、知识点
4. 生成内容经过基础质检

⸻

第八阶段：在线作答与自动批改

目标

完成练习、提交、批改、错因分析链路。

开发内容

1. 练习 Session
2. 答案提交
3. 客观题批改
4. 填空题相似度批改
5. 主观题 LLM 批改
6. 扣分点分析
7. 改进建议
8. 批改日志
9. 错题自动收录
10. 掌握度更新事件

交付物

1. 用户可以在线答题
2. 系统可以自动评分
3. 系统可以解释为什么错
4. 错题可以自动进入错题本
5. 用户画像可以被更新

⸻

第九阶段：错题本与薄弱点分析

目标

形成用户个性化学习画像。

开发内容

1. 错题本 CRUD
2. 错题分类
3. 错因标签
4. 错题重做
5. 变式题生成
6. 知识点掌握度计算
7. 薄弱点识别
8. 学习趋势分析
9. 诊断报告生成

交付物

1. 用户可以查看错题本
2. 用户可以重做错题
3. 系统可以识别薄弱知识点
4. 系统可以生成学习诊断报告

⸻

第十阶段：个性化复习计划

目标

基于考试时间、薄弱点和错题生成复习任务。

开发内容

1. 复习计划表
2. 复习任务表
3. 复习优先级算法
4. 每日任务生成
5. 错题复习计划
6. 薄弱点强化计划
7. 动态调整计划
8. 任务完成记录
9. Agent 解释复习安排

交付物

1. 用户可以生成每日复习计划
2. 系统可以根据薄弱点调整任务
3. 用户可以完成打卡
4. Agent 可以解释为什么这样安排

⸻

第十一阶段：模拟考试与学习看板

目标

完成考试模拟和学习监督能力。

开发内容

1. 自动组卷
2. 限时考试
3. 自动交卷
4. 模拟考批改
5. 考后报告
6. 学习看板
7. 正确率趋势
8. 错题趋势
9. 掌握度趋势
10. 学习日报 / 周报

交付物

1. 用户可以参加模拟考试
2. 系统可以生成考后报告
3. 用户可以查看学习数据看板
4. 系统可以给出冲刺建议

⸻

第十二阶段：工程质量、部署与优化

目标

提升系统稳定性、可维护性和生产可用性。

开发内容

1. 单元测试
2. 集成测试
3. 接口测试
4. RAG 检索评测
5. 出题质量评测
6. 批改一致性评测
7. 模型调用限流
8. 成本统计
9. Prometheus + Grafana
10. OpenTelemetry 链路追踪
11. Docker Compose 完善
12. Kubernetes 迁移预留

交付物

1. 稳定部署版本
2. 监控面板
3. 核心链路日志
4. 测试报告
5. 技术文档

⸻

11. 技术难点与风险点

11.1 文档解析难点

风险

1. PDF 结构复杂，标题、段落、表格容易错乱。
2. PPT 图片、流程图、公式难以直接抽取语义。
3. 扫描件需要 OCR，识别质量不稳定。
4. 只按字符数切分会导致语义断裂。

解决方案

1. 使用结构感知 Chunker。
2. 保留页码、标题、章节、段落元数据。
3. 图片使用 OCR + Caption 双通道处理。
4. 表格转 Markdown Table。
5. 公式保存 LaTeX 和自然语言解释。
6. 解析失败必须暴露错误，不做静默兜底。

⸻

11.2 RAG 检索质量风险

风险

1. 用户问题召回不到正确资料。
2. PostgreSQL 关键词过滤对语义问题不敏感。
3. 向量检索对专业术语不稳定。
4. 多课程、多用户数据可能串库。
5. 模型可能基于错误上下文回答。

解决方案

1. 使用 PostgreSQL 元数据过滤 + FAISS 向量召回 + Rerank。
2. 强制 user_id、course_id 元数据过滤。
3. 检索服务仅返回 chunk_id，正文与元数据统一由主服务回表获取。
4. 回答必须带 source_chunks。
5. 对无资料支撑的问题要求模型明确说明。
6. 记录 RAG 检索日志，方便调试召回效果。

⸻

11.3 AI 出题质量风险

风险

1. 题目不符合课程资料。
2. 标准答案不唯一。
3. 解析和答案不一致。
4. 题目重复。
5. 难度不符合用户选择。

解决方案

1. 出题必须基于检索到的 source_chunks。
2. 题目 JSON 必须经过字段校验。
3. 使用 QualityCheckAgent 检查题目、答案、解析一致性。
4. 使用 embedding 相似度做重复题检测。
5. 保存题目来源，方便回溯。

⸻

11.4 主观题批改风险

风险

1. LLM 批改不稳定。
2. 同一答案多次评分不一致。
3. 扣分理由不清晰。
4. 用户不信任批改结果。

解决方案

1. 每道主观题生成 rubric。
2. 批改 Prompt 固定评分维度。
3. 模型温度设低。
4. 保存批改日志。
5. 返回扣分点、得分点、改进建议。
6. 后期可支持用户申诉和人工修正。

⸻

11.5 学习画像准确性风险

风险

1. 初期数据少，掌握度不准确。
2. 用户练习量不足时画像偏差大。
3. 不同题型对掌握度贡献不同。

解决方案

1. 初期使用规则模型。
2. 掌握度计算显示置信度。
3. 区分题型、难度、知识点权重。
4. 随着答题数据增加动态修正。
5. 保留学习事件日志，方便后续升级模型。

⸻

11.6 成本与性能风险

风险

1. 文档解析、Embedding、出题、批改都会消耗大量模型调用。
2. 大文件解析耗时长。
3. 多用户并发会导致模型 API 限流。
4. RAG 检索和 Rerank 增加响应延迟。

解决方案

1. 文档解析和出题异步化。
2. Embedding 结果缓存。
3. 模型调用统一走 Model Gateway。
4. Redis 限流和队列控制。
5. 长任务提供任务状态查询。
6. 记录 token 和成本。
7. 常用知识点笔记和题目复用缓存。

⸻

12. 推荐优先级

虽然项目不是最小 MVP，但开发仍然要有合理顺序。推荐优先级如下：

P0：基础架构、用户、课程、资料上传、知识库构建
P1：RAG 检索、Agent 问答、知识点笔记
P2：智能出题、在线作答、自动批改
P3：错题本、薄弱点分析、复习计划
P4：模拟考试、学习看板、监督提醒
P5：工程优化、评测系统、Kubernetes、复杂图谱增强

第一轮开发必须优先打通：

课程资料上传
→ 文档解析
→ 知识库索引
→ RAG 问答
→ 知识点笔记生成

因为这是后续出题、批改、错题分析、复习规划的基础。

第二轮重点打通：

智能出题
→ 在线作答
→ 自动批改
→ 错题收录
→ 掌握度更新

第三轮再完善：

薄弱点分析
→ 个性化复习计划
→ 模拟考试
→ 学习看板

⸻

13. 最终交付目标

项目最终应交付一个完整的智能复习平台，具备以下能力：

1. 用户可以创建课程并上传复习资料。
2. 系统可以解析 PDF、PPT、Markdown、图片等资料。
3. 系统可以构建支持多模态检索的课程知识库。
4. 用户可以基于课程资料向 Agent 提问。
5. 系统可以自动生成知识点笔记、思维导图和知识图谱。
6. 系统可以根据知识点生成练习题。
7. 用户可以在线作答，系统可以自动批改。
8. 错题可以自动进入错题本。
9. 系统可以分析用户薄弱知识点。
10. 系统可以生成个性化复习计划。
11. 用户可以参加模拟考试。
12. 系统可以通过看板展示学习进度和复习效果。
13. 所有 AI 生成结果都有来源、日志和质检机制。
14. 后端架构清晰，模块边界明确，可持续扩展。
