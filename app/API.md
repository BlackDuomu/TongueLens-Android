全局约定
基础路径: /api
返回包装: ApiResponse<t>，字段 code/message/data；成功通常为 code=0, message="OK"。</t>
静态资源: /uploads/** 映射到本地上传目录（application.yml 的 storage.local.base-path，默认 ./uploads）。
鉴权与安全
JwtTokenProvider 提供 HS256 JWT 生成，subject=用户ID，包含 username/role，过期时间由配置 jwt.expire-minutes 决定，Authorization: Bearer <token>。</token>
目前 SecurityConfig 放开了所有请求 anyRequest().permitAll()，控制器多数通过 Authentication 获取 userId 并假定已鉴权；实际部署需接入JWT校验过滤器，否则未携带鉴权可能导致认证对象为空（例如 Tongue/Report/AI 接口）。
认证 AuthController (/api/auth)
POST /api/auth/register
功能: 用户注册。
请求体: { username, password }
响应: ApiResponse<string>，"注册成功"</string>
鉴权: 无需
POST /api/auth/login
功能: 登录并获取JWT。
请求体: { username, password }
响应: ApiResponse<loginresponse>
LoginResponse 字段: token, userId, username, role, expiresIn
</loginresponse>
鉴权: 无需
POST /api/auth/anonymous
功能: 匿名登录，生成匿名凭证。
请求体: 无
响应: ApiResponse<loginresponse></loginresponse>
鉴权: 无需
AI分析 AiController (/api/ai)
POST /api/ai/analyze
功能: 触发AI分析并生成报告（当前实现为同步，直接返回报告）。
请求体: AiAnalyzeRequest 可选字段
imageId 或 imageUrl 或 imageBase64（三选一用于定位图片）
requestId（可选）; options（Map，扩展参数）
响应: ApiResponse<reportdto>（生成的报告）
常见错误返回（仍包在ApiResponse中，HTTP 200）:
5001: AI服务响应超时
3002: 图片不存在或无权访问
3001: 无权限访问
5000: 服务暂不可用
</reportdto>
鉴权: 预期需要（从 Authentication 读取 userId）
GET /api/ai/analyze/{requestId}/status
功能: 查询分析状态（预留，当前恒返回 "COMPLETED"）。
路径参数: requestId
响应: ApiResponse<string>，"COMPLETED"</string>
鉴权: 预期需要
舌象图片 TongueController (/api/tongue)
POST /api/tongue/upload
功能: 上传舌象图片。
请求: multipart/form-data，字段 file（图片文件）
响应: ApiResponse<uploadresultdto>
UploadResultDTO 字段: imageId, objectUrl, originalName, fileSize, uploadedAt
</uploadresultdto>
鉴权: 预期需要（从 Authentication 读取 userId）
GET /api/tongue/list
功能: 分页获取当前用户图片列表，按 uploadedAt 倒序。
查询参数: page(默认0, ≥0), size(默认20, 1-100)
响应: ApiResponse<Page<tongueimage>>
Page 结构为 Spring Data 标准分页（content/totalElements/totalPages/size/number 等）
TongueImage 字段: id, userId, objectUrl, originalName, hash, fileSize, uploadedAt
</tongueimage>
鉴权: 预期需要
GET /api/tongue/{id}
功能: 获取指定图片详情。
路径参数: id
响应: ApiResponse<tongueimage></tongueimage>
权限: 仅限图片所属用户；否则返回 HTTP 403 + ApiResponse{ code=3001, message="无权访问该资源" }
鉴权: 预期需要
报告 ReportController (/api/report)
GET /api/report/{id}
功能: 获取报告详情（限定为当前用户）。
路径参数: id
响应: ApiResponse<reportdto>
ReportDTO 字段: id, userId, tongueImageId, bodyType, confidence, suggestions[], heatmapUrl, pdfUrl, status, modelVersion, createdAt, updatedAt
</reportdto>
鉴权: 预期需要
GET /api/report/list
功能: 分页获取当前用户报告列表，按 createdAt 倒序。
查询参数: page(默认0), size(默认20)
响应: ApiResponse<Page<reportdto>></reportdto>
鉴权: 预期需要
GET /api/report/{id}/pdf
功能: 下载PDF报告。
路径参数: id
响应: application/pdf（二进制），含 Content-Disposition: attachment; filename=report-{id}.pdf
鉴权: 预期需要
合规 ComplianceController (/api/compliance)
GET /api/compliance/disclaimer
功能: 获取免责声明文本。
响应: ApiResponse<string></string>
鉴权: 无需
POST /api/compliance/consent
功能: 记录用户同意授权，含IP。
请求体: ConsentRequest
字段: consentType, version, accepted(Boolean)
响应: ApiResponse<string>，"同意记录已保存"</string>
鉴权: 预期需要（记录 userId），若缺失会以 null 记录
GET /api/compliance/consent/history
功能: 查询用户同意历史（当前占位，返回待实现）。
响应: ApiResponse<object>，"用户同意记录查询功能待实现"
鉴权: 预期需要
请求/响应数据模型摘要
LoginRequest: username, password
RegisterRequest: username, password
LoginResponse: token, userId, username, role, expiresIn
AiAnalyzeRequest: imageId | imageUrl | imageBase64（三择一），requestId，options(Map)
UploadResultDTO: imageId, objectUrl, originalName, fileSize, uploadedAt
ReportDTO: id, userId, tongueImageId, bodyType, confidence, suggestions[], heatmapUrl, pdfUrl, status, modelVersion, createdAt, updatedAt
TongueImage: id, userId, objectUrl, originalName, hash, fileSize, uploadedAt
ConsentRequest: consentType, version, accepted
使用要点与注意
成功响应统一为 ApiResponse{ code:0, message:"OK", data:... }；部分错误虽为业务错误，也以HTTP 200返回（见 AI 分析）。
图片与报告列表采用标准分页，前端需解析 Page 对象字段。
静态资源如图片热力图与原图可通过返回的 objectUrl/heatmapUrl 直接访问（受 /uploads/** 静态映射）。
实际鉴权建议：前端在多数业务接口请求头添加 Authorization: Bearer <token>；后端需补充JWT校验过滤器以避免 Authentication 为空导致的错误。</token>
如需，我可以补充每个接口的最小示例请求与典型响应字段对照，或导出为可读的OpenAPI描述。
</object>