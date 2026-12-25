# Smart Campus 智慧校园在线学习平台

面向高校场景的前后端分离在线学习平台，包含**管理后台**与**学生端**两套独立系统：

- **管理端**：面向系统管理员 / 教师，负责基础数据、教学业务（课程 / 习题 / 试卷 / 考试）、资源中心、系统管理。
- **学生端**：面向学生，负责选课学习、视频播放与进度续播、课后作业、在线考试、学习计划、学习分析、消息中心、个人中心。

后端按端拆分为两个独立启动的 Spring Boot 服务（管理端服务 + 用户端服务），共享 `common` 公共模块；前端对应两个完全独立的 Vue 3 工程。

---

## 一、功能总览

### 1. 管理后台（smart-campus-admin / smart-campus-front-admin）

| 模块 | 功能 |
| --- | --- |
| 数据看板 | 统计卡片、趋势图、分布环形图 |
| 基础数据 | 院系管理、专业管理、班级管理、学生管理、教师管理 |
| 资源中心 | 资源目录树、文件列表、分片上传（支持大文件）、视频转码（HLS）、资源预览与移动 |
| 教学业务 | 课程管理（课程 → 章节 → 课时 → 课时资源、课后作业批改）、习题管理（题库，支持单选/多选/判断/填空/简答）、试卷管理（组卷、导出）、考试管理（发布考试、人工批阅主观题） |
| 系统管理 | 公告管理、权限管理（菜单 / 角色菜单）、个人中心（头像、手机号、密码） |

### 2. 学生端（smart-campus-web / smart-campus-front-web）

| 模块 | 功能 |
| --- | --- |
| 首页 | 学习概览与快捷入口 |
| 我的课程 | 课程列表、课程详情、章节课时学习、视频续播、课后作业作答与查看结果 |
| 在线考试 | 考试列表、在线作答、主观题/客观题提交、成绩与解析查看 |
| 学习计划 | 制定 / 管理个人学习计划 |
| 学习分析 | 学习时长、课程进度等数据统计 |
| 消息中心 | 站内消息列表、消息详情 |
| 个人中心 | 头像、手机号、密码、个人资料 |

---

## 二、技术栈

### 后端

| 技术 | 版本 / 说明 |
| --- | --- |
| JDK | 21 |
| Spring Boot | 3.5.4 |
| MyBatis | mybatis-spring-boot-starter 3.0.5（自定义泛型 Mapper，**非 MyBatis Plus**） |
| MySQL | 8.x（驱动 `mysql-connector-j` 8.3.0） |
| Redis | 登录态、学习进度缓冲、资源上传 session、资源处理任务队列（Spring Data Redis + Redisson） |
| 其他 | Lombok、FastJSON2、OkHttp、easy-captcha（图形验证码）、Apache POI（试卷导出）、Netty、FFmpeg（视频转码 HLS） |

### 前端

| 技术 | 版本 / 说明 |
| --- | --- |
| Vue | 3.5.x（`<script setup>` + Composition API，**不使用 TypeScript**） |
| Vite | 8.x |
| Vue Router | 5.x |
| Pinia | 4.x |
| Element Plus | 2.x（管理后台 UI 组件库） |
| Axios | 1.x（统一封装实例） |
| 视频播放 | ArtPlayer + hls.js |
| 样式 | Sass / SCSS |
| Node.js | `^22.18.0` 或 `>=24.12.0` |

---

## 三、项目结构

