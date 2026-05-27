# Database Design — NTG JVM Agent

## 1. Tổng quan kiến trúc dữ liệu

Ứng dụng là nền tảng quản lý AI Agent, cho phép người dùng tạo các Agent AI, nạp tài liệu để Agent học (RAG), và trò chuyện với Agent qua giao diện chat.

Schema database: `mcp_project`

---

## 2. Sơ đồ quan hệ các bảng (ERD)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          IDENTITY LAYER                                 │
│                                                                         │
│  user_info (BIGSERIAL) ◄──── user_role ────► roles                     │
│                │         └── role_permission ──► permissions             │
│                └── user_permission ────────────► permissions            │
└─────────────────────────────────────────────────────────────────────────┘
          │ (created_by / user reference via String UUID)
          ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                          AGENT LAYER                                    │
│                                                                         │
│  agent ◄──────────────────── agent_tool ──────────────► tool            │
│    │                                                                    │
│    └──► agent_knowledge                                                 │
│              │                                                          │
│              ├──► knowledge_chunk  ◄── embedding_job                   │
│              └──► ingestion_job                                         │
└─────────────────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                          CHAT LAYER                                     │
│                                                                         │
│  conversation ──► chat_message ──► chat_message_media                  │
│       │                                                                 │
│       └──► conversation_share                                           │
└─────────────────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                       TOKEN USAGE LAYER                                 │
│                                                                         │
│  token_usage_log ────────────────────────────────────────────────────  │
│       │  (agent_id → agent, user_id → string ref)                      │
│       ▼                                                                 │
│  token_usage_daily  (pre-aggregated)                                    │
│  user_token_quota   (daily limit per user)                              │
│  usage_aggregation_state (singleton: tracks last aggregate date)        │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                       SYSTEM LAYER                                      │
│  system_setting  (singleton: global config)                             │
│  embedding_tier_config  (rate limit tiers: free/paid/enterprise)        │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Chi tiết quan hệ từng nhóm bảng

### 3.1 Identity Layer — Quản lý người dùng & phân quyền

```
user_info (1) ──── (N) user_role (N) ──── (1) roles
                                                │
                                           (N) role_permission (N)
                                                │
user_info (1) ──── (N) user_permission (N) ─── (1) permissions
```

| Bảng | Vai trò |
|------|---------|
| `user_info` | Tài khoản người dùng. PK = BIGSERIAL (Long). Soft delete qua `is_deleted`. |
| `roles` | Nhóm quyền (ADMIN, USER, ...) |
| `permissions` | Quyền chi tiết (READ_AGENT, WRITE_AGENT, ...) |
| `user_role` | User thuộc role nào (N-N junction) |
| `role_permission` | Role có permission nào (N-N junction) |
| `user_permission` | Permission trực tiếp của user (bypass role) |

**Lưu ý quan trọng:** Từ bảng này trở đi, `user_id` được lưu dạng `VARCHAR(36)` UUID string — không phải BIGINT. Đây là thiết kế intentional: Identity layer dùng Long ID cho auth performance, còn domain layer dùng UUID theo chuẩn BA.

---

### 3.2 Agent Layer — Quản lý AI Agent

#### Bảng `agent`
Đây là **trung tâm của toàn bộ hệ thống**. Mỗi Agent đại diện cho một LLM được cấu hình.

```
agent
 ├── id (UUID, PK)
 ├── name (UNIQUE khi deleted_at IS NULL)
 ├── provider (OPENAI | AZURE_OPENAI | OLLAMA | BEDROCK | ANTHROPIC)
 ├── base_url + api_key + model  → dùng để gọi LLM API
 ├── temperature/max_tokens/top_p/... → tham số điều chỉnh output
 ├── settings (JSONB) → config đặc thù theo provider (vd: Azure location)
 └── deleted_at (soft delete)
```

#### Bảng `tool` + `agent_tool` — Gán công cụ cho Agent

```
agent (1) ──── (N) agent_tool (N) ──── (1) tool
```

