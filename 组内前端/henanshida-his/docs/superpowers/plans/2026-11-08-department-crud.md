# 科室增删改查 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在现有前后端工程中，以最少改动实现科室名称查询、分页、新增、编辑回显与保存、二次确认删除。

**Architecture:** 后端保留原始 `Page`、`SysDept` 和 `boolean` 响应，只在服务层增加带名称条件的分页方法。前端保留现有两个 Vue 文件，由列表页管理查询、分页、弹窗和删除，由编辑组件负责详情回填、表单校验及新增/更新请求。按用户要求，不执行任何新的 Git 提交或推送。

**Tech Stack:** Java 21 编译目标、Spring Boot 3.5、MyBatis-Flex、JUnit 5、MockMvc；Vue 3、Element Plus、Axios、Vite。

---

## 文件结构

后端仓库：`D:\Java-project\henanshidaparent`

- 修改 `sysmanager/pom.xml`：加入 Spring Boot 测试依赖。
- 新建 `sysmanager/src/test/java/com/neuedu/controller/SysDeptControllerTest.java`：验证分页参数、JSON 新增/更新、详情和删除接口。
- 修改 `sysmanager/src/main/java/com/neuedu/service/SysDeptService.java`：声明按名称分页的方法。
- 修改 `sysmanager/src/main/java/com/neuedu/service/impl/SysDeptServiceImpl.java`：构造安全的模糊查询条件。
- 修改 `sysmanager/src/main/java/com/neuedu/controller/SysDeptController.java`：接收 `name` 并调用服务层分页方法。

前端仓库：`C:\Users\1\Desktop\VueCode\henanshida-his`

- 修改 `src/views/system/dept/index.vue`：适配原始分页响应，增加编辑、删除和保存后刷新。
- 修改 `src/views/system/dept/editor.vue`：复用添加表单完成详情回填、必填校验、新增与更新。

### Task 1: 先建立后端接口测试

**Files:**
- Modify: `D:\Java-project\henanshidaparent\sysmanager\pom.xml`
- Create: `D:\Java-project\henanshidaparent\sysmanager\src\test\java\com\neuedu\controller\SysDeptControllerTest.java`

- [ ] **Step 1: 加入测试依赖**

在 `sysmanager/pom.xml` 的 `dependencies` 中、Lombok 依赖之后加入：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 2: 写入接口测试，其中分页测试会因新方法不存在而失败**

创建 `SysDeptControllerTest.java`，完整内容如下：

```java
package com.neuedu.controller;

import com.mybatisflex.core.paginate.Page;
import com.neuedu.demo.MainBoard;
import com.neuedu.entity.SysDept;
import com.neuedu.service.SysDeptService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SysDeptController.class)
class SysDeptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SysDeptService sysDeptService;

    @MockitoBean
    private MainBoard mainBoard;

    @Test
    void listDelegatesPaginationAndNameToService() throws Exception {
        when(sysDeptService.pageByName(1, 10, "心内")).thenReturn(Page.of(1, 10));

        mockMvc.perform(get("/sysDept/list")
                        .param("pageNo", "1")
                        .param("pageSize", "10")
                        .param("name", "心内"))
                .andExpect(status().isOk());

        verify(sysDeptService).pageByName(1, 10, "心内");
    }

    @Test
    void saveAcceptsJsonAndReturnsTrue() throws Exception {
        when(sysDeptService.save(any(SysDept.class))).thenReturn(true);

        mockMvc.perform(post("/sysDept/save")
                        .contentType("application/json")
                        .content("{\"deptName\":\"测试科\",\"deptCode\":\"TEST\",\"deptType\":\"1\",\"enabled\":true}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(sysDeptService).save(argThat(dept ->
                "测试科".equals(dept.getDeptName()) && "TEST".equals(dept.getDeptCode())));
    }

    @Test
    void updateAcceptsJsonAndReturnsTrue() throws Exception {
        when(sysDeptService.updateById(any(SysDept.class))).thenReturn(true);

        mockMvc.perform(put("/sysDept/update")
                        .contentType("application/json")
                        .content("{\"id\":1,\"deptName\":\"心内科\",\"deptCode\":\"CARDIO\",\"deptType\":\"1\",\"enabled\":true}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(sysDeptService).updateById(argThat(dept -> Long.valueOf(1L).equals(dept.getId())));
    }

    @Test
    void getInfoReturnsDepartment() throws Exception {
        SysDept dept = SysDept.builder().id(1L).deptName("心内科").build();
        when(sysDeptService.getById(1L)).thenReturn(dept);

        mockMvc.perform(get("/sysDept/getInfo/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.deptName").value("心内科"));
    }

    @Test
    void removeReturnsTrue() throws Exception {
        when(sysDeptService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/sysDept/remove/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(sysDeptService).removeById(1L);
    }
}
```