```
smart-campus/
├── README.md                    # 本文档
├── CLAUDE.md                    # 项目总体开发规则
├── 学习记录功能说明.md            # 学习时长 / 进度上报与落库的实现讲解
├── logs/                        # 运行日志目录
├── resource/                    # 资源文件目录（上传临时文件 / 正式文件）
│   ├── temp/
│   └── files/
│
├── smart-campus-java/           # 后端 Maven 多模块工程
│   ├── pom.xml                  # 父 POM（统一依赖版本管理）
│   ├── CLAUDE.md                # 后端开发规则
│   ├── question.sql             # 习题 / 选项表 DDL
│   ├── teacher_department.sql   # 教师-院系关联表 DDL 及数据迁移
│   ├── smart-campus-common/     # 公共模块（包路径 com.smart.campus）
│   │   ├── src/main/java/com/smart/campus/
│   │   │   ├── entity/          # PO / DTO / VO / Query
│   │   │   ├── mapper/          # Mapper 接口
│   │   │   ├── service/         # Service 接口与实现（service.impl）
│   │   │   ├── controller/      # 公共基类 Controller、全局异常处理
│   │   │   ├── component/       # Redis 登录组件、上传组件等
│   │   │   ├── config/          # 配置类
│   │   │   ├── enums/           # 响应码、业务枚举
│   │   │   ├── exception/       # 自定义业务异常
│   │   │   └── utils/           # 工具类
│   │   └── src/main/resources/com/smart/campus/mapper/*.xml  # MyBatis XML
│   ├── smart-campus-admin/      # 管理端服务（包路径 com.smart.campus.admin，端口 6061）
│   │   └── src/main/java/com/smart/campus/admin/
│   │       ├── SmartCampusAdminApplication.java
│   │       ├── controller/      # 管理端 Controller
│   │       ├── biz/             # 管理端业务编排（XxxAdminBiz）
│   │       ├── entity/          # 管理端专用 DTO / VO
│   │       ├── annotation/      # 权限注解 @RequiresPermission
│   │       ├── interceptor/     # 管理端登录 / 权限拦截器
│   │       └── task/            # 定时任务
│   └── smart-campus-web/        # 用户端服务（包路径 com.smart.campus.web，端口 6060）
│       └── src/main/java/com/smart/campus/web/
│           ├── SmartCampusWebApplication.java
│           ├── controller/      # 用户端 Controller
│           ├── biz/             # 用户端业务编排（XxxWebBiz）
│           ├── entity/          # 用户端专用 DTO / VO
│           ├── interceptor/     # 用户端登录拦截器
│           └── task/            # 定时任务（学习记录批量落库等）
│
└── smart-campus-front/          # 前端工程目录
    ├── CLAUDE.md                # 前端开发规则
    ├── smart-campus-front-admin/  # 管理后台前端（端口 3001，代理 6061）
    │   ├── vite.config.js
    │   └── src/
    │       ├── api/             # 接口封装，按业务模块拆分
    │       ├── views/           # 页面（base-data / teach / resource / system / dashboard / login）
    │       ├── components/      # 公共组件（BaseDataTable、BaseDialog、BaseDrawer 等）
    │       ├── layout/          # 布局与顶部个人中心组件
    │       ├── router/          # 路由与菜单配置（menu.js）
    │       ├── stores/          # Pinia 登录态 store
    │       └── utils/           # axios 封装、token 工具等
    └── smart-campus-front-web/    # 学生端前端（端口 3002，代理 6060）
        ├── vite.config.js
        └── src/
            ├── api/             # 接口封装
            ├── views/           # 页面（home / course / exam / plan / analysis / message / profile / login）
            ├── components/      # CourseVideoPlayer.vue（视频播放组件，内置上报与续播）
            ├── layout/          # 布局
            ├── router/          # 路由与登录守卫
            ├── stores/          # Pinia 登录态 store
            └── utils/           # axios 封装、token 工具等
```

> **包名注意**：`common` 使用 `com.smart.campus`，`admin` 使用 `com.smart.campus.admin`，`web` 使用 `com.smart.campus.web`。依赖方向固定为 `admin → common`、`web → common`，`common` 不得反向依赖端模块。

---

## 四、环境要求

| 软件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | 21 | 后端编译运行 |
| Maven | 3.8+ | 后端构建 |
| MySQL | 8.x | 库名 `smart-campus`，字符集 `utf8mb4` |
| Redis | 6.x+ | 需设置密码（默认配置为 `123456`） |
| Node.js | `^22.18.0` 或 `>=24.12.0` | 前端构建 |
| FFmpeg / FFprobe | 任意较新版本 | 资源上传视频转码（HLS）与时长解析，需加入系统 PATH（或在 `application.yml` 中配置路径） |

---

## 五、快速开始

### 1. 初始化数据库

1. 创建数据库：

   ```sql
   CREATE DATABASE `smart-campus` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
   ```

2. 导入全量结构与基础数据：仓库工作区根目录下的 `smart-campus.sql`（位于 `smart-campus/` 的上一级目录）：

   ```bash
   mysql -u root -p smart-campus < ../smart-campus.sql
   ```

3. 如库中尚未包含习题相关表，补充执行：

   ```bash
   mysql -u root -p smart-campus < smart-campus-java/question.sql
   mysql -u root -p smart-campus < smart-campus-java/teacher_department.sql
   ```

