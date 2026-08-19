# CRM项目Skill技能库，输入触发关键词即可调用
## Skill‑1：读取现有数据表
触发关键词：【读取现有数据表】
能力：读取项目提供MySQL建表SQL，生成Entity、DTO、VO。

## Skill‑2：Java后端CRUD生成技能
触发关键词：【生成XX模块后端CRUD】
输出：Entity、DTO、VO、Controller、Service接口+Impl、Mapper、MyBatis XML、分页、参数校验。

## Skill‑3：JWT鉴权全套组件生成
触发关键词：【生成JWT鉴权组件】
输出：JwtUtil、LoginInterceptor登录拦截器、CORS跨域配置、GlobalExceptionHandler全局异常处理器，配置好白名单。

## Skill‑4：Vue3页面生成技能
触发关键词：【生成XX前端页面】
输出：完整SFC Vue代码，表单校验、防抖、弹窗重置逻辑，axios接口封装；禁止生成用户管理页面。

## Skill‑5：Python FastAPI RAG服务生成技能
触发关键词：【生成FastAPI‑RAG服务】
输入：业务需求；
输出：FastAPI主程序、LangChain RAG检索逻辑、Redis‑Stack向量库配置、SSE流式接口、知识库文档入库接口、requirements.txt、docker‑compose.yml。

## Skill‑6：SpringBoot SSE代理转发技能
触发关键词：【生成SSE代理接口】
输出：SpringBoot SseEmitter Controller，WebClient调用Python FastAPI的SSE流；token鉴权，异常处理，流转发逻辑。

## Skill‑7：模块bug检查修复
触发关键词：【检查当前模块bug】
能力：检查分层、命名规范、MyBatis、拦截器、SSE流异常处理，输出问题点+修复代码。

## Skill‑8：输出测试用例
触发关键词：【生成本模块测试用例】
输出接口入参、预期返回结果，可用于Postman测试。