- [ ] **Step 3: 运行测试并确认分页方法缺失**

在后端仓库根目录运行：

```bash
mvn -pl sysmanager test -Dtest=SysDeptControllerTest
```

预期：测试编译失败，错误指出 `SysDeptService` 不存在 `pageByName(int, int, String)` 方法。若先出现环境或依赖错误，先按实际错误修复构建环境，再确认目标失败。

### Task 2: 实现名称模糊分页并接通现有接口

**Files:**
- Modify: `D:\Java-project\henanshidaparent\sysmanager\src\main\java\com\neuedu\service\SysDeptService.java`
- Modify: `D:\Java-project\henanshidaparent\sysmanager\src\main\java\com\neuedu\service\impl\SysDeptServiceImpl.java`
- Modify: `D:\Java-project\henanshidaparent\sysmanager\src\main\java\com\neuedu\controller\SysDeptController.java:81-84`

- [ ] **Step 1: 在服务接口中声明分页方法**

保留现有包、注释和继承关系，在 `SysDeptService` 中增加 `Page` 导入及方法：

```java
import com.mybatisflex.core.paginate.Page;
```

```java
Page<SysDept> pageByName(Integer pageNo, Integer pageSize, String name);
```

- [ ] **Step 2: 在服务实现中完成参数绑定模糊查询**

将 `SysDeptServiceImpl.java` 完整替换为：

```java
package com.neuedu.service.impl;

import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.neuedu.entity.SysDept;
import com.neuedu.mapper.SysDeptMapper;
import com.neuedu.service.SysDeptService;
import org.springframework.stereotype.Service;

/**
 * 科室表 服务层实现。
 *
 * @author wangyu
 * @since 2026-11-02
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public Page<SysDept> pageByName(Integer pageNo, Integer pageSize, String name) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        if (name != null && !name.isBlank()) {
            queryWrapper.where("dept_name like ?", "%" + name.trim() + "%");
        }
        return page(Page.of(pageNo, pageSize), queryWrapper);
    }
}
```

- [ ] **Step 3: 控制器接收名称并调用新方法**

将 `list` 方法替换为下面的完整方法；保留其他现有接口不变：

```java
@GetMapping("list")
public Page<SysDept> list(Integer pageNo, Integer pageSize, String name) {
    return sysDeptService.pageByName(pageNo, pageSize, name);
}
```

- [ ] **Step 4: 运行全部五个接口测试**

在后端仓库根目录运行：

```bash
mvn -pl sysmanager test -Dtest=SysDeptControllerTest
```

预期：`BUILD SUCCESS`，`Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`。

### Task 3: 补齐科室列表、编辑入口和删除逻辑

**Files:**
- Modify: `C:\Users\1\Desktop\VueCode\henanshida-his\src\views\system\dept\index.vue`

- [ ] **Step 1: 替换列表页为直接消费原始响应的实现**

将 `index.vue` 完整替换为：

