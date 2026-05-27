<template>
  <div class="task-detail-container">
    <!-- 返回按钮 -->
    <div class="back-tasks">
      <el-button
        type="text"
        size="large"
        @click="$router.push('/tasks')"
        class="back-button"
      >
        <el-icon class="back-icon"><ArrowLeft /></el-icon>
        返回任务列表
      </el-button>
    </div>

    <div class="task-content" v-loading="loading">
      <!-- 任务状态面板 (保持不变) -->
      <div class="task-status-panel">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover" class="status-card">
              <div class="status-card-content">
                <div class="status-icon" :class="`status-${task.status}`">
                  <el-icon v-if="task.status === 'completed'"
                    ><Check
                  /></el-icon>
                  <el-icon v-else-if="task.status === 'failed'"
                    ><Close
                  /></el-icon>
                  <el-icon v-else-if="task.status === 'processing'"
                    ><Loading
                  /></el-icon>
                  <el-icon v-else><Timer /></el-icon>
                </div>
                <div class="status-info">
                  <div class="status-label">任务状态</div>
                  <div class="status-value">
                    {{ getTaskStatusText(task.status) }}
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="status-card">
              <div class="status-card-content">
                <div class="status-icon files-icon">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="status-info">
                  <div class="status-label">文件数量</div>
                  <div class="status-value">{{ task.fileCount }} 个文件</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="status-card">
              <div class="status-card-content">
                <div class="status-icon time-icon">
                  <el-icon><Calendar /></el-icon>
                </div>
                <div class="status-info">
                  <div class="status-label">创建时间</div>
                  <div class="status-value">
                    {{ formatDateTime(task.createdAt) }}
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="status-card">
              <div class="status-card-content">
                <div class="status-icon model-icon">
                  <el-icon><Connection /></el-icon>
                </div>
                <div class="status-info">
                  <div class="status-label">使用模型</div>
                  <div class="status-value">{{ getModelName(task.model) }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 任务信息部分 (保持不变或微调) -->
      <el-card class="task-info-card">
        <template #header>
          <div class="card-header">
            <h2>任务详情</h2>
            <div class="action-buttons">
              <el-button
                v-if="
                  task.status === 'completed' &&
                  (task.type === 'segmentation' || task.diagnosisReportUrl)
                "
                type="primary"
                @click="downloadResults"
              >
                <el-icon><Download /></el-icon>
                {{
                  task.type === "segmentation"
                    ? "下载全部分割结果"
                    : "下载诊断报告"
                }}
              </el-button>
              <el-popconfirm title="确认删除此任务?" @confirm="deleteTask">
                <template #reference>
                  <el-button
                    type="danger"
                    :disabled="task.status === 'processing'"
                  >
                    <el-icon><Delete /></el-icon> 删除任务
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务ID">{{
            task.id
          }}</el-descriptions-item>
          <el-descriptions-item label="任务名称">{{
            task.name
          }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">
            <el-tag :type="getTaskTypeTag(task.type)">{{
              getTaskTypeText(task.type)
            }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag :type="getTaskStatusTag(task.status)">{{
              getTaskStatusText(task.status)
            }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{
            formatDateTime(task.createdAt)
          }}</el-descriptions-item>
          <el-descriptions-item label="完成时间" v-if="task.completedAt">{{
            formatDateTime(task.completedAt)
          }}</el-descriptions-item>
          <el-descriptions-item label="使用模型">{{
            getModelName(task.model)
          }}</el-descriptions-item>
          <el-descriptions-item label="总文件数"
            >{{ task.fileCount }} 个文件</el-descriptions-item
          >
        </el-descriptions>

        <!-- 处理进度 (保持不变) -->
        <div v-if="task.status === 'processing'" class="task-progress-section">
          <h3>处理进度</h3>
          <el-progress
            :percentage="task.progress"
            :status="getProgressStatus(task.progress)"
            :stroke-width="20"
            striped
            striped-flow
          />
          <div class="progress-info">
            <span>预计剩余时间: {{ getEstimatedTimeLeft(task.progress) }}</span>
          </div>
        </div>

        <!-- 错误信息 (保持不变) -->
        <div v-if="task.status === 'failed'" class="task-error-section">
          <h3>错误信息</h3>
          <el-alert
            title="任务处理失败"
            type="error"
            :description="task.errorMessage || '未知错误'"
            show-icon
            :closable="false"
          />
          <div class="error-actions">
            <el-button type="primary" @click="retryTask">重试任务</el-button>
          </div>
        </div>
      </el-card>

      <!-- === 分割任务结果文件列表 === -->
      <el-card
        class="result-files-card"
        v-if="
          (task.type === 'segmentation' || task.type === '胰腺分割') &&
          task.status === 'completed' &&
          resultFiles.length > 0
        "
        key="segmentation-results"
      >
        <template #header>
          <div class="card-header">
            <h2>分割结果文件</h2>
            <div class="view-options">
              <el-button type="primary" size="small" @click="downloadAllImages">
                <el-icon><Download /></el-icon> 下载所有预览图
              </el-button>
              <el-radio-group
                v-model="viewMode"
                size="small"
                style="margin-left: 10px"
              >
                <el-radio-button label="list">列表视图</el-radio-button>
                <el-radio-button label="grid">网格视图</el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </template>

        <!-- 列表视图 -->
        <div v-if="viewMode === 'list'" class="list-view">
          <el-table :data="resultFiles" style="width: 100%">
            <el-table-column
              label="文件名"
              prop="fileName"
              show-overflow-tooltip
            />
            <el-table-column label="文件类型" width="120">
              <template #default="scope">
                <el-tag size="small">{{ scope.row.fileType }}</el-tag>
              </template>
            </el-table-column>
            <!-- <el-table-column label="文件大小" prop="fileSize" width="120" /> -->
            <!-- <el-table-column label="处理时间" prop="processTime" width="180" /> -->
            <el-table-column label="操作" width="320">
              <template #default="scope">
                <el-space wrap>
                  <el-button
                    type="primary"
                    size="small"
                    @click="downloadMaskFile(scope.row)"
                  >
                    <el-icon><Download /></el-icon> 下载Mask文件
                  </el-button>
                  <el-button
                    type="info"
                    size="small"
                    @click="downloadPngFile(scope.row)"
                  >
                    <el-icon><View /></el-icon> 下载预览视图
                  </el-button>
                </el-space>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 网格视图 -->
        <div v-else class="grid-view">
          <el-row :gutter="16">
            <el-col
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
              v-for="file in resultFiles"
              :key="file.id"
            >
              <el-card class="file-card" shadow="hover">
                <div class="file-thumbnail">
                  <!-- 使用 getImageUrl 获取正确的预览图 URL -->
                  <el-image
                    :src="getImageUrl(file.thumbnailUrl)"
                    fit="contain"
                    :preview-src-list="[getImageUrl(file.previewUrl)]"
                    :initial-index="0"
                    lazy
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                        <span>加载失败</span>
                      </div>
                    </template>
                    <template #placeholder>
                      <div class="image-skeleton"></div>
                    </template>
                  </el-image>
                </div>
                <div class="file-info">
                  <div class="file-name" :title="file.fileName">
                    {{ file.fileName }}
                  </div>
                  <!-- <div class="file-meta">
                    <span>{{ file.fileType }}</span>
                    <span>{{ file.fileSize }}</span>
                  </div> -->
                  <div class="file-actions">
                    <el-button
                      type="primary"
                      size="small"
                      @click="downloadMaskFile(file)"
                    >
                      <el-icon><Download /></el-icon> 下载 Mask
                    </el-button>
                    <el-button
                      type="info"
                      plain
                      size="small"
                      @click="downloadPngFile(file)"
                    >
                      <el-icon><View /></el-icon> 下载预览
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-card>

      <!-- === 诊断任务结果 === -->
      <el-card
        class="diagnosis-result-card"
        v-else-if="
          (task.type === 'pancreas-cancer' || task.type === '胰腺癌诊断') &&
          task.status === 'completed'
        "
        key="diagnosis-results"
      >
        <template #header>
          <div class="card-header">
            <h2>诊断分析结果</h2>
            <!-- 可以添加下载报告按钮 (如果 task.diagnosisReportUrl 存在) -->
            <!-- <el-button v-if="task.diagnosisReportUrl" type="primary" size="small" @click="downloadResults">
                  <el-icon><Download /></el-icon> 下载诊断报告
              </el-button> -->
          </div>
        </template>
        <div class="diagnosis-result-content">
          <el-alert
            title="AI辅助诊断意见"
            type="info"
            :closable="false"
            show-icon
            class="result-alert"
          >
            <template #default>
              <!-- 使用 v-html 显示格式化后的结果 -->
              <div v-html="formattedDiagnosisResult"></div>
            </template>
          </el-alert>
          <p class="disclaimer">
            *免责声明：本结果由AI模型生成，仅供临床参考，不能替代执业医师的最终诊断。请结合患者具体情况和临床检查进行综合判断。
          </p>
        </div>
      </el-card>

      <!-- === 处理完成但无特定结果显示的提示 === -->
      <el-card
        class="no-result-card"
        v-else-if="
          task.status === 'completed' &&
          !(
            task.type === 'segmentation' ||
            task.type === '胰腺分割' ||
            task.type === 'pancreas-cancer' ||
            task.type === '胰腺癌诊断'
          )
        "
        key="other-completed"
      >
        <template #header>
          <div class="card-header">
            <h2>任务结果</h2>
          </div>
        </template>
        <el-empty description="当前任务类型无特定结果展示" />
      </el-card>

      <!-- === 处理完成但分割结果为空的提示 === -->
      <el-card
        class="no-result-card"
        v-else-if="
          (task.type === 'segmentation' || task.type === '胰腺分割') &&
          task.status === 'completed' &&
          resultFiles.length === 0
        "
        key="segmentation-empty"
      >
        <template #header>
          <div class="card-header">
            <h2>分割结果文件</h2>
          </div>
        </template>
        <el-empty description="分割任务已完成，但未找到结果文件。" />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from "vue";
import { useRouter, useRoute } from "vue-router";
import {
  ArrowLeft,
  Check,
  Close,
  Timer,
  Loading,
  Calendar,
  Connection,
  Document,
  Download,
  Delete,
  View,
  Picture,
  // 添加诊断相关的图标（可选）
  DocumentChecked,
  Tickets,
} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import request from "../service/api/request"; // 确保引入请求模块
import { computed } from "vue";
const isTestEnv = computed(() => import.meta.env.VITE_IS_TEST === "true");
const router = useRouter();
const route = useRoute();
const taskId = ref(route.params.id);
const loading = ref(true);
// 添加这行代码
const taskFiles = ref([]);

const viewMode = ref("list");
// 任务详情数据结构 - 添加诊断结果字段
const task = reactive({
  id: taskId.value,
  name: "任务 #" + taskId.value,
  type: "pending", // 初始化为 pending 或其他默认值
  status: "pending",
  fileCount: 0,
  createdAt: "",
  completedAt: "",
  progress: 0,
  model: "",
  errorMessage: "",
  diagnosisResult: "", // 新增：用于存储诊断结果文本
  // 可以添加更多诊断相关的字段，例如：
  // diagnosisProbability: null,
  // diagnosisReportUrl: '',
});

const imageLoaded = ref([]);

// 文件结果列表 (主要用于分割任务)
const resultFiles = ref([]);

// 修改 fetchTaskDetail 统一处理接口返回
const fetchTaskDetail = async () => {
  loading.value = true;
  try {
    // 尝试从sessionStorage获取任务基本信息
    const savedTaskDetail = sessionStorage.getItem("currentTaskDetail");
    let taskBasicInfo = null;

    if (savedTaskDetail) {
      taskBasicInfo = JSON.parse(savedTaskDetail);
      // 确认当前任务ID与存储的任务ID一致
      if (taskBasicInfo.id === Number(taskId.value)) {
        // 更新任务基本信息 (包括 type)
        Object.assign(task, taskBasicInfo);
        console.log("从 sessionStorage 加载任务基本信息:", task);
      } else {
        taskBasicInfo = null; // ID不匹配，不使用保存的信息
        console.log("sessionStorage 中的任务ID与当前ID不匹配");
      }
    } else {
      console.log("sessionStorage 中未找到任务基本信息");
    }

    // 统一接口调用
    const apiUrl = "file-service/taskdetail";
    const requestData = {
      userId: localStorage.getItem("userId"),
      taskId: Number(taskId.value),
    };
    let response;
    if (isTestEnv.value) {
      // mock 数据
      response = [
        {
          fileName: "Center09Img00001_20250408155825.nii.gz",
          filePath:
            "/app/storage/1908038732632911872/tasks/60/files/Center09Img00001_20250408155825.nii.gz",
          maskName: "maskCenter09Img00001_20250408155825.nii.gz",
          maskPath:
            "/app/storage/1908038732632911872/tasks/60/mask/maskCenter09Img00001_20250408155825.nii.gz",
          pngName: "pngCenter09Img00001_20250408155825.png",
          pngPath:
            "/app/storage/1908038732632911872/tasks/60/png/pngCenter09Img00001_20250408155825.png",
          resultText:
            "AI辅助诊断意见：\n- 影像分析：无明显异常。\n- 建议：定期复查。",
        },
      ];
      // 你可以根据 task.type 决定 mock 的内容
      if (task.type === "segmentation") {
        response[0].resultText = ""; // 分割任务不展示诊断文本
      }
    } else {
      response = await request.post(apiUrl, requestData);
    }

    // 统一处理
    if (Array.isArray(response) && response.length > 0) {
      // 诊断任务优先展示 resultText
      if (
        (task.type === "pancreas-cancer" || task.type === "胰腺癌诊断") &&
        response[0].resultText
      ) {
        task.diagnosisResult = response[0].resultText;
        // task.status = "completed";
        task.completedAt = task.completedAt || formatDateTime(new Date());
        resultFiles.value = [];
        taskFiles.value = [];
      } else {
        // 分割任务展示文件
        processTaskDetailData(response);
        // task.status = "completed";
        task.completedAt = task.completedAt || formatDateTime(new Date());
        task.diagnosisResult = "";
      }
      task.fileCount = response.length;
    } else {
      // 没有数据
      resultFiles.value = [];
      taskFiles.value = [];
      task.diagnosisResult = "";
      ElMessage.warning("任务结果为空");
    }
  } catch (error) {
    console.error("获取任务详情失败:", error);
    ElMessage.error("获取任务详情失败");
    task.status = "failed";
    task.errorMessage = error?.message || "未知错误";
  } finally {
    loading.value = false;
  }
};

/**
 * 将服务器文件路径转换为可访问的静态资源URL（仅用于图片预览）
 * @param {string} filePath 服务器上的文件路径
 * @return {string} 可访问的URL
 */
const convertPathToUrl = (filePath) => {
  if (!filePath) {
    // console.log("convertPathToUrl: 路径为空");
    return "";
  }

  // console.log("convertPathToUrl 输入路径:", filePath);

  // 服务器上的基础路径 (需要根据实际部署情况调整)
  // const basePath = "/home/panr/models/healthplatform/source/";
  const basePathNginx = "/app/storage/"; // Nginx 映射的路径
  // 静态资源服务器的基础URL (需要根据实际部署情况调整)
  // const baseUrl = "http://172.18.144.9:20281/health-platform/results/";
  const baseUrlNginx = "/health-platform/results/"; // 通过 Nginx 代理访问

  // 处理 Nginx 代理路径
  if (filePath.includes(basePathNginx)) {
    const relativePath = filePath.substring(
      filePath.indexOf(basePathNginx) + basePathNginx.length
    );
    const result = `${baseUrlNginx}${relativePath}`;
    // console.log("convertPathToUrl: Nginx 路径转换结果:", result);
    return result;
  }

  // 已经是完整URL，直接返回
  if (
    filePath.startsWith("http://") ||
    filePath.startsWith("https://") ||
    filePath.startsWith("/")
  ) {
    // console.log("convertPathToUrl: 完整URL或相对URL，直接返回:", filePath);
    return filePath;
  }

  // 默认情况下，假设是相对路径，直接拼接到基础URL (可能需要调整)
  const defaultResult = `${baseUrlNginx}${filePath}`;
  // console.log("convertPathToUrl: 默认处理结果:", defaultResult);
  return defaultResult;
};
/**
 * 处理任务文件列表，转换所有路径为可访问URL
 * @param {Array} files 任务文件列表
 * @return {Array} 处理后的文件列表
 */
const processTaskFiles = (files) => {
  if (!files || !Array.isArray(files)) return [];

  return files.map((file, index) => ({
    ...file,
    id: file.id || `file-${index}-${Date.now()}`, // 确保有唯一ID
    // 转换原始文件路径 (如果需要显示或下载原始文件)
    // filePath: convertPathToUrl(file.filePath),
    // 转换掩码文件路径
    maskPath: convertPathToUrl(file.maskPath),
    // 转换预览图路径
    pngPath: convertPathToUrl(file.pngPath),
    // 添加用于网格视图的字段 (如果API不直接提供)
    thumbnailUrl: convertPathToUrl(file.pngPath), // 使用 pngPath 作为缩略图
    previewUrl: convertPathToUrl(file.pngPath), // 使用 pngPath 作为预览大图
    fileType: getFileType(file.fileName),
    // fileSize: formatFileSize(file.size), // 需要API提供size
  }));
};

// 获取API基础URL用于构建完整文件路径 - 修改为使用环境变量
const getApiBaseUrl = () => {
  // 使用与request实例一致的baseURL配置
  return ""; // 返回空字符串，因为request实例已经配置了baseURL
};

// 处理任务详情数据 - 确认只在分割任务时处理文件列表
const processTaskDetailData = (data) => {
  console.log(
    "服务器返回的文件路径:",
    data.map((file) => file.pngPath)
  );
  // 只有当任务类型是分割时，才处理文件列表
  if (task.type === "segmentation" || task.type === "胰腺分割") {
    if (!data || data.length === 0) {
      ElMessage.warning("分割任务结果文件列表为空");
      resultFiles.value = [];
      taskFiles.value = [];
      // task.fileCount = 0; // 保持由 taskBasicInfo 或 API 更新
      return;
    }

    // 如果任务状态还是pending，则自动更新为completed
    if (task.status === "pending" && data.length > 0) {
      task.status = "completed";
      if (!task.completedAt) {
        task.completedAt = formatDateTime(new Date());
      }
    }

    // 更新文件列表
    const processedFiles = processTaskFiles(data);
    resultFiles.value = processedFiles;
    taskFiles.value = processedFiles; // 用于网格视图预览

    // 初始化图片加载状态数组
    imageLoaded.value = new Array(processedFiles.length).fill(false);

    // 测试环境下模拟加载
    if (isTestEnv.value) {
      taskFiles.value.forEach((_, index) => {
        setTimeout(() => {
          imageLoaded.value[index] = true;
        }, 500);
      });
    }

    // 更新文件数量 (如果之前未设置或与结果不符)
    if (!task.fileCount || task.fileCount !== resultFiles.value.length) {
      task.fileCount = resultFiles.value.length;
    }
  } else {
    // 对于非分割任务，确保文件列表为空
    resultFiles.value = [];
    taskFiles.value = [];
    console.log("非分割任务，清空 resultFiles 和 taskFiles");
  }
};

// 获取文件类型
const getFileType = (fileName) => {
  if (!fileName) return "Unknown";
  const lowerCaseName = fileName.toLowerCase();

  if (lowerCaseName.endsWith(".nii.gz")) return "NIfTI.GZ";
  if (lowerCaseName.endsWith(".nii")) return "NIfTI";
  if (lowerCaseName.endsWith(".dcm") || lowerCaseName.endsWith(".dicom"))
    return "DICOM";
  if (lowerCaseName.endsWith(".png")) return "PNG";
  if (lowerCaseName.endsWith(".jpg") || lowerCaseName.endsWith(".jpeg"))
    return "JPEG";

  // 获取最后一个点后面的扩展名
  const ext = lowerCaseName.split(".").pop();
  return ext ? ext.toUpperCase() : "Unknown";
};

// 下载文件的实现 - 保持不变，主要用于分割结果
const downloadFile = (file) => {
  // 优先使用 maskPath 下载 mask 文件
  if (file.maskPath) {
    downloadMaskFile(file);
  }
  // 否则尝试下载原始文件 (如果提供了原始文件路径)
  // else if (file.filePath) {
  //   downloadOriginalFile(file);
  // }
  else {
    ElMessage.warning("没有可下载的文件路径");
  }
};

// 下载原始文件 (如果需要)
const downloadOriginalFile = (file) => {
  // 需要 API 返回原始文件路径，例如 file.originalFilePath
  // if (!file || !file.originalFilePath) {
  //   ElMessage.warning("原始文件路径不存在，无法下载");
  //   return;
  // }
  // const downloadUrl = convertPathToUrl(file.originalFilePath);
  // const fileName = file.fileName || "原始文件";
  // ElMessage.success(`正在下载原始文件: ${fileName}`);
  // downloadFileByUrl(downloadUrl, fileName);
  ElMessage.info("暂不支持下载原始文件");
};

// 下载掩码文件
const downloadMaskFile = (file) => {
  if (!file || !file.maskPath) {
    ElMessage.warning("掩码文件路径不存在，无法下载");
    return;
  }

  const downloadUrl = convertPathToUrl(file.maskPath);
  // 尝试从 maskName 获取文件名，否则从 fileName 生成
  const fileName = file.maskName || `mask_${file.fileName || "result"}`;

  ElMessage.success(`正在下载掩码文件: ${fileName}`);
  downloadFileByUrl(downloadUrl, fileName);
};

// 下载PNG预览图
const downloadPngFile = (file) => {
  if (!file || !file.pngPath) {
    ElMessage.warning("预览图路径不存在，无法下载");
    return;
  }

  const downloadUrl = convertPathToUrl(file.pngPath);
  // 尝试从 pngName 获取文件名，否则从 fileName 生成
  const fileName = file.pngName || `preview_${file.fileName || "result"}.png`;

  ElMessage.success(`正在下载预览图: ${fileName}`);
  downloadFileByUrl(downloadUrl, fileName);
};

// 通用下载文件方法
const downloadFileByUrl = (url, fileName) => {
  // 对于相对路径，需要拼接基础 URL 或让浏览器处理
  // 如果 url 是 / 开头，浏览器会认为是相对于域名根目录
  // 如果 url 是相对路径（如 'results/...'），浏览器会认为是相对于当前页面路径

  // 尝试创建一个完整的 URL (如果需要)
  // let absoluteUrl = url;
  // if (!url.startsWith('http') && !url.startsWith('/')) {
  //   // 可能需要根据部署情况调整基础路径
  //   absoluteUrl = (import.meta.env.BASE_URL || '/') + url;
  // }

  console.log(`尝试下载: 文件名=${fileName}, URL=${url}`);

  const link = document.createElement("a");
  link.href = url; // 使用转换后的 URL
  link.download = fileName;
  // link.target = "_blank"; // 在某些情况下可能需要，但也可能导致问题
  document.body.appendChild(link);
  try {
    link.click();
    console.log("下载链接已点击");
  } catch (e) {
    console.error("下载链接点击失败:", e);
    ElMessage.error("无法启动下载，请检查浏览器设置或手动复制链接。");
  }
  document.body.removeChild(link);
};

// 下载所有图片的方法 (仅用于分割任务)
const downloadAllImages = () => {
  if (task.type !== "segmentation" || taskFiles.value.length === 0) {
    ElMessage.warning("没有可下载的预览图");
    return;
  }

  ElMessage.success(`开始下载 ${taskFiles.value.length} 张预览图`);

  // 依次下载所有预览图
  taskFiles.value.forEach((file, index) => {
    // 延迟下载，避免浏览器同时触发过多下载请求
    setTimeout(() => {
      downloadPngFile(file);
    }, index * 800); // 每0.8秒触发一个下载
  });
};

// 下载全部结果 - 根据任务类型调整
const downloadResults = () => {
  if (task.type === "segmentation") {
    if (resultFiles.value.length === 0) {
      ElMessage.warning("没有可下载的结果文件");
      return;
    }
    ElMessage.success("开始下载全部分割结果 (Mask 文件)");
    // 依次下载所有 Mask 文件
    resultFiles.value.forEach((file, index) => {
      setTimeout(() => {
        downloadMaskFile(file); // 下载 Mask 文件
      }, index * 1000); // 每秒触发一个下载
    });
  } else if (task.type === "pancreas-cancer") {
    // 诊断任务下载逻辑 - 例如下载报告 (如果 task.diagnosisReportUrl 存在)
    // if (task.diagnosisReportUrl) {
    //   ElMessage.success("正在下载诊断报告...");
    //   downloadFileByUrl(task.diagnosisReportUrl, `诊断报告_任务${task.id}.pdf`);
    // } else {
    //   ElMessage.info("诊断任务暂无独立文件可下载，请查看页面结果。");
    // }
    ElMessage.info("诊断任务暂无独立文件可下载，请查看页面结果。");
  } else {
    ElMessage.warning("未知任务类型，无法下载结果。");
  }
};

// 删除任务
const deleteTask = async () => {
  // 添加实际删除逻辑 (调用API)
  try {
    loading.value = true; // 显示加载状态
    // 假设删除 API 是 /file-service/task/delete (POST, 需要 taskId)
    const apiUrl = "file-service/task/delete";
    await request.post(apiUrl, { taskId: Number(taskId.value) });
    ElMessage.success("任务已成功删除");
    router.push("/tasks"); // 返回任务列表
  } catch (error) {
    console.error("删除任务失败:", error);
    const errorMessage =
      error?.response?.data?.message || error?.message || "未知错误";
    ElMessage.error(`删除任务失败: ${errorMessage}`);
    loading.value = false; // 移除加载状态
  }
  // ElMessage.success("任务已删除 (模拟)");
  // router.push("/tasks");
};

// 重试任务
const retryTask = async () => {
  // 添加实际重试逻辑 (调用API)
  try {
    loading.value = true;
    task.status = "pending"; // 将状态重置为等待中
    task.errorMessage = ""; // 清除错误信息
    // 假设重试 API 是 /file-service/task/retry (POST, 需要 taskId)
    // const apiUrl = 'file-service/task/retry';
    // await request.post(apiUrl, { taskId: Number(taskId.value) });
    ElMessage.info("任务已重新提交处理 (模拟)"); // 生产环境应确认 API 调用成功
    // 可能需要重新获取任务状态或等待一段时间
    setTimeout(() => fetchTaskDetail(), 3000); // 3秒后刷新状态
  } catch (error) {
    console.error("重试任务失败:", error);
    const errorMessage =
      error?.response?.data?.message || error?.message || "未知错误";
    ElMessage.error(`重试任务失败: ${errorMessage}`);
    task.status = "failed"; // 重试失败，状态改回 failed
    loading.value = false;
  }
  // ElMessage.info("任务重新提交中... (模拟)");
  // task.status = 'pending'; // 模拟状态变化
  // task.errorMessage = '';
  // loading.value = false;
};

// 预览文件 (主要用于分割任务的网格视图)
const previewFile = (file) => {
  // 网格视图的 el-image 已经自带预览功能
  // 如果需要自定义预览逻辑，可以在这里实现
  console.log("预览文件:", file.fileName);
};

// 获取预估剩余时间
const getEstimatedTimeLeft = (progress) => {
  // 简单的示例，可以根据任务类型和历史数据优化
  const remaining = 100 - progress;
  if (remaining <= 0 || task.status !== "processing") return "计算中...";

  // 假设分割任务每1%需要5秒，诊断任务每1%需要2秒
  const secondsPerPercent = task.type === "segmentation" ? 5 : 2;
  const seconds = remaining * secondsPerPercent;

  if (seconds < 60) return `${Math.ceil(seconds)}秒`;
  if (seconds < 3600) return `${Math.ceil(seconds / 60)}分钟`;
  return `${Math.ceil(seconds / 3600)}小时`;
};

// 获取模型名称 - 扩展以包含诊断模型
const getModelName = (modelId) => {
  const models = {
    // 分割模型
    unet: "nnUNet 模型",
    deeplab: "DeepLab V3+",
    transunet: "TransUNet",
    segformer: "SegFormer",
    // 诊断模型 (ID 应与 PancreasCancerDiagnosisView.vue 中一致)
    "RadiomicsML-cancer-detect": "RadiomicsML 胰腺癌检测",
    "efficientnet-cancer-staging": "EfficientNet 胰腺癌分期",
    "transformer-lesion-analysis": "Transformer 病灶分析",
  };
  return models[modelId] || modelId || "未知模型"; // 处理空或未知的 modelId
};

// 获取任务类型标签样式 - 扩展以包含诊断任务
const getTaskTypeTag = (type) => {
  // 优先匹配中文名称
  if (type && type.includes("分割")) return "primary";
  if (type && type.includes("分类")) return "success";
  if (type && type.includes("检测")) return "warning";
  if (type && type.includes("诊断")) return "danger"; // 为诊断任务添加样式

  // 英文/ID 匹配
  switch (type) {
    case "segmentation":
      return "primary";
    case "classification":
      return "success";
    case "detection":
      return "warning";
    case "pancreas-cancer":
      return "danger"; // 胰腺癌诊断任务样式
    default:
      return "info";
  }
};

// 获取任务类型文本 - 扩展以包含诊断任务
const getTaskTypeText = (type) => {
  // 优先匹配中文名称 (如果 TasksView 传递的是中文)
  if (/[\u4e00-\u9fa5]/.test(type)) {
    return type;
  }

  // 英文/ID 匹配
  switch (type) {
    case "segmentation":
      return "分割任务";
    case "classification":
      return "分类任务";
    case "detection":
      return "检测任务";
    case "pancreas-cancer":
      return "胰腺癌诊断"; // 胰腺癌诊断任务文本
    default:
      return type || "未知类型";
  }
};

// 获取任务状态标签样式 (保持不变)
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

// 获取任务状态文本 (保持不变)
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

// 获取进度条状态 (保持不变)
const getProgressStatus = (progress) => {
  if (task.status === "failed") return "exception"; // 如果任务失败，进度条显示异常
  if (progress < 30) return "exception";
  if (progress < 70) return "warning";
  if (progress === 100) return "success";
  return ""; // 处理中但未完成时，不指定状态，让颜色由主题决定或保持默认
};

// 添加日期时间格式化函数
const formatDateTime = (dateInput) => {
  if (!dateInput) return "";
  let date;
  try {
    // 尝试将输入转换为 Date 对象
    date = new Date(dateInput);
    // 检查是否是有效的日期
    if (isNaN(date.getTime())) {
      console.warn("无效的日期输入:", dateInput);
      return dateInput; // 返回原始输入或空字符串
    }
  } catch (e) {
    console.error("日期转换失败:", e);
    return dateInput; // 返回原始输入
  }

  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  const seconds = String(date.getSeconds()).padStart(2, "0"); // 可选：添加秒

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 获取预览图片URL (仅用于分割任务)
const getPreviewImageUrl = () => {
  if (task.type !== "segmentation" || taskFiles.value.length === 0) {
    return "https://placeholder.pics/svg/300x200/DEDEDE/555555/无预览"; // 或其他占位图
  }
  // 查找第一个PNG类型的结果文件作为预览
  const pngFile = taskFiles.value.find((file) => file.fileType === "PNG");
  if (pngFile && pngFile.pngPath) {
    // 使用 pngPath
    return pngFile.pngPath;
  }
  // 如果没有找到PNG文件，返回指定的占位图或第一个文件的路径（如果存在）
  return (
    taskFiles.value[0]?.pngPath ||
    "https://placeholder.pics/svg/300x200/DEDEDE/555555/无预览"
  );
};

// 获取图片完整URL，专门用于图片预览 (仅用于分割任务)
const getImageUrl = (path) => {
  if (task.type !== "segmentation" || !path) {
    // console.log("getImageUrl: 非分割任务或路径为空");
    return ""; // 或返回占位图 URL
  }

  // console.log("getImageUrl 原始路径:", path);

  // 测试环境下使用特殊处理 (如果需要)
  // if (isTestEnv.value && (path.startsWith("http://") || path.startsWith("https://"))) {
  //   console.log("getImageUrl: 测试环境完整URL，直接返回:", path);
  //   return path;
  // }

  // 转换路径
  const convertedUrl = convertPathToUrl(path);
  // console.log("getImageUrl: 转换后的URL:", convertedUrl);

  return convertedUrl;
};

// --- 新增：用于格式化诊断结果文本 ---
const formattedDiagnosisResult = computed(() => {
  if (!task.diagnosisResult) return "暂无诊断结果";
  // 将换行符 \n 替换为 <br> 以在 HTML 中正确显示换行
  // 同时，为了安全起见，对内容进行简单的转义（虽然这里只是替换换行符）
  // 使用 <pre> 标签可以更好地保留格式，包括空格和换行
  // return `<pre>${task.diagnosisResult}</pre>`;
  // 或者继续使用 replace + v-html
  return task.diagnosisResult.replace(/\n/g, "<br>");
});

onMounted(async () => {
  console.log("任务详情组件已挂载，任务ID:", taskId.value);
  await fetchTaskDetail();

  // 如果任务是处理中，可以设置定时器轮询状态
  if (task.status === "processing") {
    const intervalId = setInterval(async () => {
      console.log("轮询任务状态:", taskId.value);
      await fetchTaskDetail(); // 重新获取任务详情
      if (task.status === "completed" || task.status === "failed") {
        clearInterval(intervalId); // 任务完成或失败，停止轮询
        console.log("任务已完成或失败，停止轮询");
      }
    }, 15000); // 每 15 秒轮询一次

    // 组件卸载时清除定时器
    onUnmounted(() => {
      clearInterval(intervalId);
    });
  }
});

// 添加 onUnmounted 导入
import { onUnmounted } from "vue";
</script>

<style scoped>
.task-detail-container {
  padding: 80px 20px 40px;
  min-height: 100vh;
  background-color: var(--bg-secondary);
  position: relative;
  /* 防止水平溢出 */
  max-width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

/* 返回按钮样式 */
.back-tasks {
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

/* 任务内容区域样式 */
.task-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
  /* 确保内容不溢出 */
  width: 100%;
  box-sizing: border-box;
}

/* 卡片通用样式 */
:deep(.el-card) {
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

:deep(.el-card__header) {
  padding: 18px 20px;
  border-bottom: 1px solid var(--border-color);
}

:deep(.el-card__body) {
  padding: 20px;
}

/* 卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: var(--text-primary);
}

/* 状态卡片样式 */
.task-status-panel {
  margin-bottom: 10px;
}

.status-card {
  height: 100%;
}

.status-card-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.status-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.status-pending {
  background-color: #909399;
}

.status-processing {
  background-color: #e6a23c;
}

.status-completed {
  background-color: #67c23a;
}

.status-failed {
  background-color: #f56c6c;
}

.files-icon {
  background-color: #409eff;
}

.time-icon {
  background-color: #6b7280;
}

.model-icon {
  background-color: #8557f2;
}

.status-info {
  flex: 1;
}

.status-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 5px;
}

.status-value {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
}

/* 任务信息卡片样式 */
.task-info-card {
  margin-top: 10px;
}

/* 进度部分样式 */
.task-progress-section {
  margin-top: 20px;
}

.task-progress-section h3 {
  font-size: 16px;
  margin-bottom: 15px;
  font-weight: 500;
}

.progress-info {
  margin-top: 10px;
  color: var(--text-secondary);
  text-align: right;
}

/* 错误部分样式 */
.task-error-section {
  margin-top: 20px;
}

.task-error-section h3 {
  font-size: 16px;
  margin-bottom: 15px;
  font-weight: 500;
}

.error-actions {
  margin-top: 15px;
  text-align: right;
}

/* 结果文件卡片样式 */
.result-files-card {
  margin-top: 10px;
}

.view-options {
  display: flex;
  gap: 10px;
}

/* 列表视图样式 */
.list-view {
  margin-top: 10px;
}

/* 网格视图样式 - 确保响应式布局不会导致溢出 */
.grid-view {
  margin-top: 10px;
  width: 100%;
  box-sizing: border-box;
}

/* 确保文件卡片不会导致内容溢出 */
.file-card {
  margin-bottom: 16px;
  height: 100%;
  box-sizing: border-box;
}

/* 网格视图样式 */
.grid-view {
  margin-top: 10px;
}

/* 预览卡片样式 */
.preview-card {
  margin-top: 20px;
}

.preview-container {
  width: 100%;
}

.preview-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  padding: 10px 0;
}

.preview-item {
  border-radius: 8px;
  overflow: hidden;
  background-color: var(--bg-primary);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  transition: transform 0.3s, box-shadow 0.3s;
}

.preview-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.image-container {
  width: 100%;
  height: 220px;
  overflow: hidden;
  background-color: var(--bg-secondary);
  position: relative;
}

.image-skeleton {
  width: 100%;
  height: 220px;
  background: linear-gradient(90deg, #f2f2f2 25%, #e6e6e6 50%, #f2f2f2 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.preview-info {
  padding: 10px 15px;
}

.preview-filename {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.preview-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.image-error .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

:deep(.el-image) {
  width: 100%;
  height: 100%;
  display: block;
}

:deep(.el-image img) {
  object-fit: contain;
  width: 100%;
  height: 100%;
}

/* 为小屏幕调整布局 */
@media (max-width: 768px) {
  .preview-images {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 15px;
  }

  .image-container {
    height: 180px;
  }

  .image-skeleton {
    height: 180px;
  }
}

@media (max-width: 480px) {
  .preview-images {
    grid-template-columns: 1fr;
    gap: 15px;
  }
}
</style>
