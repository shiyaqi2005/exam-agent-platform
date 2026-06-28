AGENTS.md

Project Overview

This project is an AI-powered final exam review Agent platform.

The goal is to build a complete intelligent study and review system, not a minimal MVP. The system should be developed module by module with a clear architecture, well-defined boundaries, extensible data models, and maintainable backend design.

The platform should eventually support course knowledge bases, structured knowledge summaries, knowledge graphs or mind maps, automatic question generation, online answer evaluation, wrong question tracking, weakness analysis, personalized review planning, study supervision, and an intelligent Q&A Agent.

Do not optimize for a quick demo at the cost of long-term maintainability.

⸻

Core Development Principle

This project does not require building the smallest possible MVP first.

Development should not focus on temporarily stitching together one minimal runnable feature. Instead, the system should be built gradually based on a complete module design.

The priority order is:

1. Define module boundaries and system layers.
2. Design core data models and API structures.
3. Implement core capabilities module by module.
4. Improve details, user experience, testing, deployment, and engineering quality.

Do not write temporary code, hardcoded logic, fake implementations, mock data, or hidden error-handling logic just to make the system appear runnable.

⸻

Tech Stack

The current technical stack is fixed as follows unless explicitly changed by the user:

* Backend: Spring Boot + Spring AI
* Language: Java
* Database: PostgreSQL
* Cache: Redis
* Knowledge Search: Elasticsearch / OpenSearch
* LLM: External model API
* Agent Orchestration: Self-developed orchestration inside the backend project
* API Style: RESTful API
* Document Processing: PDF / PPT / Markdown / Image OCR / multimodal document parsing
* Deployment: Docker first; Kubernetes can be considered later

Do not replace the selected stack with the following unless explicitly requested:

* LangChain
* LangGraph
* Milvus
* MongoDB
* Python FastAPI backend
* Node.js backend
* Any unapproved major framework

⸻

System Modules

The system should be developed gradually according to the following modules.

1. User Module

Responsible for user information, authentication, and user study profile binding.

Main features:

* User registration and login
* Basic user information
* User-course binding
* User learning profile
* User review progress tracking

⸻

2. Course Module

Responsible for courses, chapters, and knowledge point structures.

Main features:

* Course management
* Chapter management
* Knowledge point management
* Hierarchical knowledge point structure
* Dependency relationships between knowledge points

⸻

3. Knowledge Base Module

Responsible for document upload, parsing, chunking, indexing, retrieval, and source citation.

Main features:

* PDF / PPT / Markdown document upload
* Text extraction
* Image OCR
* Chart, flowchart, and architecture diagram description generation
* Table extraction and structuring
* Chunk splitting
* Metadata storage
* Elasticsearch / OpenSearch indexing
* Knowledge base retrieval
* Source citation for retrieved content

Document chunking principles:

* Do not split documents only by fixed character length.
* Prefer splitting by headings, pages, paragraphs, knowledge points, and semantic structure.
* PPT files can use slides as the basic chunk unit.
* PDF files can use chapters, headings, and paragraphs as the basic chunk unit.
* Tables, formulas, image captions, and figure descriptions should be preserved when possible.
* Important images should be stored with their original image path, and their descriptions should be indexed into the knowledge base.

⸻

4. Knowledge Organization Module

Responsible for converting course content into structured study materials.

Main features:

* Markdown-style knowledge summaries
* Illustrated knowledge notes
* Knowledge graphs
* Mind maps
* Chapter summaries
* High-frequency exam point extraction
* Comparison of easily confused concepts

⸻

5. Question Generation Module

Responsible for automatically generating questions based on course content and knowledge points.

Main features:

* Single-choice question generation
* Multiple-choice question generation
* True-or-false question generation
* Fill-in-the-blank question generation
* Short-answer question generation
* Comprehensive question generation
* Question generation by knowledge point
* Question generation by difficulty
* Reinforcement question generation based on weak points

Generated questions must preserve:

* Question content
* Standard answer
* Explanation
* Related knowledge points
* Difficulty level
* Source document or source chunk
* Question type

⸻

6. Answer Evaluation Module

Responsible for automatic grading and feedback.

Main features:

* Automatic grading for objective questions
* LLM-based grading for subjective questions
* Answer similarity evaluation
* Score explanation
* Error reason analysis
* Improvement suggestions
* Related knowledge point analysis

Do not simply return “correct” or “incorrect”. The evaluation result should be explainable whenever possible.

⸻

7. Wrong Question Module

Responsible for wrong question tracking, error analysis, and review loops.

Main features:

* Save wrong questions
* Categorize wrong questions
* Analyze error reasons
* Associate wrong questions with knowledge points
* Redo wrong questions
* Track mastery status
* Generate wrong question review plans
* Analyze wrong question statistics

