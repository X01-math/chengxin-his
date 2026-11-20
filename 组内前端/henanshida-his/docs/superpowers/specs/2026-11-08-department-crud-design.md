# 科室增删改查最简实现设计

日期：2026-11-08

## 目标

在现有 Vue 3 + Element Plus 前端和 Spring Boot + MyBatis-Flex 后端基础上，以最少改动补齐科室的新增、删除、编辑和分页查询功能。不引入统一响应封装、权限、批量删除或其他额外模块。

## 后端

沿用 `SysDeptController` 已有接口和原始返回值：

| 功能 | 方法与路径 | 参数 | 返回值 |
| --- | --- | --- | --- |
| 分页查询 | `GET /sysDept/list` | `pageNo`、`pageSize`、可选 `name` | `Page<SysDept>` |
| 查询详情 | `GET /sysDept/getInfo/{id}` | 路径参数 `id` | `SysDept` |
| 新增 | `POST /sysDept/save` | JSON 格式的 `SysDept` | `boolean` |
| 编辑 | `PUT /sysDept/update` | JSON 格式且包含 `id` 的 `SysDept` | `boolean` |
| 删除 | `DELETE /sysDept/remove/{id}` | 路径参数 `id` | `boolean` |

分页查询在 `name` 非空时按 `dept_name` 模糊匹配，否则查询全部。删除采用物理删除。创建和修改日期时间继续由数据库默认值及触发器维护，不修改表结构。

## 前端

继续使用 `src/views/system/dept/index.vue` 和 `editor.vue`，不新增 UI 框架或复杂状态管理。

- 列表页保留名称搜索、分页和添加弹窗，直接读取后端 `Page` 中的 `records`、`totalPage`、`totalRow`。
- 表格增加“操作”列，提供编辑和删除按钮。
- 添加与编辑共用弹窗表单；新增时清空表单，编辑时通过详情接口回填。
- 新增和编辑均使用 JSON 请求体，保存成功后关闭弹窗并刷新列表。
- 删除前使用 `ElMessageBox` 二次确认，删除成功后刷新列表。
- 表单保留科室名称、科室编码、科室类别，并增加启用状态；名称、编码和类别使用必填校验。
- 请求失败或后端返回 `false` 时使用 `ElMessage` 提示，不建立新的异常处理体系。

## 验证

1. 后端执行 Maven 编译或打包，确认模块编译通过。
2. 前端执行 `npm run build`，确认 Vue 构建通过。
3. 数据库和后端可连接时，通过页面验证名称查询、分页、新增、编辑回显与保存、删除确认及列表刷新；无法连接时明确说明未执行运行时验证。