### 2. 启动 Redis

确认本机 Redis 已启动，默认配置为 `127.0.0.1:6379`，密码 `123456`。

### 3. 修改后端配置

分别检查并修改以下配置文件中的数据库、Redis、项目目录配置：

- `smart-campus-java/smart-campus-admin/src/main/resources/application.yml`
- `smart-campus-java/smart-campus-web/src/main/resources/application.yml`

关键配置项：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | admin：`6061`，web：`6060` | 两个服务端口不同 |
| `server.servlet.context-path` | `/api` | 全局接口前缀 |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/smart-campus` | MySQL 连接 |
| `spring.datasource.username` / `password` | `root` / `123456` | 数据库账号 |
| `spring.data.redis.host` / `port` / `password` | `127.0.0.1` / `6379` / `123456` | Redis 连接 |
| `project.folder` | `d:/LocalResource/smart-campus/` | 项目文件根目录 |
| `resource.file-dir` | `resource/files` | 资源文件目录（admin 与 web 需保持一致） |
| `resource.ffmpeg-path` / `ffprobe-path` | `ffmpeg` / `ffprobe` | 转码工具路径 |

> 用户端服务需与管理端服务使用**同一个数据库和同一个 Redis**，以便共享登录态、资源信息与学习进度数据。

### 4. 启动后端服务

在 `smart-campus-java/` 目录下构建并分别启动两个服务：

```bash
# 编译打包（跳过测试）
mvn clean package -DskipTests

# 启动管理端服务（端口 6061）
java -jar smart-campus-admin/target/smart-campus-admin-*.jar
# 或直接运行启动类 com.smart.campus.admin.SmartCampusAdminApplication

# 启动用户端服务（端口 6060）
java -jar smart-campus-web/target/smart-campus-web-*.jar
# 或直接运行启动类 com.smart.campus.web.SmartCampusWebApplication
```

也可以在 IDEA 中分别运行两个启动类。启动成功后接口基地址分别为：

- 管理端：`http://localhost:6061/api`
- 用户端：`http://localhost:6060/api`

### 5. 启动前端工程

#### 管理后台

```bash
cd smart-campus-front/smart-campus-front-admin
npm install
npm run dev
```

启动后访问 `http://localhost:3001`，开发代理已将 `/api` 转发到 `http://localhost:6061`。

#### 学生端

```bash
cd smart-campus-front/smart-campus-front-web
npm install
npm run dev
```

启动后访问 `http://localhost:3002`，开发代理已将 `/api` 转发到 `http://localhost:6060`。

### 6. 生产构建

```bash
# 管理后台
cd smart-campus-front/smart-campus-front-admin
npm run build      # 产物在 dist/

# 学生端
cd smart-campus-front/smart-campus-front-web
npm run build      # 产物在 dist/
```

前端 axios 实例的 baseURL 固定为 `/api`，生产环境需由 Nginx 等反向代理将 `/api` 转发到对应后端服务（管理端 / 用户端）。

---

## 六、端口与地址一览

| 服务 | 端口 | 地址 | 代理目标 |
| --- | --- | --- | --- |
| 管理端后端 | 6061 | `http://localhost:6061/api` | — |
| 用户端后端 | 6060 | `http://localhost:6060/api` | — |
| 管理后台前端 | 3001 | `http://localhost:3001` | `/api` → `http://localhost:6061` |
| 学生端前端 | 3002 | `http://localhost:3002` | `/api` → `http://localhost:6060` |

---

## 七、接口与开发约定

### 1. 接口路径规范

- 全局上下文为 `/api`（由 `server.servlet.context-path` 提供），路径中**不重复**写 `admin` / `web`。
- 路径形式：`/api/<模块名>/<动作>`，模块名小驼峰。
- 常用动作：`loadDataList`、`add`、`update`、`delete`、`detail`、`getXxxOptions`。
- 示例：`/api/courseInfo/loadCourseInfoList`、`/api/courseInfo/getCourseInfo`。
- 管理端与用户端接口分别归属两个服务，互不复用 Controller。

### 2. 统一响应结构

所有接口统一返回 `ResponseVO<T>`，不直接返回 Entity / PO：

```json
{
  "status": "success",
  "code": 200,
  "info": "成功",
  "data": {}
}
```

### 3. 鉴权方式