- `tool`: Định nghĩa một MCP Tool (external function Agent có thể gọi). Ví dụ: tool tra cứu thời tiết, tìm kiếm database, ...
- `agent_tool`: Junction table. Mỗi row = một Agent được phép dùng một Tool cụ thể.
  - `config` (JSONB): override config riêng cho cặp Agent-Tool này (ví dụ: API key riêng)

**Use case:** Agent "Assistant" có thể dùng Tool "weather_lookup" và "database_query", trong khi Agent "Sales Bot" chỉ dùng "product_search".

#### Bảng `agent_knowledge` — Tài liệu/Knowledge của Agent

```
agent (1) ──── (N) agent_knowledge (1) ──── (N) knowledge_chunk
                        │                           │
                        └── ingestion_job           └── embedding_job
```

- `agent_knowledge`: Một nguồn tài liệu được nạp vào Agent (file PDF, URL, text inline, ...)
  - `source_type`: FILE | WEB_URL | SITEMAP | INLINE | DATABASE | API
  - `status`: Theo dõi tiến trình xử lý (PENDING → INGESTING → EMBEDDING_PENDING → READY)
  - `checksum_sha256`: Chặn upload file trùng lặp
- `knowledge_chunk`: Tài liệu gốc được chia nhỏ thành các đoạn (chunk). Mỗi chunk ~200-800 tokens tùy profile.
- `ingestion_job`: Theo dõi job đọc & chia nhỏ tài liệu (chunking)
- `embedding_job`: Theo dõi job vector hóa từng chunk qua Embedding API

---

### 3.3 Chat Layer — Hội thoại người dùng

```
user_info (referenced by created_by string)
    │
    ▼
conversation (1) ──── (N) chat_message (1) ──── (N) chat_message_media
     │
     └── conversation_share
```

#### Bảng `conversation`
Một phiên trò chuyện giữa user và Agent.
- `title`: Tiêu đề tự động tạo từ tin nhắn đầu tiên
- `is_active`: false = đã ẩn nhưng không xóa
- `created_by` (VARCHAR UUID): ID của user tạo conversation

#### Bảng `chat_message`
Từng tin nhắn trong conversation.
- `type`: QUESTION (user gửi) | ANSWER (AI trả lời)
- `reaction`: LIKE | DISLIKE | NONE — user đánh giá câu trả lời AI
- **Business rule:** Chỉ ANSWER messages mới có thể reaction

#### Bảng `chat_message_media`
File đính kèm trong tin nhắn (ảnh, PDF, ...). Data lưu trực tiếp dạng BYTEA.

#### Bảng `conversation_share`
Cho phép chia sẻ conversation ra ngoài mà không cần đăng nhập.
- `share_token`: Token ngẫu nhiên dạng UUID string (không dấu gạch)
- `shared_message_ids` (JSONB): Array UUID — chỉ chia sẻ một số tin nhắn cụ thể
- `expires_at`: null = vĩnh viễn; có giá trị = link tự hết hạn

---

### 3.4 Token Usage Layer — Theo dõi chi phí

```
token_usage_log ──────────────────────────────────────────► agent
  │ (nhiều bản ghi mỗi lần gọi LLM)                        (FK agent_id)
  │
  ▼ (batch aggregation job chạy hàng ngày)
token_usage_daily (pre-aggregated by date+agent+user+provider+operation+model)

user_token_quota  →  giới hạn token/ngày cho từng user
usage_aggregation_state  →  singleton: lưu "đã aggregate đến ngày nào rồi"
```

#### Bảng `token_usage_log`
Log chi tiết mỗi lần gọi API LLM.
- `id`: Application-generated UUID (không auto, để hỗ trợ idempotency)
- `correlation_id` + `operation` = UNIQUE constraint → chặn log trùng khi retry
- `usage_date`: GENERATED ALWAYS (PostgreSQL computed column từ `created_at`)
- `user_id` NULL được phép = background jobs (embedding không có user)
- `operation`: CHAT | EMBEDDING | TOOL | RERANK | SUMMARIZATION

#### Bảng `token_usage_daily`
Bảng tổng hợp (pre-aggregated) để query dashboard nhanh hơn.
- PK composite: (usage_date, agent_id, user_id, provider, operation, model)
- Được populate bởi batch job, không phải real-time