⸻

8. Weakness Analysis Module

Responsible for analyzing user weaknesses based on answer records.

Main features:

* Knowledge point mastery calculation
* Wrong question frequency statistics
* Weak question type analysis
* Weak difficulty level analysis
* Recent learning performance trend analysis
* Personalized reinforcement suggestions
* Recommendation of next review priorities

⸻

9. Review Planning Module

Responsible for generating review plans and supervising study progress.

Main features:

* Daily review tasks
* Stage-based review plans
* Pre-exam sprint plans
* Task completion status
* Study reminders
* Review check-ins
* Review progress visualization
* Dynamic adjustment based on weak points

⸻

10. Agent Q&A Module

Responsible for intelligent Q&A with the user.

Main features:

* Course knowledge base Q&A
* Wrong question Q&A
* Weakness-based Q&A
* Review plan Q&A
* Source citation support
* Multi-turn conversation support
* Tool calling support
* Agent orchestration support

Agent orchestration should be implemented inside the project first. Do not introduce external Agent frameworks by default.

⸻

Backend Architecture Rules

The backend should maintain clear layering.

Recommended structure:

controller
service
repository
domain/entity
dto
vo
config
common
agent
rag
knowledge
question
evaluation
review

Basic rules:

* Controllers should only handle request entry, parameter validation, and response wrapping.
* Services should handle business logic.
* Repositories should handle database access.
* DTOs should be used for request parameters.
* VOs should be used for response objects.
* Entities should map to database tables.
* AI calling logic must not be placed inside controllers.
* RAG retrieval logic should not be mixed with ordinary business logic.
* Agent orchestration logic should be isolated into its own module.
* Prompt templates should be centrally managed.
* Errors must be exposed clearly. Do not silently swallow exceptions.

⸻

API Design Rules

APIs should follow RESTful design principles.

Requirements:

* API paths should clearly express resource meanings.
* Request and response structures should remain stable.
* Do not return vague or ambiguous fields.
* Do not use temporary field names.
* Do not damage backend data structures just to satisfy temporary frontend needs.
* API errors must return clear error messages.
* Core APIs should leave room for future extension.

Example API paths:

POST /api/courses
GET /api/courses/{courseId}
POST /api/knowledge/documents
POST /api/questions/generate
POST /api/answers/evaluate
GET /api/users/{userId}/weaknesses
POST /api/review-plans
POST /api/agent/chat

⸻

Database Rules

The database is PostgreSQL.

Requirements:

* Table structures should be designed around complete business modules.
* Do not create messy fields just for temporary demos.
* Do not use one large table to store all business data.
* Important business fields must have clear meanings.
* Relationships between tables should be clear.
* Core tables should include created_at and updated_at.
* Core business tables should consider status fields.
* Do not bypass repositories and directly concatenate SQL in business logic.
* Database changes should be managed through migrations.

Core table directions:

* users
* courses
* chapters
* knowledge_points
* documents
* document_chunks
* questions
* question_options
* answer_records
* wrong_questions
* weakness_records
* review_plans
* review_tasks
* agent_sessions
* agent_messages

⸻

Cache Rules

Redis is used as the cache system.

Redis may be used for:

* Hot knowledge point cache
* Frequent retrieval result cache
* User session state
* Short-term Agent conversation context
* Task status cache
* Temporary evaluation result cache

Requirements:

* Do not use Redis as the primary database.
* Cache key names must be clear.
* Cached data must have expiration strategies.
* Cache failures must not be silently ignored.
* If Redis is unavailable, expose the error instead of pretending the operation succeeded.

⸻

Knowledge Base and RAG Rules

Knowledge retrieval uses Elasticsearch / OpenSearch.

Requirements:

* Document parsing, chunk splitting, index construction, retrieval, reranking, and prompt construction should be layered separately.
* Every chunk must preserve metadata.
* Metadata should include at least file_name, page, section, source_type, and chunk_id.
* Retrieved results should support source citation whenever possible.
* Do not store only plain text while losing page numbers, headings, image descriptions, and other context.
* Do not directly discard informative images from PPT or PDF files.
* Important images require OCR, image description, or structured extraction.
* Tables should be converted into Markdown or structured JSON when possible.
* Flowcharts and architecture diagrams should be converted into textual descriptions before being indexed.

⸻

AI and LLM Rules

Models are called through external APIs.

Requirements:

* Do not hardcode API keys in the codebase.
* API keys must be injected through environment variables or configuration files.
* Prompt templates should be centrally managed.
* Model calling parameters should be configurable.
* Model responses must be structurally validated.
* Do not assume the model will always return valid JSON.
* If the model output format is invalid, expose the error directly.
* Do not write fake default answers.
* Do not return false success when model calls fail.