| 端 | Token Header | 校验方式 |
| --- | --- | --- |
| 管理端 | `adminToken` | 管理端登录拦截器校验 + Redis 登录组件管理有效期 |
| 用户端 | `studentToken` | 用户端登录拦截器校验 + Redis 登录组件管理有效期 |

- 管理端接口通过 `@RequiresPermission` 权限注解校验菜单权限，权限编码与系统菜单表编码一一对应。
- 当前登录用户统一从登录上下文持有器（ThreadLocal）获取，禁止在 Controller / Service 中手动解析 token。
- 前端请求拦截器自动携带对应 token；响应拦截器对登录失效做统一跳转登录页处理。

### 4. 分页约定

- 后端 Query 对象继承统一分页基类，查询流程：先 count，再构造分页对象查询列表，最后封装为统一分页结果 VO。
- 返回字段结构统一：总数、页码、页大小、列表数组。
- 模糊查询字段以 `Fuzzy` 后缀命名，如 `nameFuzzy`。

### 5. 字段与格式约定

- 数据库字段下划线、Java 字段驼峰，MyBatis 自动映射。
- **前端字段与后端驼峰字段严格一致**，禁止前端重命名 / 起别名。
- 时间字段统一格式化为 `yyyy-MM-dd HH:mm:ss`（GMT+8），禁止返回时间戳。
- 主键：业务实体（课程 / 章节 / 课时 / 习题 / 试卷 / 资源等）多为 String UUID；基础数据（院系 / 专业 / 班级 / 用户等）多为自增整数。

---

## 八、后端分层架构

```
Controller → Biz → Service → Mapper → MySQL / Redis
```

| 层 | 所在模块 | 职责 |
| --- | --- | --- |
| Controller | admin / web | 参数接收与校验、调用 Biz、返回统一响应，不写业务逻辑 |
| Biz（`XxxAdminBiz` / `XxxWebBiz`） | admin / web | 业务编排：权限校验、跨 Service 组合、组装 VO |
| Service / ServiceImpl | common | 单领域业务逻辑，事务边界在这一层 |
| Mapper | common | 单表 CRUD 或简单连表；复杂查询写 XML（`resources/com/smart/campus/mapper/`） |
| PO / DTO / VO / Query | common（端专用可放端模块） | 严格分离，禁止直接返回 PO |

### 核心业务域

- **基础数据**：院系、专业、班级、用户（含教师与学生）、教师-院系关联。
- **教学业务**：课程 → 章节 → 课时 → 课时资源；班级与课程关联实现选课；课后作业提交与批改。
- **习题与试卷**：题库（习题 + 选项）、试卷、试卷题目关联；试卷支持导出。
- **考试**：考试信息、考试与班级关联；客观题自动评分，主观题人工批阅。
- **学习数据**：课程进度（课程级）、课时进度（含视频时间点）、学习日志。
- **资源中心**：资源目录、资源信息（视频 / 文档）；大文件分片上传 + Redis 队列异步处理 + FFmpeg 转 HLS 切片；视频以流式方式输出。
- **系统**：菜单、角色菜单、系统通知、站内消息。

### 关键机制说明

- **学习记录**：学生端视频播放时定时上报学习时长与视频时间点，后端先入 Redis 队列缓冲，再由定时任务每 10 秒批量落库并计算课时 / 课程进度；前端按课时恢复播放进度。详见 [学习记录功能说明.md](./学习记录功能说明.md)。
- **资源上传与视频播放**：大文件走分片上传（Redis 记录上传 session），上传完成后进入异步处理队列，视频转码为 HLS 供前端播放。详见工作区 `../docs/` 下的相关文档。

---

## 九、前端规范摘要

两个前端工程**互不共享代码**，约定分别独立维护。

### 通用

- 全部使用 `<script setup>` + Composition API，不使用 TypeScript。
- 接口请求统一封装到 `src/api/<module>.js`，页面 / 组件**禁止**直接 import axios。
- 请求统一走 `src/utils/` 中的 axios 实例（baseURL `/api`）。
- token 通过工具函数与 localStorage 同步读写，不引入 Pinia 持久化插件。
- 禁止内联样式，统一 SCSS / scoped；全部中文界面。

### 管理后台