#### Bảng `user_token_quota`
Hard limit token/ngày của từng user. Nếu user đạt giới hạn → từ chối gọi LLM.

---

### 3.5 System Layer — Cấu hình hệ thống

#### Bảng `system_setting` (Singleton)
Một bảng, **luôn luôn chỉ có đúng 1 hàng** với UUID cố định.
- Check constraint đảm bảo: `id = '67078936-185a-43f7-b36c-03b3e7aff4f0'`
- Chứa config toàn cục: tên site, max users, upload limits, maintenance mode, ...

#### Bảng `embedding_tier_config`
Config rate limiting cho Embedding API theo tier khách hàng:
- `free`: 1 call/10s, retry 3 lần
- `paid`: 30 calls/s, retry 2 lần
- `enterprise`: 200 calls/s, retry 1 lần

---

## 4. Workflows chính

### Workflow 1: Knowledge Ingestion Pipeline (RAG)

```
User upload file / URL
        │
        ▼
[1] Tạo AgentKnowledge (status = PENDING)
        │
        ▼
[2] Tạo IngestionJob (status = PENDING)
        │
        ▼
[3] Worker poll IngestionJob
    → Đọc file/URL
    → Chia nhỏ thành chunks (tuỳ ChunkingProfile: SEMANTIC/SENTENCE/MARKDOWN/CODE)
    → Tạo KnowledgeChunk records (chunk_order = 0, 1, 2, ...)
    → AgentKnowledge.status = EMBEDDING_PENDING
    → IngestionJob.status = SUCCESS
        │
        ▼
[4] Tạo EmbeddingJob cho TỪNG chunk (status = PENDING)
        │
        ▼
[5] Embedding Worker poll EmbeddingJob (có rate limiting theo tier)
    → Gọi Embedding API (OpenAI text-embedding-3-small / provider tương đương)
    → Lưu vector vào pgvector (cột riêng trong knowledge_chunk)
    → EmbeddingJob.status = SUCCESS
    → Nếu retry vượt max_attempts → FAILED
        │
        ▼
[6] Khi TẤT CẢ EmbeddingJob của một Knowledge đều SUCCESS
    → AgentKnowledge.status = READY
    → Knowledge sẵn sàng cho tìm kiếm
```

**Retry logic:** EmbeddingJob có `next_attempt_at` với exponential backoff. Nếu `attempts >= max_attempts` → FAILED, cần xử lý thủ công.

---

### Workflow 2: Chat Pipeline (RAG + Streaming)

```
User gửi câu hỏi + agentId
        │
        ▼
[1] Validate: Conversation thuộc user? Agent tồn tại?
        │
        ▼
[2] Lưu ChatMessage (type = QUESTION)
        │
        ▼
[3] Tìm kiếm Knowledge liên quan (pgvector similarity search)
    → Embed câu hỏi thành vector
    → Tìm top-K chunks gần nhất trong agent_knowledge của Agent đó
        │
        ▼
[4] Build prompt:
    system_prompt + retrieved_context + conversation_history + câu_hỏi
        │
        ▼
[5] Gọi LLM API của Agent (streaming)
    → Agent.provider xác định endpoint
    → Agent.base_url + api_key + chat_completions_path
    → Các tham số: temperature, max_tokens, top_p, frequency_penalty, presence_penalty
        │
        ▼
[6] Stream response về client qua SSE (Server-Sent Events)
        │
        ▼
[7] Khi stream kết thúc:
    → Lưu ChatMessage (type = ANSWER, content = full response)
    → Ghi TokenUsageLog (prompt_tokens, completion_tokens, correlation_id)
    → Nếu là tin nhắn đầu tiên → auto-generate title cho Conversation
```

**Idempotency:** `correlation_id` + `operation` unique → retry gọi LLM không bị log token 2 lần.

---

### Workflow 3: Token Usage Aggregation (Batch)