```vue
<template>
	<el-space
		v-loading.fullscreen.lock="loading"
		direction="vertical"
		alignment="normal"
		size="large">
		<el-space>
			<el-input style="width: 200px;" v-model="name" placeholder="请输入要查询的科室名称" @keydown.enter.exact="search" />
			<el-button type="primary" plain :icon="Search" @click="search">查询</el-button>
			<el-button type="success" :icon="Plus" plain @click="add">添加</el-button>
		</el-space>
		<el-table :data="data.records" border>
			<el-table-column label="编号" prop="id"></el-table-column>
			<el-table-column label="科室名称" prop="deptName"></el-table-column>
			<el-table-column label="科室编号" prop="deptCode" show-overflow-tooltip></el-table-column>
			<el-table-column label="科室类别">
				<template #default="{ row }">{{ dept_type_dict[row.deptType] }}</template>
			</el-table-column>
			<el-table-column label="状态">
				<template #default="{ row }">
					<el-tag v-if="row.enabled" type="success">启用</el-tag>
					<el-tag v-else type="danger">禁用</el-tag>
				</template>
			</el-table-column>
			<el-table-column label="创建日期" prop="createDate"></el-table-column>
			<el-table-column label="创建时间" prop="createTime"></el-table-column>
			<el-table-column label="修改日期" prop="updateDate"></el-table-column>
			<el-table-column label="修改时间" prop="updateTime"></el-table-column>
			<el-table-column label="操作" width="130" fixed="right">
				<template #default="{ row }">
					<el-button type="primary" link @click="edit(row.id)">编辑</el-button>
					<el-button type="danger" link @click="remove(row)">删除</el-button>
				</template>
			</el-table-column>
		</el-table>
		<el-pagination
			background
			:total="data.totalRow"
			:page-count="data.totalPage"
			:page-size="params.pageSize"
			v-model:current-page="params.pageNo"
			@current-change="getTableData"></el-pagination>
		<el-dialog
			v-model="visible"
			:title="currentId ? '编辑科室' : '添加科室'"
			:close-on-click-modal="false"
			width="500px">
			<dept-editor v-if="visible" :dept-id="currentId" @saved="handleSaved" />
		</el-dialog>
	</el-space>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { _axios } from '@/util/axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import DeptEditor from './editor'

const loading = ref(false)
const visible = ref(false)
const currentId = ref(null)
const name = ref('')
const data = reactive({
	records: [],
	totalPage: 0,
	totalRow: 0
})
const params = reactive({
	pageNo: 1,
	pageSize: 10,
	name: ''
})
const dept_type_dict = {
	'1': '临床科室',
	'2': '行政科室',
	'3': '医技科室'
}

getTableData()

function getTableData() {
	loading.value = true
	_axios.request({
		url: '/sysDept/list',
		method: 'GET',
		params: params
	}).then(response => {
		data.records = response.data.records
		data.totalPage = response.data.totalPage
		data.totalRow = response.data.totalRow
	}).catch(() => {
		ElMessage.error('查询科室失败')
	}).finally(() => {
		loading.value = false
	})
}

function search() {
	params.name = name.value
	params.pageNo = 1
	getTableData()
}

function add() {
	currentId.value = null
	visible.value = true
}

function edit(id) {
	currentId.value = id
	visible.value = true
}

function handleSaved() {
	visible.value = false
	getTableData()
}

async function remove(row) {
	try {
		await ElMessageBox.confirm(`确定删除科室“${row.deptName}”吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning'
		})
	} catch {
		return
	}

	try {
		const response = await _axios.delete(`/sysDept/remove/${row.id}`)
		if (response.data !== true) {
			ElMessage.error('删除失败')
			return
		}
		ElMessage.success('删除成功')
		getTableData()
	} catch {
		ElMessage.error('删除失败')
	}
}
</script>

<style scoped lang="scss">
</style>
```

- [ ] **Step 2: 检查列表页语法**

在前端仓库运行：

```bash
npm run build
```

预期：Vite 能完成构建。此时添加表单仍使用旧请求，下一步会修正；不要在此时把构建通过当作完整功能验证。

### Task 4: 复用表单完成新增和编辑

**Files:**
- Modify: `C:\Users\1\Desktop\VueCode\henanshida-his\src\views\system\dept\editor.vue`

- [ ] **Step 1: 写入详情回填、校验和双模式保存逻辑**

将 `editor.vue` 完整替换为：

```vue
<template>
	<el-form ref="formRef" v-loading="loading" :model="wyform" :rules="rules" label-width="80px">
		<el-form-item label="科室名称" prop="deptName">
			<el-input v-model="wyform.deptName" placeholder="请输入科室名称"></el-input>
		</el-form-item>
		<el-form-item label="科室编码" prop="deptCode">
			<el-input v-model="wyform.deptCode" placeholder="请输入科室编码"></el-input>
		</el-form-item>
		<el-form-item label="类别" prop="deptType">
			<el-select v-model="wyform.deptType" placeholder="请选择科室类别">
				<el-option label="临床科室" value="1"></el-option>
				<el-option label="行政科室" value="2"></el-option>
				<el-option label="医技科室" value="3"></el-option>
			</el-select>
		</el-form-item>
		<el-form-item label="状态">
			<el-switch v-model="wyform.enabled" active-text="启用" inactive-text="禁用"></el-switch>
		</el-form-item>
		<el-form-item>
			<el-button type="primary" plain :icon="Save" :loading="saving" @click="save">保存</el-button>
		</el-form-item>
	</el-form>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import Save from '@@/icons/save'
