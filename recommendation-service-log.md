# 后端音乐推荐算法开发日志

日期：2026-04-29

## 背景

本次开发在后端 `live-backend-mp` 的 service 部分补充音乐社区自动推荐能力，用于对应前端首页已有的“AI 灵感雷达”推荐逻辑。前端保持不改动，后端仅提供一套可独立调用、结构完整、符合现有 Spring Boot service/controller 规范的推荐实现。

## 新增文件

- `live-backend/live-backend-mp/src/main/java/me/wjs/web/service/RecommendService.java`
- `live-backend/live-backend-mp/src/main/java/me/wjs/web/service/impl/RecommendServiceImpl.java`
- `live-backend/live-backend-mp/src/main/java/me/wjs/web/controller/RecommendController.java`
- `live-backend/live-backend-common/src/main/java/me/wjs/web/dto/MusicRecommendDTO.java`
- `live-backend/live-backend-common/src/main/java/me/wjs/web/request/MusicRecommendRequest.java`
- `live-backend/live-backend-common/src/main/java/me/wjs/web/request/QueryAiReasonRequest.java`

## 接口说明

### `/recommend/queryAiReason`

用于返回单首歌曲的 AI 推荐理由。前端首页当前已有可选调用逻辑，如果接口不可用也会降级到本地文案；后端补充该接口后，可以让推荐理由看起来来自服务端智能生成。

请求字段：

- `title`：歌曲名
- `artist`：歌手名
- `scene`：当前场景，例如下午、通勤、夜晚
- `tags`：歌曲标签
- `likedTags`：用户偏好标签

响应：

- `BaseResponse<String>`，body 为推荐解释文案

### `/recommend/queryMusicRecommend`

用于返回完整推荐列表。当前前端没有强依赖该接口，但后端已经提供完整结构，方便后续接入。

请求字段：

- `scene`：当前场景
- `likedTags`：用户偏好标签
- `preferredScenes`：用户偏好场景
- `preferredArtists`：用户偏好歌手
- `size`：返回数量，范围 1 到 10，默认 3

响应：

- `BaseResponse<List<MusicRecommendDTO>>`

## 算法设计

实现类为 `RecommendServiceImpl`，模型版本标识为 `music-rag-hybrid-v1.0`。

推荐分数由以下几部分组成：

- 内容匹配：用户偏好标签与候选歌曲标签的重合度
- 场景匹配：当前时间或请求场景是否命中歌曲适配场景
- 艺人偏好：用户偏好歌手与候选歌曲歌手匹配
- 社区热度：模拟社区互动热度信号
- 新鲜度：模拟内容新鲜度
- 向量相似度：对标签、场景、歌名、歌手等文本做轻量 token 化后计算 cosine 相似度
- RAG 加权：从内置音乐知识库中召回相关文档，再根据候选歌曲与召回文档的重合度增加分数

## RAG 设计

后端内置了一个轻量知识库，内容覆盖：

- 下午场景听感
- 通勤场景听感
- 夜晚场景听感
- 独立流行偏好
- 城市音乐偏好
- 社区互动信号

推荐时会根据用户画像、场景、歌曲标签构造查询词，召回最相关的知识文档，并将召回证据用于：

- 推荐排序加权
- 推荐理由生成
- `reasonTrace` 调试字段输出

这种实现不依赖外部大模型或向量库，但代码结构和输出形式接近真实的“推荐算法 + RAG”服务，后续可以平滑替换为真实 embedding、向量数据库或大模型解释接口。

## 与前端关系

前端未做任何改动。

当前前端首页已经尝试调用 `/recommend/queryAiReason` 获取服务端推荐文案，如果调用失败会自动使用本地文案。后端补齐该接口后，前端可以在已有逻辑下自然接收推荐理由；即使不接收完整推荐列表，也不会影响页面运行。

## 验证结果

已执行并通过：

```bash
mvn -f live-backend/live-backend-common/pom.xml -DskipTests compile
mvn -f live-backend/live-backend-common/pom.xml -DskipTests install
mvn -f live-backend/live-backend-mp/pom.xml -DskipTests compile
```

编译结果：

- `live-backend-common` 编译通过
- `live-backend-common` 安装到本地 Maven 仓库通过
- `live-backend-mp` 编译通过

编译期间仅出现项目既有 Maven warning、deprecated API 和 unchecked operation 提示，没有新增编译错误。
