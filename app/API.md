一、统一响应与错误码
统一响应包裹类 ApiResponse
字段：code(int)、message(string)、data(任意)、success(boolean)
成功时：code=200，success=true
失败时：success=false，code见错误码说明（可能为枚举内值，也可能是控制器手动写的数字）
HTTP 状态码与业务码关系
大多数控制器失败时也返回 HTTP 200，但 ApiResponse.success=false、code≠200（前端必须以 body.code 和 body.success 判断成败，不能只看 HTTP 状态）
全局异常处理：
参数校验错误：HTTP 400，body.code=400（PARAM_ERROR），message 为“字段: 错误信息; ...”
业务异常 BusinessException：HTTP 200，body.code=具体业务错误码
未捕获异常：HTTP 500，body.code=500（SYSTEM_ERROR）
错误码枚举（common/ErrorCode）
成功：200 操作成功
通用/HTTP 类：
400 参数错误
401 未授权
403 访问被拒绝
404 资源不存在
500 系统内部错误
500 业务处理错误（与系统错误同为500，实际由 message 区分）
503 远程服务错误
用户类：1001 用户不存在、1002 认证信息无效、1003 用户已存在、1004 登录失败
文件类：2001 上传失败、2002 类型不支持、2003 超出大小限制、2004 文件不存在、2005 删除失败
业务类：3001 舌象图片不存在、3002 无权访问该图片、3101 报告不存在、3102 权限不足
AI 服务类：4001 AI 服务超时、4002 AI 分析失败
注意：AiController 里还有手写的错误码数字（如 5001），不在枚举内，前端仍需按 code 判断并提示 message
二、认证与请求头
除以下路径外，其余接口均需要 JWT 鉴权：
免鉴权：/api/auth/、/api/compliance/、/uploads/**
请求头
需要鉴权的接口：Authorization: Bearer <token></token>
登录/匿名登录响应
LoginResponse：token(string), userId(long), username(string), role(string), expiresIn(long，秒)
三、接口清单与数据结构
认证
POST /api/auth/register（免鉴权）
请求：RegisterRequest { username, password }
响应：ApiResponse<void> 成功 message="注册成功"</void>
POST /api/auth/login（免鉴权）
请求：LoginRequest { username, password }
响应：ApiResponse<loginresponse>
LoginResponse { token, userId, username, role, expiresIn }
</loginresponse>
POST /api/auth/anonymous（免鉴权）
请求：无
响应：ApiResponse<loginresponse>（匿名 token）</loginresponse>
合规
GET /api/compliance/disclaimer（免鉴权）
请求：无
响应：ApiResponse<string>（免责声明文案）</string>
POST /api/compliance/consent（免鉴权，支持匿名记录）
请求：ConsentRequest { consentType, version, accepted:boolean }
响应：ApiResponse<void> 成功 message="同意记录已保存"</void>
备注：若带 Authorization，会记录 userId；否则 userId=null，同时记录客户端 IP
舌象图片
POST /api/tongue/upload（需鉴权，multipart/form-data）
请求：表单字段 file（文件）
响应：ApiResponse<uploadresultdto>
UploadResultDTO { id, objectUrl, originalName, uploadedAt, fileSize, contentType }
</uploadresultdto>
GET /api/tongue/images（需鉴权）
查询参数：page(int, 默认0)，size(int, 默认10)
响应：ApiResponse<Page<tongueimage>>
Page 为 Spring Data 分页结构，含 content[], totalElements, totalPages, number, size, sort, first, last 等
TongueImage { id, userId, objectUrl, originalName, hash, fileSize, uploadedAt }
</tongueimage>
GET /api/tongue/images/{id}（需鉴权）
响应：ApiResponse<tongueimage></tongueimage>
若非本人资源：ApiResponse.error("无权访问该图片")，code 可能为 3002 或默认 500，依实现分支而定
DELETE /api/tongue/images/{id}（需鉴权）
响应：ApiResponse<void> 成功 message="图片删除成功"</void>
GET /api/tongue/stats（需鉴权）
响应：ApiResponse<{ totalImages: long, totalPages: long }>
AI 分析
POST /api/ai/analyze（需鉴权）
请求：AiAnalyzeRequest
{ imageId, imageUrl?, imageBase64?, requestId?, options?: Map<string, any> }
目前后端实际仅使用 imageId 和鉴权用户 id，内部生成 Report 并返回 ReportDTO
响应：ApiResponse<reportdto>
ReportDTO { id, userId, tongueImageId, bodyType, confidence, suggestions[], heatmapUrl, pdfUrl, status, modelVersion, createdAt, updatedAt }
</reportdto>
失败可能返回：
code=5001, message="AI服务响应超时，请稍后再试"
code=3002, message="图片不存在或无权访问"
code=3001/或“无权限访问该资源”
code=5000, message="AI分析服务暂时不可用，请稍后再试"
GET /api/ai/analyze/{requestId}/status（需鉴权）
当前总是返回：ApiResponse<string> data="COMPLETED"</string>
报告
GET /api/report/{id}（需鉴权）
响应：ApiResponse<reportdto></reportdto>
GET /api/report/list（需鉴权）
查询参数：page(默认0, 最小0)、size(默认20, 1~100)
响应：ApiResponse<Page<reportdto>></reportdto>
GET /api/report/{id}/pdf（需鉴权）
响应：HTTP 200，Content-Type: application/pdf，直接返回二进制 PDF（非 ApiResponse 包裹）
Content-Disposition: attachment; filename=report-{id}.pdf
四、数据模型要点（前端使用）
ReportDTO
id(long), userId(long), tongueImageId(long)
bodyType(string), confidence(number), suggestions(array of string)
heatmapUrl(string | null), pdfUrl(string | null), status(string)
modelVersion(string | null)
createdAt(string, ISO-8601), updatedAt(string, ISO-8601)
TongueImage
id(long), userId(long)
objectUrl(string) 文件可访问地址（MinIO 或本地 /uploads/** 映射）
originalName(string), hash(string | null), fileSize(long | null)
uploadedAt(string, ISO-8601)
LoginResponse
token(string), userId(long), username(string), role(string), expiresIn(long, 秒)
UploadResultDTO
id(long), objectUrl(string), originalName(string), uploadedAt(string), fileSize(long), contentType(string)
ConsentRequest
consentType(string), version(string), accepted(boolean)
AiAnalyzeRequest
imageId(long) 必填（当前实现）
imageUrl(string) 可选
imageBase64(string) 可选
requestId(string) 可选
options(object) 可选
五、存储与访问 URL 说明
本地存储时（storage.type=local）：
Web 静态映射：/uploads/** → 本地目录 storage.local.base-path（默认 ./uploads）
外网访问基址：storage.local.base-url（默认 http://localhost:8080/uploads）
MinIO 存储时（storage.type=minio，默认配置）：
通过配置 storage.minio.base-url 暴露对象访问 URL
UploadResultDTO.objectUrl 与 TongueImage.objectUrl 已是可访问地址，前端直接展示即可
六、与需求文档差异点（重要）
统一响应的成功 code 在实现中是 200，而非需求文档中的 0；请以实际实现为准
错误码既有枚举（1000/2000/3000/4000 等），也有控制器内手写数字（如 5001、5000）；前端以 code 和 message 为准
/api/compliance/consent 实际免鉴权，且允许匿名记录（代码允许 authentication 为空）
POST /api/ai/analyze 目前同步返回 ReportDTO，未返回 AiResultDTO；若后续开放可解释性/异步，将再扩展
七、前端对接建议
成功判断：if (resp.success === true && resp.code === 200)
失败提示：统一读取 resp.message；容错支持 code 400/401/403/404/500/100x/200x/300x/400x/500x
认证头：所有需要鉴权的接口必须带 Authorization: Bearer <token></token>
上传：Content-Type multipart/form-data，字段名 file
分页：后端返回的是 Spring Data Page，请使用 content 数组渲染列表，并使用 totalElements/totalPages/number/size 做分页
PDF 下载：直接发起文件下载（非 ApiResponse），可用 a 标签或 fetch/blob 处理
AI 分析：先上传得到 imageId，再调用 /api/ai/analyze 仅传 imageId 即可