⸻

No Fallback Strategy Rule

This project explicitly requires: do not implement fallback strategies.

Do not write the following types of logic:

* Returning default answers after model call failures
* Returning an empty list after database query failures to pretend success
* Silently skipping Redis failures
* Returning generic answers after knowledge retrieval failures
* Returning empty documents after document parsing failures
* Automatically constructing fake data after JSON parsing failures
* Swallowing API exceptions
* Faking successful status after external service failures
* Returning mock data for unimplemented features
* Using arbitrary default values when critical fields are missing

Correct behavior:

* Problems should be exposed directly.
* Exceptions should be thrown clearly.
* Error messages should be explicit.
* Logs should record the real failure reason.
* APIs should return clear error codes and error messages.
* Do not hide unfinished capabilities.

At the current stage, this project values discovering real problems more than creating the illusion of a runnable system.

⸻

Error Handling Rules

Error handling should follow the fail-fast principle.

Requirements:

* Return errors immediately when request parameters are invalid.
* Expose errors immediately when external services are unavailable.
* Fail application startup when required configuration is missing.
* Do not continue running when required dependencies are missing.
* Do not automatically repair inconsistent data.
* Do not guess when model output does not match the expected format.
* Do not generate empty chunks when document parsing fails.
* Do not enter the generation stage when retrieval fails.

Error messages should include:

* Error type
* Error reason
* Module where the error occurred
* Related request information
* Log information useful for debugging

⸻

Logging Rules

Logs should expose problems, not hide them.

Requirements:

* Core workflows must record key logs.
* External API call failures must be logged.
* Document parsing failures must be logged.
* Knowledge base indexing failures must be logged.
* Agent tool calling failures must be logged.
* Answer evaluation failures must be logged.
* Do not print only “error” without explaining the cause.
* Do not log API keys, passwords, tokens, or other sensitive information.

⸻

Testing Rules

Core modules should include corresponding tests.

Testing focus:

* Service-layer business logic
* Repository data access
* Document chunking logic
* Knowledge retrieval logic
* Question generation result structure
* Answer evaluation result structure
* Wrong question recording logic
* Weakness calculation logic
* Agent tool calling flow

If tests fail, do not modify tests to hide the problem. Fix the actual business logic first.

⸻

Development Order

Build the complete system framework gradually by module.

Recommended order:

1. Project base structure
2. User module
3. Course and chapter module
4. Knowledge point module
5. Document upload and parsing module
6. Knowledge chunk and indexing module
7. Retrieval and RAG module
8. Question generation module
9. Answer evaluation module
10. Wrong question module
11. Weakness analysis module
12. Review planning module
13. Agent Q&A module
14. Logging, testing, deployment, and monitoring improvements

Each stage should keep module boundaries clear. Do not put all logic into a temporary endpoint.

⸻

Do Not

Do not do the following:

* Do not build only a minimal MVP.
* Do not write temporary code just for demonstration.
* Do not use mock data to pretend a feature is complete.
* Do not write fallback logic that hides real errors.
* Do not change the technical stack without approval.
* Do not put all features into one controller.
* Do not scatter AI calling logic across business classes.
* Do not hardcode prompts deep inside business logic.
* Do not commit API keys into the codebase.
* Do not swallow exceptions.
* Do not return fake success responses.
* Do not ignore images, tables, formulas, and charts in documents.
* Do not damage module design for short-term speed.

⸻

Before Finishing a Task

Before finishing any development task, check:

* Whether the implementation follows the selected technical stack
* Whether the implementation follows the module design
* Whether the existing architecture is preserved
* Whether an unapproved framework was introduced
* Whether mock or fake implementation exists
* Whether fallback logic is hiding real errors
* Whether real errors are exposed clearly
* Whether logs are clear
* Whether necessary tests are included
* Whether related documentation has been updated
* Whether secrets and sensitive information are protected

⸻

Agent Behavior Rules

When an AI coding agent works on this project, it must follow these rules:

* Understand the project structure before modifying code.
* Confirm module boundaries before adding new files.
* Prioritize completing the system framework over stacking temporary features.
* Explain the plan before making changes.
* Explain changed files and reasons after making changes.
* Expose missing configuration, dependency errors, API failures, and model failures directly.
* Do not write fake data just to make the flow work.
* Do not add meaningless fallback logic just to avoid errors.
* Do not over-abstract, but also do not hardcode everything.
* Keep the code structure suitable for future expansion.

⸻

Final Goal

The final goal of this project is to gradually build a complete, modular, extensible, and maintainable final exam review Agent platform.

During development, exposing real problems and establishing the correct architecture are more important than producing a short-term demo.

The system may be incomplete at certain stages, but it must not use fallback logic, fake data, or fake implementations to hide incompleteness.