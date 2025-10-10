下面这份是专门给 **Android 前端（Jetpack Compose + Kotlin）** 的需求文档（FRD）。它对照你前面确定的整体设计（Android 前端 + Java 主后端 + Python AI 服务），聚焦前端能直接开工的内容：页面、流程、交互、数据契约、性能与合规要求、依赖与目录结构、里程碑等。你可以把它给前端同学作为执行依据，也能用于和后端/算法对齐接口。

---

# 舌象慧 · Android 前端需求文档（FRD v1.0）

## 0. 基本信息

* 平台：Android（Kotlin、Jetpack Compose）
* 最低版本：API 24（Android 7.0）
* 架构：MVVM + Repository + 单一 Activity（可多 Fragment/Navigation）
* 主要依赖：CameraX、Retrofit/OkHttp、Moshi/Gson、Coil、Navigation-Compose、Room、WorkManager

---

## 1. 目标与范围（前端）

### 1.1 版本目标（MVP）

* 完成**登录/匿名**进入
* 完成**舌象采集**（相机引导、质量检测、图片选择）
* 调用后端 **/analyze**，展示**体质结果 + 健康建议**
* **历史记录**列表与详情
* **导出/分享报告**（含“非诊断声明”水印）
* 设置页：隐私说明、同意协议、语言切换（预留）、上传到云端开关

### 1.2 非目标（MVP 不做）

* 在线医生即时服务（仅占位入口）
* 社交/打卡/积分
* 深度可视化编辑（仅显示AI回传热区图）

---

## 2. 用户旅程 & 关键流程

### 2.1 首次使用

1. 启动 → 欢迎页 → 同意《隐私政策》《用户协议》（必选）
2. 选择 **匿名试用** 或 **登录**（手机号/微信/Apple ID；MVP 可先做匿名 + 手机号）
3. 引导页 2–3 张（拍摄示意、光照/距离提示、免责声明）

### 2.2 采集与分析

1. 进入“拍摄” → 相机页面（取景框、曝光/抖动提示、距离提示）
2. 拍摄成功 → 质量评分（清晰度、曝光、角度），可二次确认
3. 选择“本地快速分析”（离线，TFLite 小模型）或“云端高精度分析”（上传到后端）
4. 显示结果页：舌象指标卡片、体质倾向、健康建议、可解释性热区图
5. 保存为记录 → 可分享/导出 PDF

### 2.3 历史与报告

* 列表：日期、缩略图、体质标签（Top-1）、是否云端分析
* 详情：完整报告、热区图、建议；可再次导出

---

## 3. 页面与交互

### 3.1 导航结构

* **底部导航**（3 个 Tab）：**主页(Home/采集)**、**历史(History)**、**设置(Settings)**
* 顶部 AppBar：标题 + 右上角“帮助/说明”
* 结果页为单独目的地（支持从历史详情进入）

### 3.2 主页（拍摄/上传）

* 组件：

    * CameraX 取景视图（ComposeView + PreviewView 嵌入）
    * 半透明取景框（舌头轮廓引导）
    * 实时反馈：曝光过暗/过亮、抖动、距离过近/过远
    * 底部按钮：拍照、从相册选择、切换前后摄、打开闪光
* 状态：

    * Idle / Preview / Captured / Analyzing / Error
* 操作：

    * 拍照后出现质量评分条（0–100），低于阈值（如 <60）提示重拍

### 3.3 分析选项弹窗

* 单选：

    * 本地快速（离线，小模型，速度快，结果标注“离线预估”）
    * 云端高精度（需网络与同意上传，速度较慢，结果标注“云端”）
* 复选：保存原图到云端（默认关闭）

### 3.4 结果页