```
Batch job chạy định kỳ (cron)
        │
        ▼
[1] Đọc usage_aggregation_state.last_processed_date
        │
        ▼
[2] Aggregate từ token_usage_log:
    GROUP BY (usage_date, agent_id, user_id, provider, operation, model)
    SUM(prompt_tokens, completion_tokens, total_tokens)
    WHERE usage_date > last_processed_date AND usage_date < TODAY
        │
        ▼
[3] Upsert vào token_usage_daily
        │
        ▼
[4] Cập nhật usage_aggregation_state.last_processed_date = hôm qua
```

**Mục đích:** Dashboard query `token_usage_daily` thay vì scan toàn bộ `token_usage_log` → nhanh hơn nhiều lần.

---

### Workflow 4: Conversation Sharing

```
User tạo share link cho conversation
        │
        ▼
[1] Validate: Conversation thuộc user hiện tại?
        │
        ▼
[2] Tạo ConversationShare:
    share_token = random UUID string (không dấu gạch)
    shared_message_ids = [list UUID của các tin nhắn muốn chia sẻ]
    expires_at = null (vĩnh viễn) hoặc timestamp cụ thể
        │
        ▼
[3] Trả về URL: /api/share/{share_token}
        ▼
Người nhận truy cập link (KHÔNG cần đăng nhập):
        │
        ▼
[4] Hệ thống tìm ConversationShare theo share_token
    → Check is_expired = false
    → Check expires_at chưa quá hạn
        │
        ▼
[5] Trả về chỉ các ChatMessage có ID trong shared_message_ids
   (không tiết lộ toàn bộ conversation)
```

---

## 5. Soft Delete Pattern

Các bảng dùng soft delete (không xóa vật lý):

| Bảng | Trường soft delete | Cascade |
|------|--------------------|---------|
| `agent` | `deleted_at` | Tool assignments + Knowledge bị cascade xóa thật |
| `tool` | `deleted_at` | Tool assignments bị cascade xóa thật |
| `agent_knowledge` | `deleted_at` | Chunks bị cascade xóa thật |
| `user_info` | `is_deleted` | — |

**Lý do soft delete Agent/Tool:** Giữ lại lịch sử token_usage_log (vẫn reference agent_id). Hard delete sẽ break FK constraint.

---

## 6. Unique Constraint quan trọng

| Bảng | Constraint | Ý nghĩa |
|------|-----------|---------|
| `agent` | `UNIQUE(LOWER(name)) WHERE deleted_at IS NULL` | Tên Agent unique case-insensitive, cho phép tái sử dụng tên sau khi xóa |
| `tool` | `UNIQUE(LOWER(name)) WHERE deleted_at IS NULL` | Tương tự Agent |
| `agent_knowledge` | `UNIQUE(agent_id, source_uri) WHERE deleted_at IS NULL` | Không import cùng URL 2 lần cho 1 Agent |
| `agent_knowledge` | `UNIQUE(agent_id, checksum_sha256) WHERE deleted_at IS NULL` | Không import file trùng nội dung |
| `agent_knowledge` | `UNIQUE(storage_key)` | Key lưu trữ file là global unique |
| `agent_tool` | `UNIQUE(agent_id, tool_id)` | Không assign cùng Tool 2 lần |
| `token_usage_log` | `UNIQUE(correlation_id, operation)` | Idempotent retry: không log token trùng |
| `system_setting` | `CHECK(id = '67078936...')` | Chỉ tồn tại 1 hàng |
| `usage_aggregation_state` | `CHECK(id = 1)` | Chỉ tồn tại 1 hàng |

---

## 7. Điểm kết nối giữa Identity và Domain

```
user_info.id (BIGINT)          ← Auth system (Spring Security / JWT)
                                    ↓ JWT payload chứa username/uuid
agent_knowledge.agent_id       ← UUID
conversation.created_by        ← VARCHAR(36) = UUID string của user
chat_message.created_by        ← VARCHAR(36) = UUID string của user
token_usage_log.user_id        ← VARCHAR(36) = UUID string của user
user_token_quota.user_id       ← VARCHAR(36) = UUID string của user
```

Lý do tách biệt: Identity layer (auth) được thiết kế riêng với PK Long cho performance. Domain layer dùng UUID theo chuẩn distributed systems. Kết nối qua JWT claim `sub` hoặc username.
