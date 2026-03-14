# 知识产权管理系统（GJSMZ）

面向企业内部的知识产权全生命周期管理平台，支持专利、商标、著作权的申请、审批、续费与检索，具备多角色权限、站内/邮件/短信通知及对话式 AI 检索能力。

---

## 功能概览

### 角色与权限

| 角色         | 说明                     | 核心能力 |
|--------------|--------------------------|----------|
| **普通用户** | 研发、申请人等           | 提交专利/商标/著作权申请，填写业务字段并上传附件，设置文档可见范围；追踪审批进度与驳回意见；接收续费预警（站内信/邮件），上传缴费凭证；使用 AI 助手检索、申请加入团队 |
| **团队管理者** | 部门负责人、组长         | 查看本部门全部知识产权与续费状态、统计报表及部门级通知；创建团队、邀请成员；审批加入申请、移除成员 |
| **管理员**   | 系统运维与业务审核       | 对申请执行通过入库/驳回修改并填写审核意见；查看全系统数据、续费记录与操作日志；年度分析报表；配置年费/续展标准、到期提醒规则；处理异常与违规团队；权利恢复流程 |
| **财务人员** | （按实际业务扩展）       | 与续费、缴费凭证、报表等相关能力对接 |

### 核心模块

- **基础与安全**：手机号/邮箱 + 密码登录，注册时短信或邮件验证码核验，服务协议签署；基于角色的访问控制（RBAC），数据按角色与团队隔离；密码后端 BCrypt 存储，连续错误可扩展为账号锁定。
- **知识产权全生命周期**：申请管理（专利/商标/著作权、业务字段、附件、公开/私密）；审批管理（管理员审核、生成资产 ID 或驳回）；维护管理（年费/续展规则、缴费凭证、到期自动提醒）；终止处理与权利恢复。
- **个人视图与协作**：个人知识产权列表、审批/续费状态统计、进度时间轴；待办与消息中心；团队创建、邀请、加入审批与成员管理；管理员审批工作台。
- **文件与文档**：Office/PDF/图片上传，断点续传与病毒扫描（可扩展）；自动分类归档；在线预览与动态水印；全文检索、标签与权限控制下的安全下载及审计。
- **智能化应用**：对话式检索助手，自然语言提问 → 大模型解析意图与关键词 → 向量检索 → 去重排序 → 结构化展示/详情/收藏/导出。

---

## 技术栈

| 层级     | 技术 |
|----------|------|
| **前端** | Vue 3、Vue Router、Pinia、Element Plus、ECharts、Axios、Less/Sass |
| **后端** | Java 17、Spring Boot 3.x、Spring Security、MyBatis-Plus、JWT、Hutool、Apache POI |
| **数据库** | MySQL 8.x |
| **AI 检索** | Python、FastAPI、Qdrant、Sentence-Transformers、LlamaIndex、通义千问（Qwen）兼容 API |
| **短信** | 阿里云市场短信 API（AppCode 方式） |
| **邮件** | Spring Mail（SMTP，如 QQ 邮箱） |

---

## 项目结构

```
GJSMZ/
├── front/                 # 前端（Vue 3）
│   ├── public/
│   ├── src/
│   │   ├── api/           # 接口封装（专利/商标/著作权/续费/审批/消息等）
│   │   ├── components/    # 登录、注册、重置密码、布局等
│   │   ├── views/        # 页面：申请、审批、续费、消息、搜索/AI、个人、管理看板等
│   │   ├── router/
│   │   ├── store/
│   │   └── utils/        # request（Axios + JWT 拦截器）
│   └── package.json
├── patent/                # 后端（Spring Boot）
│   ├── src/main/java/com/GJSMZ/patent/
│   │   ├── controller/   # 认证、用户、部门、审批、续费、消息、专利/商标/著作权、文档等
│   │   ├── service/     # 业务与通知（站内信、邮件、验证码）
│   │   ├── entity/      # 用户、部门、申请、专利、商标、著作权、续费、验证码、文档等
│   │   ├── mapper/      # MyBatis-Plus Mapper
│   │   ├── dto/         # 请求/响应 DTO
│   │   ├── approval/    # 审批策略（组长/管理员）
│   │   ├── scheduler/   # 到期标记与续费提醒定时任务
│   │   ├── config/      # Security、CORS 等
│   │   └── util/        # 短信、邮件、阿里云 HTTP 等
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── mapper/*.xml
│   │   └── database.sql
│   └── pom.xml
├── llama/                 # AI 检索服务（Python）
│   ├── api.py            # FastAPI：/query 对话检索、/build 构建向量库
│   ├── example_llama_qdrant.py  # Qdrant 建库、检索、大模型生成回答
│   └── requirements.txt
└── README.md
```

---

## 运行准备与环境

### 1. 基础环境

- **Node.js** 16+（前端）
- **JDK 17**、**Maven 3.6+**（后端）
- **MySQL 8.x**（创建数据库并执行 `patent/src/main/resources/database.sql`）
- **Python 3.10+**（AI 服务，建议使用 venv）
- **Qdrant**：向量数据库，默认 `http://localhost:6333`（Docker: `docker run -p 6333:6333 qdrant/qdrant`）

### 2. 后端（patent）

```bash
cd patent
# 修改 src/main/resources/application.yml：数据库 URL/用户名/密码、JWT secret、邮件、阿里云短信等
mvn spring-boot:run
# 默认端口 8081
```

**配置要点**（`application.yml`）：

- `spring.datasource`：MySQL 连接。
- `spring.mail`：SMTP（如 QQ 邮箱需开启 SMTP 并使用授权码）。
- `jwt.secret`、`jwt.expire`：JWT 密钥与过期时间。
- `aliyun.market.sms`：阿里云市场短信 host、path、appcode、smsSignId、templateId。
- `ip-renew.days-ahead`、`ip-renew.cron`：续费提醒提前天数与定时任务 cron。