* 卡片区块：

    1. **质量卡**：曝光、清晰度、角度OK（来自本地或后端质量评估）
    2. **舌象卡**：舌质（淡/红/绛/紫等）、齿痕、裂纹、瘀点、苔（薄厚/腻燥/色）
    3. **体质卡**：Top-1 体质 + 置信度（%），可展开 Top-3
    4. **建议卡**：饮食/作息/运动 3–5 条，严格“非诊断”
    5. **可解释性图**：原图叠加热区（裂纹/齿痕），点击可全屏查看
* 底部操作：保存、导出PDF、分享、返回主页

### 3.5 历史列表

* 按时间倒序；每项：缩略图 + 日期 + 体质标签 + “云/离线”角标
* 支持搜索/过滤（按体质类别/来源）

### 3.6 历史详情

* 展示完整报告（与结果页一致）
* “再次分析”（重新走云端）与“导出/分享”
* 删除（弱提示，二次确认）

### 3.7 设置页

* 账号与登录状态（匿名/已登录）
* 隐私与协议（查看与撤回同意入口）
* 上传到云端开关、本地缓存清理
* 语言（仅中文，预留）
* 关于与版本

---

## 4. 数据契约（前端）

### 4.1 本地数据模型（Kotlin data class）

```kotlin
data class AnalyzeOption(val mode: AnalyzeMode, val uploadOriginal: Boolean)
enum class AnalyzeMode { LOCAL, CLOUD }

data class QualityScore(val exposure: Double, val blur: Double, val angleOk: Boolean)

data class Coating(val thickness: String, val greasy: Boolean, val color: String)

data class Features(
    val tongueColor: String,   // "light-red" | "red" | ...
    val toothMark: Boolean,
    val cracks: String?,       // "none" | "mild" | "moderate" | "severe"
    val coating: Coating
)

data class Constitution(val type: String, val score: Double) // e.g. "气虚", 0.72

data class ExplanationRegion(val region: String, val evidence: String, val heatmapUrl: String?)

data class Advice(val lifestyle: List<String>, val seekCare: Boolean)

data class Report(
    val id: String,
    val source: String,           // "LOCAL" | "CLOUD"
    val createdAt: Long,
    val imageUrl: String?,        // 本地文件或云端URL
    val quality: QualityScore?,
    val features: Features?,
    val constitution: List<Constitution>,
    val explanations: List<ExplanationRegion>?,
    val advice: Advice,
    val modelVer: String,
    val legalDisclaimer: String
)
```

### 4.2 后端 API（对接）

* `POST /analyze`（multipart/form-data）

    * 入参：`image`（file）+ `meta`（json，可含 device、locale、consent）
    * 出参：`Report` 等价结构（见上）
* `GET /report/{id}`：获取报告详情
* `GET /user/history?page=1&pageSize=20`
* 错误码约定：

    * 2xx 成功；4xx 客户端错误（如参数不合法、未同意上传）；5xx 服务错误
    * 前端需统一弹出：**“分析失败，请稍后重试/改用离线模式”**

> 备注：如后端使用稍有不同字段命名，前端以 DTO 做一次映射，保持内部 model 稳定。

---

## 5. 权限与合规

### 5.1 权限

* `android.permission.CAMERA`
* `READ_MEDIA_IMAGES`（Android 13+）；低版本用 `READ_EXTERNAL_STORAGE`
* `INTERNET`、`ACCESS_NETWORK_STATE`

### 5.2 合规与提示

* 首次启动必须弹**同意框**（可查看详情，拒绝则仅离线模式且不上传）
* 结果页与导出报告均需显著展示**“非诊断、仅供参考”**水印或文本
* 上传到云端/调用云端分析前，需再次**明确提示**与**可撤回**

---

## 6. 性能与体验指标（前端侧）

* 首屏冷启动 < 1.5s（中端机）
* 本地预评估（仅质量评分）< 200ms
* 本地小模型推理（TFLite）< 300ms（离线模式）
* 云端分析：显示**进度占位**与**可取消**；超时 12s 显示重试/转离线
* 结果页滚动流畅，无明显掉帧（> 55fps）

