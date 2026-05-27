<template>
  <div class="tasks-container">
    <!-- 返回主页按钮 -->
    <div class="back-home">
      <el-button
        type="text"
        size="large"
        @click="$router.push('/')"
        class="back-button"
      >
        <el-icon class="back-icon"><ArrowLeft /></el-icon>
        返回主页
      </el-button>
    </div>

    <!-- 测试环境提示 -->
    <!-- <div v-if="isTestEnv" class="test-env-indicator">
      <el-alert
        title="测试环境"
        description="当前处于测试环境，所有操作都使用模拟数据，可以自由测试所有功能"
        type="warning"
        :closable="false"
        show-icon
      />
    </div> -->

    <div class="page-header">
      <h1>任务管理中心</h1>
      <div class="header-divider"></div>
    </div>

    <div class="tasks-content">
      <div class="tasks-filter">
        <div class="filter-header">
          <h3>任务筛选</h3>
          <el-button type="primary" link @click="refreshTasks">
            刷新列表
            <el-icon class="refresh-icon" :class="{ rotating: isRefreshing }"
              ><Refresh
            /></el-icon>
          </el-button>
        </div>

        <el-form :inline="true" :model="filterForm" class="filter-form">
          <!-- 现有筛选项 -->
          <el-form-item label="任务类型" class="filter-item">
            <el-select
              v-model="filterForm.type"
              placeholder="全部类型"
              clearable
              class="filter-select"
              popper-class="filter-dropdown"
            >
              <el-option label="分割任务" value="segmentation" />
              <el-option label="分类任务" value="classification" />
              <el-option label="检测任务" value="detection" />
            </el-select>
          </el-form-item>

          <el-form-item label="任务状态" class="filter-item">
            <el-select
              v-model="filterForm.status"
              placeholder="全部状态"
              clearable
              class="filter-select"
              popper-class="filter-dropdown"
            >
              <el-option label="等待中" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已完成" value="completed" />
              <el-option label="失败" value="failed" />
            </el-select>
          </el-form-item>

          <!-- 添加模型筛选 -->
          <el-form-item label="使用模型" class="filter-item">
            <el-select
              v-model="filterForm.modelName"
              placeholder="全部模型"
              clearable
              class="filter-select"
              popper-class="filter-dropdown"
            >
              <el-option label="nnUNet" value="nnUNet" />
              <el-option label="segformer" value="segformer" />
              <el-option label="unet" value="unet" />
            </el-select>
          </el-form-item>

          <el-form-item label="创建日期" class="filter-item">
            <el-date-picker
              v-model="filterForm.date"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="applyFilter">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-divider />

      <!-- 在列表头部和表格之间添加 -->
      <div v-if="hasActiveFilters" class="active-filters">
        <span class="filter-label">当前筛选:</span>
        <el-tag 
          v-if="filterForm.type" 
          closable 
          @close="filterForm.type = ''; applyFilter()"
          size="small"
          class="filter-tag"
        >
          任务类型: {{ getTaskTypeText(filterForm.type) }}
        </el-tag>
        <el-tag 
          v-if="filterForm.status" 
          closable 
          @close="filterForm.status = ''; applyFilter()"
          size="small"
          class="filter-tag"
        >
          状态: {{ getTaskStatusText(filterForm.status) }}
        </el-tag>
        <el-tag 
          v-if="filterForm.modelName" 
          closable 
          @close="filterForm.modelName = ''; applyFilter()"
          size="small"
          class="filter-tag"
        >
          模型: {{ filterForm.modelName }}
        </el-tag>
        <el-tag 
          v-if="filterForm.date && filterForm.date.length === 2" 
          closable 
          @close="filterForm.date = []; applyFilter()"
          size="small"
          class="filter-tag"
        >
          日期: {{ filterForm.date[0] }} 至 {{ filterForm.date[1] }}
        </el-tag>
      </div>

      <!-- 任务列表 -->
      <div class="tasks-list">
        <div class="list-header">
          <h3>任务列表</h3>
          <div class="list-actions">
            <el-dropdown @command="handleBatchCommand">
              <el-button type="primary" plain>
                批量操作 <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    command="download"
                    :disabled="!hasSelectedCompletedTasks"
                    >批量下载结果</el-dropdown-item
                  >
                  <el-dropdown-item
                    command="delete"
                    :disabled="!hasSelectedTasks"
                    >批量删除任务</el-dropdown-item
                  >
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <el-table
          v-loading="loading"
          :data="tasksList"
          style="width: 100%"
          @selection-change="handleSelectionChange"
          @sort-change="handleSortChange"
          :default-sort="{ prop: 'createdAt', order: 'descending' }"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column
            label="任务ID"
            prop="id"
            width="100"
            sortable="custom"
          />
          <el-table-column
            label="任务名称"
            prop="name"
            show-overflow-tooltip
            sortable="custom"
            min-width="120"
          />
          <el-table-column
            label="任务类型"
            width="120"
            prop="type"
            sortable="custom"
          >
            <template #default="scope">
              <el-tag :type="getTaskTypeTag(scope.row.type)">
                {{ getTaskTypeText(scope.row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            label="文件数量"
            prop="fileCount"
            width="120"
            align="center"
            sortable="custom"
          />
          <el-table-column
            label="创建时间"
            prop="createdAt"
            width="180"
            sortable="custom"
          />
          <el-table-column label="状态" width="120">
            <template #default="scope">
              <el-tooltip
                :content="
                  scope.row.status === 'failed'
                    ? scope.row.errorMessage
                    : scope.row.status === 'processing'
                    ? `进度：${scope.row.progress}%`
                    : ''
                "
                :disabled="
                  scope.row.status !== 'failed' &&
                  scope.row.status !== 'processing'
                "
                placement="top"
              >
                <div class="status-cell">
                  <el-tag
                    :type="getTaskStatusTag(scope.row.status)"
                    :effect="
                      scope.row.status === 'processing' ? 'dark' : 'light'
                    "
                  >
                    {{ getTaskStatusText(scope.row.status) }}
                  </el-tag>

                  <div
                    v-if="scope.row.status === 'processing'"
                    class="progress-mini-wrapper"
                  >
                    <div
                      class="progress-mini-bar"
                      :style="{ width: `${scope.row.progress}%` }"
                      :class="getProgressClass(scope.row.progress)"
                    ></div>
                  </div>
                </div>
              </el-tooltip>
            </template>
          </el-table-column>

          <!-- 在createdAt列后添加模型名称列 -->
          <el-table-column
            label="使用模型"
            prop="model"
            width="120"
            sortable="custom"
          >
            <template #default="scope">
              <el-tag 
                type="info" 
                effect="plain"
                class="model-tag"
                @click="filterByModel(scope.row.model)"
              >
                {{ scope.row.model }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="150">
            <template #default="scope">
              <div class="action-buttons">
                <el-tooltip
                  content="查看详情"
                  placement="top"
                  :disabled="scope.row.status === 'pending'"
                >
                  <el-button
                    circle
                    size="small"
                    :icon="Search"
                    @click="viewTaskDetails(scope.row)"
                    :disabled="scope.row.status === 'pending'"
                    type="primary"
                    plain
                  ></el-button>
                </el-tooltip>

                <el-dropdown size="small" trigger="click">
                  <el-button circle size="small" :icon="MoreFilled"></el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item
                        v-if="scope.row.status === 'completed'"
                        @click="downloadResults(scope.row)"
                      >
                        <el-icon><Download /></el-icon> 下载结果
                      </el-dropdown-item>
                      <el-dropdown-item
                        :disabled="scope.row.status === 'processing'"
                        @click="confirmDelete(scope.row.id)"
                        divided
                      >
                        <el-icon><Delete /></el-icon> 删除任务
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:currentPage="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            background
            layout="total, sizes, prev, pager, next, jumper"
            :total="totalTasks"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import {
  ArrowLeft,
  Refresh,
  ArrowDown,
  MoreFilled,
  Download,
  Delete,
  Search,
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
// 导入模拟数据生成函数和请求模块
import { generateMockTasks, getMockTasksApiResponse } from "../service/mockService";
import request from '../service/api/request';

const router = useRouter();
const loading = ref(false);
const isRefreshing = ref(false);
const tasksList = ref([]);
const selectedTasks = ref([]);
const totalTasks = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 添加排序状态变量
const sortBy = ref('createTime'); // 默认按创建时间排序，对应后端字段
const sortOrder = ref('descending'); // 默认降序排列

// 处理排序变化
const handleSortChange = (column) => {
  if (column.prop) {
    // 映射前端列名到后端字段名
    const fieldMap = {
      'id': 'taskId',
      'name': 'taskName',
      'type': 'flag',
      'fileCount': 'taskNum',
      'createdAt': 'createTime',
      'model': 'modelName'
    };
    
    sortBy.value = fieldMap[column.prop] || column.prop;
    sortOrder.value = column.order;
    fetchTasks();
  }
};

// 筛选表单，添加 modelName 字段
const filterForm = ref({
  type: "",
  status: "",
  date: [],
  modelName: "", // 添加模型名称筛选
});

// 检查是否为测试环境
const isTestEnv = computed(() => import.meta.env.VITE_IS_TEST === "true");

// 计算属性:是否有选中的任务
const hasSelectedTasks = computed(() => {
  return selectedTasks.value.length > 0;
});

// 计算属性:是否有选中的已完成任务
const hasSelectedCompletedTasks = computed(() => {
  return selectedTasks.value.some((task) => task.status === "completed");
});

// 检查是否有活动的筛选条件
const hasActiveFilters = computed(() => {
  return filterForm.value.type || 
         filterForm.value.status || 
         filterForm.value.modelName || 
         (filterForm.value.date && filterForm.value.date.length === 2);
});

onMounted(async () => {
  await fetchTasks();
});

// 刷新任务列表
const refreshTasks = async () => {
  isRefreshing.value = true;
  await fetchTasks();
  setTimeout(() => {
    isRefreshing.value = false;
  }, 1000);
};

// 获取任务列表
const fetchTasks = async () => {
  loading.value = true;

  try {
    // 在测试环境使用模拟数据
    if (isTestEnv.value) {
      console.log("测试环境: 使用符合API格式的模拟任务数据");
      await new Promise((resolve) => setTimeout(resolve, 800));
      
      // 创建与API参数匹配的筛选条件
      const mockFilters = {
        flag: filterForm.value.type,
        completionStatus: mapStatusToBackend(filterForm.value.status),
        modelName: filterForm.value.modelName,
        startDate: filterForm.value.date ? filterForm.value.date[0] : null,
        endDate: filterForm.value.date ? filterForm.value.date[1] : null,
        orderBy: sortBy.value,
        orderDir: sortOrder.value === 'ascending' ? 'asc' : 'desc'
      };
      
      // 获取符合API格式的模拟数据
      const mockResponse = getMockTasksApiResponse(
        currentPage.value, 
        pageSize.value, 
        mockFilters
      );
      
      // 使用与API响应处理相同的逻辑处理模拟数据
      totalTasks.value = mockResponse.total || 0;
      tasksList.value = formatTasksFromApi(mockResponse.records);
      
    } else {
      // 实际环境使用API调用
      console.log("生产环境: 调用实际API获取任务数据");
      const params = {
        userId: localStorage.getItem('userId') || '',
        pageNum: currentPage.value,
        pageSize: pageSize.value
      };
      
      // // 添加排序参数
      // if (sortBy.value) {
      //   params.orderBy = sortBy.value;
      //   params.orderDir = sortOrder.value === 'ascending' ? 'asc' : 'desc';
      // }
      
      // // 添加筛选参数
      // if (filterForm.value.type) {
      //   params.flag = filterForm.value.type;
      // }
      
      // if (filterForm.value.status) {
      //   params.completionStatus = mapStatusToBackend(filterForm.value.status);
      // }
      
      // if (filterForm.value.modelName) {
      //   params.modelName = filterForm.value.modelName;
      // }
      
      // // 添加日期筛选
      // if (filterForm.value.date && filterForm.value.date.length === 2) {
      //   params.startDate = filterForm.value.date[0];
      //   params.endDate = filterForm.value.date[1];
      // }
      
      // 定义API路径
      const apiUrl = 'file-service/entities/page';
      
      console.log(`请求API路径: ${apiUrl}, 参数:`, params);

      const response = await request.post(apiUrl, params);
      
      // 处理返回的数据
      console.log("API响应:", response);
      
      if (response && response.records) {
        totalTasks.value = response.total || 0;
        // 格式化API返回的数据
        tasksList.value = formatTasksFromApi(response.records);
      } else {
        console.warn('API返回格式不符合预期', response);
        tasksList.value = [];
        totalTasks.value = 0;
      }
    }
  } catch (error) {
    console.error("获取任务列表失败:", error);
    
    // 测试环境下不显示错误
    if (isTestEnv.value) {
      console.log("测试环境: 忽略任务列表获取错误，使用模拟数据");
      // 使用新的符合API格式的模拟数据
      const mockResponse = getMockTasksApiResponse(currentPage.value, pageSize.value);
      totalTasks.value = mockResponse.total;
      tasksList.value = formatTasksFromApi(mockResponse.records);
    } else {
      // 在生产环境下，显示友好的错误信息
      console.error("API错误详情:", error.response || error);
      // 避免显示错误消息，因为已经在request拦截器中处理了
      tasksList.value = [];
      totalTasks.value = 0;
    }
  } finally {
    loading.value = false;
  }
};

// 将API返回的任务数据格式化为组件需要的格式
const formatTasksFromApi = (apiTasks) => {
  return apiTasks.map(task => ({
    id: task.taskId,
    name: task.taskName || `${getTaskTypeText(task.flag) || '未知类型'} #${task.taskId}`, // 使用格式化后的类型名称
    type: task.flag || 'unknown', // 使用 flag 作为任务类型 ID
    status: mapStatusFromBackend(task.completionStatus),
    fileCount: task.taskNum || 0,
    createdAt: formatDateTime(task.createTime),
    // 模拟进度 (如果API不提供)
    progress: task.completionStatus === '进行中' ? Math.floor(Math.random() * 90) + 10 : (task.completionStatus === '已完成' ? 100 : 0),
    errorMessage: task.errorMessage || '',
    // resultUrl: task.segmentationResult ? `/api/results/${task.taskId}/download` : null, // 这个字段可能不需要了
    model: task.modelName || 'unknown', // 使用 modelName
    // completedAt: task.completeTime ? formatDateTime(task.completeTime) : null, // 如果API提供完成时间
  }));
};

// 将后端状态映射到前端状态
const mapStatusFromBackend = (status) => {
  switch(status) {
    case '等待中': return 'pending';
    case '进行中': return 'processing';
    case '已完成': return 'completed';
    case '已失败': return 'failed'; // 匹配API返回的"已失败"状态
    case '失败': return 'failed';
    default: return 'pending';
  }
};

// 将前端状态映射到后端状态
const mapStatusToBackend = (status) => {
  switch(status) {
    case 'pending': return '等待中';
    case 'processing': return '进行中';
    case 'completed': return '已完成';
    case 'failed': return '已失败'; // 修改为"已失败"以匹配后端格式
    default: return undefined;
  }
}

// 格式化日期时间
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '';
  
  try {
    const date = new Date(dateTimeStr);
    if (isNaN(date.getTime())) return dateTimeStr; // 无效日期返回原值
    // 返回 YYYY-MM-DD HH:mm:ss 格式
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`;
  } catch (error) {
    console.error('日期格式化错误:', error, '输入:', dateTimeStr);
    return dateTimeStr; // 出错时返回原值
  }
};

// 处理模拟数据
const processTasksData = (mockTasks) => {
  // 应用过滤器
  let filteredTasks = [...mockTasks];
  if (filterForm.value.type) {
    filteredTasks = filteredTasks.filter(
      (task) => task.type === filterForm.value.type
    );
  }
  if (filterForm.value.status) {
    filteredTasks = filteredTasks.filter(
      (task) => task.status === filterForm.value.status
    );
  }
  if (filterForm.value.date && filterForm.value.date.length === 2) {
    const startDate = new Date(filterForm.value.date[0]).getTime();
    const endDate = new Date(filterForm.value.date[1]).getTime();
    filteredTasks = filteredTasks.filter((task) => {
      const taskDate = new Date(task.createdAt.split(" ")[0]).getTime();
      return taskDate >= startDate && taskDate <= endDate;
    });
  }

  // 应用排序
  if (sortBy.value) {
    filteredTasks.sort((a, b) => {
      let valueA = a[sortBy.value];
      let valueB = b[sortBy.value];
      
      // 特殊处理创建时间的排序
      if (sortBy.value === 'createdAt') {
        valueA = new Date(valueA.replace(' ', 'T')).getTime();
        valueB = new Date(valueB.replace(' ', 'T')).getTime();
      }
      
      if (sortOrder.value === 'ascending') {
        return valueA > valueB ? 1 : -1;
      } else {
        return valueA < valueB ? 1 : -1;
      }
    });
  }

  // 分页
  totalTasks.value = filteredTasks.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  tasksList.value = filteredTasks.slice(start, end);
};

// 应用筛选
const applyFilter = () => {
  currentPage.value = 1; // 重置到第一页
  fetchTasks();
};

// 根据模型名称筛选
const filterByModel = (modelName) => {
  if (modelName && modelName !== 'unknown') {
    filterForm.value.modelName = modelName;
    ElMessage.info(`正在筛选模型: ${modelName}`);
    currentPage.value = 1; // 重置到第一页
    fetchTasks();
  }
};

// 重置筛选 - 更新重置函数以包含 modelName
const resetFilter = () => {
  filterForm.value = {
    type: "",
    status: "",
    date: [],
    modelName: "",
  };
  currentPage.value = 1;
  fetchTasks();
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  fetchTasks();
};

const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchTasks();
};

// 表格选择变化
const handleSelectionChange = (selection) => {
  selectedTasks.value = selection;
};

// 批量操作
const handleBatchCommand = (command) => {
  if (command === "download") {
    batchDownloadResults();
  } else if (command === "delete") {
    batchDeleteTasks();
  }
};

// 批量下载结果
const batchDownloadResults = async () => {
  const completedTasks = selectedTasks.value.filter(
    (task) => task.status === "completed"
  );
  if (completedTasks.length === 0) {
    ElMessage.warning("没有已完成的任务可下载");
    return;
  }

  if (isTestEnv.value) {
    // 测试环境模拟下载
    ElMessage.success(`准备下载 ${completedTasks.length} 个任务结果`);
    completedTasks.forEach((task) => {
      simulateFileDownload(task);
    });
  } else {
    try {
      // 获取应用的基础路径
      const baseUrl = import.meta.env.BASE_URL || '/';
      
      // 实际环境调用API批量下载
      ElMessage.success(`准备下载 ${completedTasks.length} 个任务结果`);
      const taskIds = completedTasks.map(task => task.id);
      // 批量下载可能需要创建一个压缩文件，或者一个一个下载
      taskIds.forEach(id => {
        const downloadUrl = `file-service/task/download/${id}`.replace(/\/+/g, '/');
        window.open(downloadUrl, '_blank');
      });
    } catch (error) {
      console.error("批量下载任务结果失败:", error);
      ElMessage.error(`批量下载任务结果失败: ${error.message || '未知错误'}`);
    }
  }
};

// 删除单个任务
const deleteTask = async (id) => {
  if (isTestEnv.value) {
    // 测试环境使用模拟方式
    const index = tasksList.value.findIndex((task) => task.id === id);
    if (index !== -1) {
      tasksList.value.splice(index, 1);
      ElMessage.success("任务删除成功");
    }
  } else {
    try {
      // 获取应用的基础路径
      const baseUrl = import.meta.env.BASE_URL || '/';
      // 构建正确的API路径
      const apiUrl = `file-service/task/delete`.replace(/\/+/g, '/');
      
      // 实际环境调用API删除
      await request.post(apiUrl, { taskId: id });
      ElMessage.success("任务删除成功");
      // 刷新任务列表
      fetchTasks();
    } catch (error) {
      console.error("删除任务失败:", error);
      ElMessage.error(`删除任务失败: ${error.message || '未知错误'}`);
    }
  }
};

// 确认删除任务
const confirmDelete = (id) => {
  ElMessageBox.confirm(`确认删除此任务?`, "提示", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      deleteTask(id);
    })
    .catch(() => {});
};

// 模拟文件下载
const simulateFileDownload = (task) => {
  setTimeout(() => {
    const downloadLink = document.createElement("a");
    downloadLink.href = task.resultUrl || "#";
    downloadLink.setAttribute("download", `分割结果_任务${task.id}.zip`);
    document.body.appendChild(downloadLink);
    downloadLink.click();
    document.body.removeChild(downloadLink);

    // 模拟成功消息
    ElMessage.success(`任务${task.id}结果下载已开始`);
  }, 1000);
};

// 获取任务类型对应的标签类型
const getTaskTypeTag = (type) => {
  // 优先匹配中文名称
  if (type && type.includes('分割')) return "primary";
  if (type && type.includes('分类')) return "success";
  if (type && type.includes('检测')) return "warning";
  if (type && type.includes('诊断')) return "danger"; // 添加诊断类型

  // 英文/ID 匹配
  switch (type) {
    case "segmentation": return "primary";
    case "classification": return "success";
    case "detection": return "warning";
    case "pancreas-cancer": return "danger"; // 添加诊断类型
    default: return "info";
  }
};

// 获取任务类型对应的文本
const getTaskTypeText = (type) => {
  // 如果是中文任务类型（如"胰腺分割"），直接返回
  if (/[\u4e00-\u9fa5]/.test(type)) {
    return type;
  }
  
  // 如果是英文代码，则转换为对应的中文
  switch (type) {
    case "segmentation": return "分割任务";
    case "classification": return "分类任务";
    case "detection": return "检测任务";
    case "pancreas-cancer": return "胰腺癌诊断"; // 添加诊断类型
    default: return type || "未知类型";
  }
};

// 获取任务状态对应的标签类型
const getTaskStatusTag = (status) => {
  switch (status) {
    case "pending":
      return "info";
    case "processing":
      return "warning";
    case "completed":
      return "success";
    case "failed":
      return "danger";
    default:
      return "info";
  }
};

// 获取任务状态对应的文本
const getTaskStatusText = (status) => {
  switch (status) {
    case "pending":
      return "等待中";
    case "processing":
      return "处理中";
    case "completed":
      return "已完成";
    case "failed":
      return "失败";
    default:
      return "未知状态";
  }
};

// 获取进度条CSS类
const getProgressClass = (progress) => {
  if (progress < 30) {
    return "progress-exception";
  } else if (progress < 70) {
    return "progress-warning";
  } else {
    return "progress-success";
  }
};

// 修改查看任务详情函数，传递完整任务信息
const viewTaskDetails = (task) => {
  // 将任务信息存储到本地会话，以便详情页可以获取
  // 确保传递了 type 和 model 字段
  const taskDetailToStore = {
    id: task.id,
    name: task.name,
    type: task.type, // 确保 type 被传递
    status: task.status,
    createdAt: task.createdAt,
    // 模拟 completedAt (如果任务已完成但数据中没有)
    completedAt: task.status === 'completed' && !task.completedAt 
      ? formatDateTime(new Date(new Date(task.createdAt.replace(' ', 'T')).getTime() + Math.random() * 10 * 60 * 1000 + 5 * 60 * 1000)) // 模拟5-15分钟后完成
      : task.completedAt,
    fileCount: task.fileCount,
    progress: task.status === 'completed' ? 100 : task.progress, // 完成的任务进度为100
    model: task.model, // 确保 model 被传递
    errorMessage: task.errorMessage,
    // 如果诊断结果在列表 API 中返回，也可以传递
    // diagnosisResult: task.diagnosisResult || '', 
  };
  console.log("存储到 sessionStorage 的任务详情:", taskDetailToStore);
  sessionStorage.setItem('currentTaskDetail', JSON.stringify(taskDetailToStore));
  
  // 跳转到任务详情页面
  router.push(`/task-detail/${task.id}`);
};
</script>

<style scoped>
.tasks-container {
  padding: 80px 20px 40px;
  min-height: 100vh;
  background-color: var(--bg-secondary);
  position: relative;
  /* 确保内容不超出容器 */
  max-width: 100%;
  box-sizing: border-box;
  padding-top: 120px; /* 增加上边距，为顶部固定的提示留出空间 */
}

/* 返回主页按钮样式 */
.back-home {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
}

.back-button {
  display: flex;
  align-items: center;
  font-size: 16px;
  color: var(--primary-color);
  padding: 8px 16px;
  transition: all 0.3s;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.back-button:hover {
  background: var(--primary-color);
  color: white;
  transform: translateX(-5px);
}

.back-icon {
  margin-right: 6px;
  font-size: 18px;
}

/* 页面标题样式 */
.page-header {
  text-align: center;
  margin: 0 0 30px;
}

.page-header h1 {
  font-size: 32px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.header-divider {
  width: 60px;
  height: 4px;
  background-color: var(--primary-color);
  margin: 0 auto;
}

/* 任务内容区域样式 */
.tasks-content {
  max-width: 1200px;
  margin: 0 auto;
  background-color: var(--card-bg);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--card-shadow);
  padding: 30px;
  /* 防止内容溢出 */
  overflow-x: hidden;
  box-sizing: border-box;
}

/* 筛选区域样式 */
.tasks-filter {
  margin-bottom: 20px;
  overflow-x: hidden;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.filter-header h3 {
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

/* 列表区域样式 */
.tasks-list {
  margin-top: 20px;
  overflow-x: auto; /* 允许表格在小屏幕上水平滚动而不是整个页面 */
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.list-header h3 {
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0;
}

/* 状态指示器样式 */
.status-indicator {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.status-progress {
  height: 5px;
  width: 100%;
}

/* 分页容器样式 */
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 刷新图标动画 */
.refresh-icon {
  transition: transform 0.5s;
}

.refresh-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .tasks-content {
    padding: 20px 15px;
  }

  .page-header h1 {
    font-size: 28px;
  }

  .filter-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .filter-header h3 {
    margin-bottom: 10px;
  }

  .list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .list-actions {
    margin-top: 10px;
  }
}

@media (max-width: 576px) {
  .tasks-container {
    padding: 70px 10px 20px;
  }

  :deep(.el-form--inline .el-form-item) {
    margin-right: 0;
    width: 100%;
  }
}

/* 测试环境指示器样式 - 修改为固定位置 */
.test-env-indicator {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 2000; /* 确保显示在顶层 */
  width: 100%;
  max-width: 100%;
  padding: 0;
  margin: 0;
}

.test-env-indicator :deep(.el-alert) {
  border-radius: 0;
}

/* 状态指示器样式 - 优化版 */
.status-cell {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

/* 迷你进度条样式 */
.progress-mini-wrapper {
  width: 100%;
  height: 4px;
  background-color: #f0f0f0;
  border-radius: 2px;
  overflow: hidden;
  margin-top: 3px;
}

.progress-mini-bar {
  height: 100%;
  transition: width 0.3s ease;
}

.progress-exception {
  background-color: var(--el-color-danger);
}

.progress-warning {
  background-color: var(--el-color-warning);
}

.progress-success {
  background-color: var(--el-color-success);
}

/* 操作按钮容器 */
.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: nowrap;
}

/* 表格对齐方式 */
:deep(.el-table .cell) {
  white-space: nowrap;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 5px;
}

:deep(.el-dropdown-menu__item .el-icon) {
  margin-right: 5px;
}

/* 筛选表单样式优化 */
.filter-form {
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-item {
  margin-right: 15px;
  margin-bottom: 15px;
}

.filter-select {
  width: 160px;
}

/* 确保下拉菜单显示在其他元素上方 */
:deep(.el-select__popper) {
  z-index: 3000 !important;
}

:deep(.filter-dropdown) {
  min-width: 160px !important;
}

/* 修复任务筛选器在小屏幕上的显示 */
@media (max-width: 768px) {
  .filter-select {
    width: 100%;
  }

  .filter-item {
    width: 100%;
    margin-right: 0;
  }

  :deep(.el-form-item__content) {
    width: 100%;
  }
}

/* 添加模型标签样式 */
.model-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.model-tag:hover {
  background-color: var(--el-color-primary-light-9);
  transform: scale(1.05);
}

/* 活动筛选条件样式 */
.active-filters {
  margin: 15px 0;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-weight: bold;
  color: var(--el-text-color-secondary);
  margin-right: 5px;
}

.filter-tag {
  margin-right: 5px;
}
</style>