### 3. 前端（front）

```bash
cd front
npm install
npm run serve
# 默认端口 8080，请求后端为 BASE_URL（如 http://localhost:8081）
```

如需修改后端地址：编辑 `front/src/utils/request.js` 中的 `BASE_URL`。

### 4. AI 检索服务（llama）

```bash
cd llama
python -m venv venv
# Windows: venv\Scripts\activate
# Linux/Mac: source venv/bin/activate
pip install -r requirements.txt
# 首次运行会下载 sentence-transformers 模型（或使用本地 model_path）
python api.py
# 默认端口 8000
```

- **Qdrant**：确保已启动，默认 `http://localhost:6333`。
- **向量库数据**：可通过 `POST /build` 传入文本列表构建，或使用 `example_llama_qdrant.py` 中从 MySQL 读取 `ip_document` 等表生成文本后调用 `build_collection`。
- **大模型**：当前使用阿里云 DashScope 兼容 API（qwen-flash），在 `example_llama_qdrant.py` 中配置 `api_url` 与 `api_key`（建议改为环境变量）。

---

## 实现逻辑说明

### 手机号 / 邮箱验证码（注册、找回密码）

- **入口**：前端在注册或找回密码页填写手机号或邮箱，点击“获取验证码”，调用后端 `POST /auth/send-code`，请求体：`{ "target": "手机号或邮箱", "type": 1 }`（1=注册）或 `type: 2`（找回密码）。
- **后端**（`SysVerifyCodeServiceImpl`）：
  1. 生成 6 位数字验证码，5 分钟有效。
  2. 根据 `target` 判断渠道：若匹配手机号正则 `^1[3-9]\d{9}$`，则走**短信**（`SmsUtil`），否则走**邮件**（`EmailUtil`）。
  3. 短信：使用阿里云市场短信 API（AppCode），请求 `aliyun.market.sms.host + path`，传入模板参数（验证码）。
  4. 邮件：使用 Spring Mail 发送 HTML 邮件，内容为“您的验证码是：xxx，5分钟内有效”。
  5. 将验证码写入表 `sys_verify_code`（target、code、type、expire_time）。
- **校验**：注册或重置密码时提交 `account + code`，后端通过 `SysVerifyCodeService.checkCode(target, type, code)` 校验未过期且一致后再执行注册或重置。

### 消息提醒到邮箱

- **站内消息**：审批通过入库、续费提醒等会先写入站内消息表（如 `sys_message`、用户关联表），用户在前端“消息中心”查看。
- **邮件通知**：在需要外发通知时（例如入库成功、续费到期提醒），由 `MessageAppService` 调用 `MessageExternalNotifyService.notifyAsync(SendMessageReq)`。
- **实现**：`MessageExternalNotifyService` 根据接收人 ID 查询 `sys_user`，若用户有 `email`，则调用 `MailNotifyService.sendText(to, subject, text)` 发送纯文本邮件；主题为「【知识产权系统】xxx」，内容包含标题、正文及处理链接。使用 `@Async` 异步执行，避免阻塞主流程。
- **续费提醒**：定时任务 `IpExpirationScheduler` 每天按配置执行（如凌晨 1 点），将即将到期的专利/商标标记为“待续费”，并遍历待续费项，对申请人发送站内消息 + 异步邮件（若填了邮箱）。

### AI 对话式检索机器人

- **流程概览**：用户在前端搜索页点击“AI 智能助手”，在弹窗内输入自然语言问题 → 前端请求 `http://localhost:8000/query`（llama 服务）→ Python 服务先用向量检索得到最相关的文档片段，再调用大模型生成简短回答（含推荐详情链接）。
- **前端**：`SearchPage.vue` 中 `handleAiSearch` 使用 Axios 调用 `POST http://localhost:8000/query`，请求体 `{ "query": "用户问题" }`，将返回的文本展示为助手回复。
- **Python 服务**（`api.py` + `example_llama_qdrant.py`）：
  1. **向量检索**：使用 Sentence-Transformers（如 `all-MiniLM-L6-v2`）对用户 query 编码，在 Qdrant 集合中做相似度检索，取 top_k（默认 3）条。
  2. **生成回答**：将检索到的文档 id/内容传入 `optional_llamaindex_demo`；优先调用阿里云 DashScope 兼容 API（qwen-flash），system 提示为根据分数和 id 指出最匹配的文件并给出详情页链接（如 `http://localhost:8080/patent/detail/id`），user 为文档内容 + 用户问题；若调用失败则回退到本地 LlamaIndex。
  3. 返回大模型生成的字符串给前端展示。
- **向量库构建**：通过 `POST /build` 传入文本列表，或离线运行 `example_llama_qdrant.py` 的 `main()`，从 MySQL 读取知识产权文档路径，解析 docx/txt 等得到文本，再调用 `build_collection(texts, ids)` 写入 Qdrant。

---

## 其他说明

- **许可证**：请根据仓库实际情况添加 LICENSE 文件。
- **敏感配置**：`application.yml` 中的数据库密码、邮件密码、JWT secret、阿里云 AppCode、以及 llama 中的 API Key 等不应提交到公开仓库，建议使用环境变量或本地 profile（如 `application-dev.yml` 且加入 `.gitignore`）。
- **端口约定**：前端 8080、后端 8081、AI 服务 8000、Qdrant 6333；若修改需同步改前端 `BASE_URL` 与 AI 服务中的详情链接。
- **数据库**：首次部署请执行 `patent/src/main/resources/database.sql` 建表并视需要初始化数据。


---