---

## 7. 失败与边界处理

* 无网络：提示“离线可用”，默认切到本地分析
* 上传失败/超时：可重试，或改为离线
* 相机权限拒绝：引导到设置页开启
* 图像质量过差：提供三条改善建议 + 重拍按钮
* 后端返回字段缺失：以“未知/—”占位，不崩溃

---

## 8. 组件与技术选型

| 能力   | 方案                               |
| ---- | -------------------------------- |
| UI   | Jetpack Compose + Material3      |
| 导航   | Navigation-Compose               |
| 相机   | CameraX (Preview + ImageCapture) |
| 网络   | Retrofit + OkHttp（拦截器加 UA/鉴权）    |
| JSON | Moshi（或 Gson）                    |
| 图片   | Coil（显示原图/热区图）                   |
| 本地存储 | Room（缓存历史报告）、DataStore（偏好）       |
| 后台任务 | WorkManager（上传/同步）               |
| DI   | Hilt/Koin（二选一；MVP 可不强制）          |
| 日志   | Timber（调试日志）                     |

---

## 9. 项目结构（建议）

```
app/
 └─ src/main/java/…/tongue
    ├─ ui/
    │   ├─ home/         # 拍摄/上传页
    │   ├─ result/       # 结果页
    │   ├─ history/      # 列表与详情
    │   ├─ settings/
    │   └─ components/   # 通用Compose组件
    ├─ data/
    │   ├─ remote/       # Retrofit API、DTO
    │   ├─ local/        # Room 实体与DAO
    │   └─ repo/         # Repository（聚合数据源）
    ├─ domain/
    │   ├─ model/        # 业务模型（Report/Features等）
    │   └─ usecase/      # 用例（AnalyzeImage、GetHistory）
    ├─ camera/           # CameraX 封装、质量评分
    ├─ viewmodel/        # 各页面VM（State + Event）
    ├─ utils/            # 扩展、权限、格式化
    └─ App.kt            # Application/DI入口
```

---

## 10. 可视稿与文案（要点）

* 结果页卡片标题：**“舌象要点”“体质倾向”“生活方式建议”“可解释性”**
* 水印/警示：**“非医疗诊断，仅供健康科普参考”**
* 提示文案（质量差）：

    * “请在自然光或明亮环境拍摄”
    * “请稳住手机，避免抖动”
    * “保持与镜头约 15–20cm 距离”

---

## 11. 测试与验收标准

* 功能测试：各流程可达、无致命崩溃
* 异常测试：无网/弱网、权限拒绝、后端 4xx/5xx
* 性能：指标达标（见 §6）
* 可访问性：字号放大不破版；重要信息有文本说明（不要只靠颜色）
* 隐私：未同意时不上传；撤回后清理未上云素材
* 兼容性：Android 7–15 常见机型抽测

---

## 12. 开发计划（建议）

* **W1–W2**：项目脚手架、导航、设置页、协议与权限流
* **W3**：CameraX 采集与质量评分、相册选择
* **W4**：Retrofit 接入后端 `/analyze`、结果页 UI
* **W5**：历史/详情 + Room 缓存、导出/分享
* **W6**：边界与异常处理、性能优化、测试与打包

---

## 13. 对后端/AI 的依赖清单（前端角度）

* `/analyze` 请求/响应契约最终版（字段名、可空性、错误码）
* 图片上传方式：multipart（文件名、字段名）、或先传到对象存储再传 URL
* 热区图生成策略与 URL 有效期（是否私有签名）
* 历史分页参数（page/pageSize 或 cursor-based）
* 体质/舌象枚举字典（稳定、可本地缓存）

---

如果你愿意，我可以把 **Retrofit 接口、DTO、Compose 结果页样板代码**直接给你一套最小可运行片段；或者先给你 **CameraX + 拍照 + 质量评分** 的示例，帮你把第一条链路跑通。