- 页面三段式：**搜索区 → 表格 → 分页**；表格统一使用项目封装的 `BaseDataTable` 组件，列表必须分页。
- 搜索区采用 `el-row / el-col` 布局，左侧输入 + 搜索，右侧操作按钮（新增 / 批量删除等）；下拉筛选支持输入检索并选择后立即搜索。
- 新增 / 编辑使用弹窗（`BaseDialog` / `BaseDrawer`）并抽成独立组件；删除必须二次确认。
- 操作列固定为 查看 / 编辑 / 删除，按钮显隐由权限控制；状态用 `el-tag` 展示。
- 路由与菜单配置 `src/router/menu.js` 同步维护，路由 `meta` 包含 `requiresAuth` 与 `menuCode`；按钮权限通过登录 store 的菜单编码判断方法控制。

### 学生端

- 面向学习场景使用卡片 / 列表 / 图表布局，**禁止套用后台表格 UI**。
- 所有页面均需登录；视频统一使用 `CourseVideoPlayer.vue` 组件（已集成 HLS 播放、学习记录上报与续播）。
- PC 优先，按需做移动端兼容。

---

## 十、开发注意事项

### 后端禁止行为

- 禁止在 Controller 写 SQL 或操作 RedisTemplate。
- 禁止直接返回 Entity / PO；禁止返回 `Map`，统一定义 VO / DTO。
- 禁止在循环中调用 Mapper（N+1），批量场景走批量方法或 IN 查询。
- 禁止吞异常或自定义响应结构绕过统一返回。
- 禁止在 common 模块新增仅一端使用的类；禁止 admin / web 复用对方 Controller。
- 禁止管理端 Controller 不带权限注解。
- 禁止使用 MyBatis Plus 风格 API（Wrapper / IService 等）。
- 禁止在 Controller / Service 自行解析 token。

### 前端禁止行为

- 禁止页面 / 组件直接 import axios；禁止硬编码后端地址或绝对 URL。
- 禁止把接口请求逻辑写在 `views/` 中。
- 禁止改动字段命名映射，必须与后端保持一致。
- 禁止单文件组件过大（建议 500 行以内），超出则拆子组件或抽组合式函数。
- 禁止生成 mock 数据，联调以真实接口为准。

---

## 十一、相关文档

| 文档 | 路径 | 说明 |
| --- | --- | --- |
| 项目总体规则 | [CLAUDE.md](./CLAUDE.md) | 结构、角色、接口、鉴权、业务规则总览 |
| 后端开发规则 | [smart-campus-java/CLAUDE.md](./smart-campus-java/CLAUDE.md) | 模块划分、分层规范、Controller / 分页 / Redis 约定 |
| 前端开发规则 | [smart-campus-front/CLAUDE.md](./smart-campus-front/CLAUDE.md) | 请求层、路由权限、状态管理、UI 约束 |
| 学习记录功能说明 | [学习记录功能说明.md](./学习记录功能说明.md) | 学习时长 / 进度上报、Redis 缓冲、批量落库实现详解 |
| 资源上传实现详解 | `../docs/资源上传功能实现详解.md` | 分片上传、异步处理流程 |
| 视频播放功能实现详解 | `../docs/视频播放功能实现详解.md` | HLS 转码与流式播放 |
| 后端上传逻辑优化说明 | `../docs/后端上传逻辑优化说明.md` | 上传链路优化说明 |
| 消息中心功能实现详解 | `../docs/消息中心功能实现详解.md` | 站内消息机制 |

---

## 十二、常见问题

1. **登录后接口返回未登录 / 401？**
   检查请求头是否携带了对应 token（管理端 `adminToken`、用户端 `studentToken`），并确认 Redis 已启动且密码与 `application.yml` 一致。
2. **管理端接口提示无权限？**
   确认当前账号角色在 `sys_role_menu` 中已关联对应菜单编码，且 Controller 上的权限编码与菜单编码一致。
3. **视频上传后无法播放？**
   确认系统已安装 FFmpeg / FFprobe 且可执行（`ffmpeg -version`），并检查 `application.yml` 中 `resource.ffmpeg-path`、`resource.file-dir` 配置；两端资源目录需一致。
4. **跨端数据不一致？**
   确认管理端服务与用户端服务连接的是同一个 MySQL 库和同一个 Redis 实例。
5. **前端接口 404 / 跨域？**
   检查是否通过 `npm run dev` 启动（走 Vite 代理），以及代理目标端口是否与后端实际端口一致（admin 6061、web 6060）。