import { _axios } from '@/util/axios'
import { ElMessage } from 'element-plus'

const props = defineProps({
	deptId: {
		type: Number,
		default: null
	}
})
const emit = defineEmits(['saved'])
const formRef = ref()
const wyform = reactive({
	id: null,
	deptName: '',
	deptCode: '',
	deptType: '',
	enabled: true
})
const rules = {
	deptName: [{ required: true, message: '请输入科室名称', trigger: 'blur' }],
	deptCode: [{ required: true, message: '请输入科室编码', trigger: 'blur' }],
	deptType: [{ required: true, message: '请选择科室类别', trigger: 'change' }]
}
const loading = ref(false)
const saving = ref(false)

onMounted(() => {
	if (props.deptId !== null) {
		getInfo()
	}
})

function getInfo() {
	loading.value = true
	_axios.get(`/sysDept/getInfo/${props.deptId}`)
		.then(response => {
			Object.assign(wyform, response.data)
		})
		.catch(() => {
			ElMessage.error('获取科室详情失败')
		})
		.finally(() => {
			loading.value = false
		})
}

async function save() {
	try {
		await formRef.value.validate()
	} catch {
		return
	}

	const isEdit = wyform.id !== null
	const payload = {
		id: wyform.id,
		deptName: wyform.deptName,
		deptCode: wyform.deptCode,
		deptType: wyform.deptType,
		enabled: wyform.enabled
	}
	saving.value = true
	try {
		const response = await _axios.request({
			url: isEdit ? '/sysDept/update' : '/sysDept/save',
			method: isEdit ? 'PUT' : 'POST',
			data: payload
		})
		if (response.data !== true) {
			ElMessage.error('保存失败')
			return
		}
		ElMessage.success(isEdit ? '修改成功' : '添加成功')
		emit('saved')
	} catch {
		ElMessage.error('保存失败')
	} finally {
		saving.value = false
	}
}
</script>

<style scoped lang="scss">
</style>
```

- [ ] **Step 2: 构建整个前端**

在前端仓库运行：

```bash
npm run build
```

预期：出现 `built in`，退出码为 0，无 Vue 模板或 JavaScript 错误。

### Task 5: 构建与实际功能验证

**Files:**
- Verify only；不修改构建产物之外的源文件。

- [ ] **Step 1: 验证后端完整测试与打包**

在后端仓库根目录运行：

```bash
mvn -pl sysmanager -am package
```

预期：五个控制器测试通过，Maven 输出 `BUILD SUCCESS`。若出现已有环境导致的编译问题，记录并修复与当前模块直接相关的问题后重新运行。

- [ ] **Step 2: 检查 PostgreSQL 和后端连通性**

使用现有配置中的数据库 `192.168.2.151:5432/db1`。先测试端口连通性；仅在可连接时启动后端进行 HTTP 验证，不修改数据库配置或密码。

预期：若端口不可达，明确将浏览器/HTTP 运行时验证标记为未执行，不声称功能已经实际操作成功。

- [ ] **Step 3: 可连接时验证完整 CRUD**

后端启动后，通过 `GET /sysDept/list?pageNo=1&pageSize=10` 读取现有数据；新增一个编码唯一的测试科室，按名称查询确认能检索到；用详情接口读取并修改该科室，再次查询确认修改；最后删除该测试科室并确认查询不到。

预期：新增、详情、更新返回预期数据或 `true`，删除返回 `true`，列表名称过滤和分页字段正确。测试数据在验证结束时清理干净。

- [ ] **Step 4: 检查最终工作区且不提交**

分别运行：

```bash
git -C "D:/Java-project/henanshidaparent" status --short
git -C "C:/Users/1/Desktop/VueCode/henanshida-his" status --short
```

预期：只展示本计划涉及的源代码、测试及设计/计划文档改动；不执行 `git add`、`git commit` 或 `git push`。
