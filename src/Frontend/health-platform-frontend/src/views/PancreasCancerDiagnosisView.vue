<template>
  <div class="diagnosis-container">
    <!-- 统一头部导航栏 -->
    <div class="header-nav">
      <div class="header-left">
        <el-button type="text" @click="$router.push('/')" class="back-button">
          <el-icon class="back-icon"><ArrowLeft /></el-icon>
          <span>返回</span>
        </el-button>
        <div class="divider"></div>
        <div class="page-title">
          <!-- 更新图标 -->
          <el-icon class="page-icon"><DocumentChecked /></el-icon>
          {{ pageTitle }}
        </div>
      </div>
      <div class="header-right">
        <el-tooltip content="查看所有任务" placement="bottom" effect="light">
          <el-button
            type="primary"
            plain
            @click="$router.push('/tasks')"
            class="nav-button"
          >
            <el-icon><Document /></el-icon>
            任务管理
          </el-button>
        </el-tooltip>
        <el-dropdown trigger="click" class="user-dropdown">
          <el-avatar class="user-avatar">
            {{ userName.charAt(0).toUpperCase() }}
          </el-avatar>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="$router.push('/profile')">
                <el-icon><UserFilled /></el-icon>个人信息
              </el-dropdown-item>
              <el-dropdown-item @click="$router.push('/settings')">
                <el-icon><Setting /></el-icon>偏好设置
              </el-dropdown-item>
              <div class="dropdown-divider"></div>
              <el-dropdown-item @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <div class="diagnosis-content">
      <!-- 使用 Tabs 结构 -->
      <el-tabs v-model="activeTab" class="diagnosis-tabs">
        <el-tab-pane label="开始诊断" name="diagnosis">
          <p class="description">{{ diagnosisDescription }}</p>

          <!-- 模型选择区域 -->
          <div class="model-selection">
            <h3>选择诊断模型</h3>
            <el-radio-group v-model="selectedModel" class="model-radio-group">
              <el-radio-button
                v-for="model in filteredModels"
                :key="model.id"
                :label="model.id"
              >
                {{ model.name }}
              </el-radio-button>
            </el-radio-group>

            <!-- 选中模型的详细信息 -->
            <div class="selected-model-info" v-if="currentModel">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="模型名称">{{
                  currentModel.name
                }}</el-descriptions-item>
                <el-descriptions-item label="适用场景">{{
                  currentModel.target
                }}</el-descriptions-item>
                <el-descriptions-item label="诊断准确率">{{
                  currentModel.accuracy
                }}</el-descriptions-item>
                <el-descriptions-item label="说明">{{
                  currentModel.description
                }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </div>

          <!-- 文件上传区域 -->
          <div class="upload-section">
            <el-card class="upload-card">
              <template #header>
                <div class="card-header">
                  <!-- 更新标题 -->
                  <h3>上传影像文件进行诊断</h3>
                  <div class="header-actions">
                    <el-button
                      v-if="isTestEnv"
                      type="warning"
                      @click="addTestFiles"
                      size="small"
                    >
                      <el-icon><Plus /></el-icon> 添加测试文件
                    </el-button>
                    <el-button
                      v-if="fileList.length > 0"
                      type="danger"
                      @click="clearFiles"
                      :disabled="isUploading || isProcessing"
                      size="small"
                    >
                      <el-icon><Delete /></el-icon> 清空文件
                    </el-button>
                  </div>
                </div>
              </template>

              <!-- 无文件时显示上传区域 -->
              <div v-if="fileList.length === 0" class="upload-area">
                <el-upload
                  class="upload-box"
                  drag
                  :action="uploadAction"
                  :headers="uploadHeaders"
                  :data="uploadData"
                  name="files"
                  :on-progress="handleProgress"
                  :on-success="handleSuccess"
                  :on-error="handleError"
                  :on-change="handleChange"
                  :on-exceed="handleExceed"
                  :before-upload="beforeUpload"
                  :limit="10"
                  :file-list="[]"
                  multiple
                  :show-file-list="false"
                >
                  <el-icon class="upload-icon"><upload-filled /></el-icon>
                  <div class="upload-text">
                    <span class="upload-title">点击或拖拽文件到此区域上传</span>
                    <p class="upload-hint">
                      支持DICOM、NIfTI、JPEG格式的医学影像文件
                    </p>
                  </div>
                </el-upload>
              </div>

              <!-- 有文件时显示文件列表 -->
              <div v-else class="file-list-area">
                <!-- 紧凑的上传按钮 -->
                <div class="compact-upload">
                  <el-upload
                    :action="uploadAction"
                    :headers="uploadHeaders"
                    :data="uploadData"
                    name="files"
                    :on-progress="handleProgress"
                    :on-success="handleSuccess"
                    :on-error="handleError"
                    :on-change="handleChange"
                    :on-exceed="handleExceed"
                    :before-upload="beforeUpload"
                    :limit="10"
                    :file-list="[]"
                    multiple
                    :show-file-list="false"
                  >
                    <el-button type="primary" :disabled="isProcessing">
                      <el-icon><Plus /></el-icon> 添加更多文件
                    </el-button>
                  </el-upload>
                </div>

                <!-- 文件列表 -->
                <el-table
                  :data="fileList"
                  style="width: 100%"
                  class="files-table"
                >
                  <el-table-column
                    prop="name"
                    label="文件名"
                    show-overflow-tooltip
                  >
                    <template #default="scope">
                      <div class="file-name-cell">
                        <el-icon
                          v-if="scope.row.status === 'success'"
                          class="file-status-icon success"
                          ><Check
                        /></el-icon>
                        <el-icon
                          v-else-if="scope.row.status === 'error'"
                          class="file-status-icon error"
                          ><Close
                        /></el-icon>
                        <el-icon
                          v-else-if="scope.row.status === 'uploading'"
                          class="file-status-icon uploading"
                          ><Loading
                        /></el-icon>
                        <span>{{ scope.row.name }}</span>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="size" label="大小" width="100">
                    <template #default="scope">
                      {{ formatFileSize(scope.row.size) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                      <el-tag :type="getFileStatusType(scope.row.status)">
                        {{ getFileStatusText(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="80">
                    <template #default="scope">
                      <el-button
                        type="danger"
                        size="small"
                        circle
                        @click="removeFile(scope.$index)"
                        :disabled="
                          scope.row.status === 'uploading' || isProcessing
                        "
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <!-- 上传进度展示 -->
              <div class="upload-progress" v-if="isUploading">
                <div class="progress-header">
                  <span>正在上传: {{ currentFileName }}</span>
                  <span>{{ uploadPercent }}%</span>
                </div>
                <el-progress
                  :percentage="uploadPercent"
                  :status="uploadStatus"
                  :indeterminate="uploadStatus === 'warning'"
                />
              </div>
            </el-card>

            <!-- 处理中状态 -->
            <div class="processing-status" v-if="isProcessing">
              <el-card class="processing-card">
                <div class="processing-content">
                  <el-progress
                    type="dashboard"
                    :percentage="processingPercent"
                    :status="processingStatus"
                    class="processing-progress"
                  >
                    <template #default="{ percentage }">
                      <span class="percentage-value">{{ percentage }}%</span>
                      <span class="percentage-label">影像诊断中</span>
                    </template>
                  </el-progress>
                  <div class="processing-info">
                    <!-- 更新标题以包含模型名称 -->
                    <h4>
                      {{ currentModel?.name || "选定模型" }}正在分析您的影像文件
                    </h4>
                    <p class="processing-desc">
                      系统正在识别和分析图像中的潜在病灶区域，请耐心等待...
                    </p>
                  </div>
                </div>
              </el-card>
            </div>

            <!-- 开始诊断按钮 -->
            <div
              class="action-buttons"
              v-if="fileList.length > 0 && !isProcessing"
            >
              <el-button
                type="primary"
                :disabled="!canStartProcess"
                @click="startProcess"
                :loading="isProcessing"
                size="large"
                class="start-button"
              >
                <el-icon><Search /></el-icon> 开始诊断分析
              </el-button>
            </div>
          </div>
        </el-tab-pane>

        <!-- 模型说明 Tab -->
        <el-tab-pane label="模型说明" name="model-info">
          <div class="model-info-container">
            <h3>可用诊断模型列表</h3>
            <el-collapse v-model="activeCollapse">
              <el-collapse-item
                v-for="model in filteredModels"
                :key="model.id"
                :title="model.name"
                :name="model.id"
              >
                <div class="model-details">
                  <div class="model-detail-item">
                    <strong>适用场景：</strong> {{ model.target }}
                  </div>
                  <div class="model-detail-item">
                    <strong>诊断准确率：</strong> {{ model.accuracy }}
                  </div>
                  <div class="model-detail-item">
                    <strong>模型描述：</strong> {{ model.description }}
                  </div>
                  <div class="model-detail-item" v-if="model.reference">
                    <strong>参考文献：</strong>
                    <el-link
                      type="primary"
                      :href="model.reference"
                      target="_blank"
                      >查看相关文献</el-link
                    >
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>

            <div class="model-usage-guide">
              <h3>使用指南</h3>
              <ol>
                <li>在"开始诊断"选项卡中选择适合您需求的诊断模型</li>
                <li>上传需要分析的医学影像文件（DICOM、NIfTI或JPEG格式）</li>
                <li>点击"开始诊断分析"按钮启动AI分析过程</li>
                <li>等待处理完成后，系统将展示诊断结果或提交任务</li>
              </ol>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
// 引入 watch
import { ref, computed, onMounted, watch } from "vue";
import {
  UploadFilled,
  Delete,
  ArrowLeft,
  Check,
  Close,
  Plus,
  Loading,
  Search,
  DocumentChecked,
  UserFilled,
  Setting,
  SwitchButton,
  Document,
  // 可能需要 Operation 图标，如果模型说明部分用到
  Operation,
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter } from "vue-router";
import axios from "axios";

const router = useRouter();
const userName = ref(localStorage.getItem("userName") || "用户");
const userId = ref(localStorage.getItem("userId") || "");

// 添加 Tabs 和 Collapse 相关状态
const activeTab = ref("diagnosis"); // 默认显示诊断Tab
const activeCollapse = ref([]); // 用于模型说明的折叠面板

// 环境标识
const isTestEnv = computed(() => import.meta.env.VITE_IS_TEST === "true");

const handleLogout = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("userName");
  localStorage.removeItem("userId"); // 确保也移除userId
  router.push("/login");
};

// 页面标题
const pageTitle = ref("胰腺癌辅助诊断");

// 描述信息
const diagnosisDescription = computed(() => {
  return "上传胰腺CT/MRI影像文件，选择合适的AI模型进行胰腺癌风险分析。";
});

// --- 添加模型相关数据和逻辑 ---
// 模拟的诊断模型数据
const allModels = ref([
  {
    id: "RadiomicsML",
    name: "RadiomicsML 胰腺癌检测模型",
    target: "胰腺CT增强扫描",
    accuracy: "约 92.5%",
    description: "基于RadiomicsML架构，用于检测CT影像中是否存在可疑的胰腺癌病灶。",
    reference: "https://arxiv.org/abs/1512.03385", // 示例文献
    type: "pancreas-cancer", // 标识模型类型
  },
  {
    id: "efficientnet-cancer-staging",
    name: "EfficientNet 胰腺癌分期模型",
    target: "胰腺MRI多模态影像",
    accuracy: "约 89.8%",
    description: "利用EfficientNet进行特征提取，结合临床信息辅助判断胰腺癌分期。",
    reference: "https://arxiv.org/abs/1905.11946", // 示例文献
    type: "pancreas-cancer",
  },
  {
    id: "transformer-lesion-analysis",
    name: "Transformer 病灶分析模型",
    target: "胰腺CT/MRI病灶区域",
    accuracy: "约 94.1%",
    description: "采用Vision Transformer对病灶区域进行深入分析，评估恶性风险。",
    reference: "https://arxiv.org/abs/2010.11929", // 示例文献
    type: "pancreas-cancer",
  },
  // 可以添加更多模拟模型
]);

// 过滤后的模型 (当前视图始终显示所有胰腺癌模型)
const filteredModels = computed(() => {
  // 在这个视图中，我们总是显示所有 'pancreas-cancer' 类型的模型
  return allModels.value.filter(model => model.type === 'pancreas-cancer');
});

// 当前选中的模型ID
const selectedModel = ref("");

// 默认选中第一个可用模型
watch(
  filteredModels,
  (newModels) => {
    if (
      newModels.length > 0 &&
      (!selectedModel.value ||
        !newModels.find((m) => m.id === selectedModel.value))
    ) {
      selectedModel.value = newModels[0].id;
      // 默认展开第一个模型的说明
      if (activeCollapse.value.length === 0) {
         activeCollapse.value = [newModels[0].id];
      }
    } else if (newModels.length === 0) {
        selectedModel.value = ""; // 如果没有可用模型，清空选择
    }
  },
  { immediate: true }
);

// 当前选中的模型完整信息
const currentModel = computed(() => {
  return allModels.value.find((model) => model.id === selectedModel.value);
});
// --- 模型相关数据和逻辑结束 ---


// 上传相关状态
const fileList = ref([]);
const isUploading = ref(false);
const uploadPercent = ref(0);
const uploadStatus = ref("");
const currentFileName = ref("");
const isProcessing = ref(false);
const processingPercent = ref(0);
const processingStatus = ref("");

// 上传请求头
const uploadHeaders = computed(() => {
  const headers = {
    Authorization: `Bearer ${localStorage.getItem("token") || ""}`,
  };
  if (isTestEnv.value) {
    headers["X-Test-Environment"] = "true";
  }
  return headers;
});

// 上传的额外数据
const uploadData = computed(() => {
  return {
    userId: userId.value,
    // 可以添加诊断类型等额外参数
    // diagnosisType: 'pancreas-cancer'
  };
});

// 上传地址 - 可能需要修改为诊断服务的上传地址
const uploadAction = computed(() => {
  if (isTestEnv.value) {
    // 使用与分割相同的模拟上传或指定新的模拟地址
    return "api/mock/diagnosis/upload"; // 假设有单独的模拟上传
  }
  // 生产环境上传地址 - **需要确认诊断服务的实际上传接口**
  return "/health-platform/api/file-service/file-upload"; // 暂时使用与分割相同的地址
});

// 计算属性：是否可以启动处理 (增加模型选择判断)
const canStartProcess = computed(() => {
  return (
    fileList.value.length > 0 &&
    !isUploading.value &&
    !fileList.value.some((file) => file.status === "uploading") &&
    !isProcessing.value &&
    !!selectedModel.value // 必须选中一个模型
  );
});

// 上传前检查文件 (与分割视图类似)
const beforeUpload = (file) => {
  console.log(`准备上传文件: ${file.name}, 大小: ${formatFileSize(file.size)}`);
  const acceptedTypes = [
    "application/dicom",
    "image/jpeg",
    "image/dcm",
    ".nii",
    ".dcm",
    ".dicom",
  ];
  const isAcceptedType =
    acceptedTypes.includes(file.type) ||
    file.name.endsWith(".dcm") ||
    file.name.endsWith(".dicom") ||
    file.name.endsWith(".nii") ||
    file.name.endsWith(".nii.gz");

  if (!isAcceptedType && !isTestEnv.value) { // 测试环境允许任何类型
    ElMessage.error("请上传DICOM、NIfTI或JPEG格式的医学影像文件");
    return false;
  }

  const isLessThan100MB = file.size / 1024 / 1024 < 100;
  if (!isLessThan100MB) {
    ElMessage.error("文件大小不能超过100MB");
    return false;
  }

  const totalSize =
    fileList.value.reduce((total, f) => total + (f.size || 0), 0) + file.size;
  const isLessThan500MB = totalSize / 1024 / 1024 < 500;
  if (!isLessThan500MB) {
    ElMessage.error("总文件大小不能超过500MB");
    return false;
  }

  if (isTestEnv.value) {
    console.log("测试环境: 允许上传任何文件类型");
    return true;
  }

  return true;
};

// 处理上传进度 (与分割视图类似)
const handleProgress = (event, file) => {
  isUploading.value = true;
  currentFileName.value = file.name;
  uploadPercent.value = Math.round(event.percent);
  uploadStatus.value = "warning";

  const existingFile = fileList.value.find((f) => f.uid === file.uid);
  if (!existingFile) {
    fileList.value.push({
      uid: file.uid,
      name: file.name,
      size: file.size,
      status: "uploading",
    });
  } else {
     // 更新已存在文件的状态
     const index = fileList.value.findIndex((f) => f.uid === file.uid);
     if (index !== -1) {
       fileList.value[index].status = "uploading";
     }
  }

  // 测试环境模拟成功
  if (isTestEnv.value && event.percent >= 95) {
    if (file.status !== "success") {
      setTimeout(() => {
        handleSuccess(
          {
            fileId: `mock_diag_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
            fileName: file.name,
            success: true,
          },
          file
        );
      }, 200);
    }
  }
};

// 处理上传成功 (与分割视图类似，注意提取 fileId 的逻辑)
const handleSuccess = (response, file) => {
  isUploading.value = false;
  uploadStatus.value = "success";
  uploadPercent.value = 100;
  console.log("文件上传成功，服务器响应:", response);

  let fileId = null;
  if (Array.isArray(response)) {
    if (response.length === 1) {
      fileId = response[0];
    } else {
      const fileName = file.name;
      const baseName = fileName.substring(0, fileName.lastIndexOf(".")) || fileName;
      const matchedFile = response.find((item) => item.includes(baseName));
      fileId = matchedFile || response[0];
    }
  } else if (response && response.data !== undefined) {
    if (Array.isArray(response.data)) {
      if (response.data.length === 1) {
        fileId = response.data[0];
      } else {
        const fileName = file.name;
        const baseName = fileName.substring(0, fileName.lastIndexOf(".")) || fileName;
        const matchedFile = response.data.find((item) => item.includes(baseName));
        fileId = matchedFile || response.data[0];
      }
    } else {
      fileId = response.data;
    }
  } else if (response && response.fileId) {
    fileId = response.fileId;
  } else if (typeof response === "string") {
    fileId = response;
  }

  if (!fileId) {
    console.warn(`无法从响应中提取文件 ${file.name} 的ID，使用随机ID`);
    fileId = `file_diag_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
  }

  const index = fileList.value.findIndex((item) => item.uid === file.uid);
  if (index !== -1) {
    fileList.value[index].status = "success";
    // 这里要确保 response 是对象，包含 fileId
    fileList.value[index].response = {
      fileId: fileId,
      fileName: file.name,
      originalResponse: response,
      success: true,
    };
    console.log(`文件 ${file.name} 上传成功并更新状态，ID: ${fileId}`);
  } else {
    fileList.value.push({
      uid: file.uid,
      name: file.name,
      size: file.size,
      status: "success",
      response: {
        fileId: fileId,
        fileName: file.name,
        originalResponse: response,
        success: true,
      },
    });
    console.log(`文件 ${file.name} 未在列表中找到，手动添加，ID: ${fileId}`);
  }

  ElMessage.success(`${file.name} 上传成功`);
  setTimeout(() => {
    if (!isUploading.value) {
      currentFileName.value = "";
    }
  }, 500);
};

// 处理上传失败 (与分割视图类似)
const handleError = (err, file) => {
  console.error("文件上传失败:", err);
  isUploading.value = false;
  uploadStatus.value = "exception";

  let errorMessage = "上传失败";
  if (err.response && err.response.data) {
    errorMessage = err.response.data.message || err.response.data;
  } else if (err.message) {
    errorMessage = err.message;
  }

  // 测试环境模拟成功
  if (isTestEnv.value) {
    console.log("测试/开发环境: 模拟上传成功:", file.name);
    ElMessage({
      message: `测试环境: 模拟上传成功: ${file.name}`,
      type: "success",
      duration: 2000,
    });
    const index = fileList.value.findIndex((item) => item.uid === file.uid);
    const mockFileId = `mock_diag_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
    if (index !== -1) {
      fileList.value[index].status = "success";
      fileList.value[index].response = { fileId: mockFileId, fileName: file.name, success: true };
    } else {
      fileList.value.push({
        uid: file.uid, name: file.name, size: file.size, status: "success",
        response: { fileId: mockFileId, fileName: file.name, success: true },
      });
    }
    setTimeout(() => {
      uploadPercent.value = 0;
      if (!isUploading.value) currentFileName.value = "";
    }, 500);
    return;
  }

  ElMessage.error(`${file.name} 上传失败: ${errorMessage}`);
  const index = fileList.value.findIndex((item) => item.uid === file.uid);
  if (index !== -1) {
    fileList.value[index].status = "error";
  }
};

// 处理文件变化 (与分割视图类似)
const handleChange = (file, uploadedFiles) => {
  console.log(`文件状态变更: ${file.name}, 状态: ${file.status}`);
  const existingFile = fileList.value.find((f) => f.uid === file.uid);

  if (!existingFile) {
    fileList.value.push({
      uid: file.uid,
      name: file.name,
      size: file.size,
      status: file.status || "waiting",
      response: file.response,
    });
    console.log(`文件 ${file.name} 已添加到列表中，状态: ${file.status || "waiting"}`);

    // 测试环境模拟上传
    if (isTestEnv.value && file.status !== "success" && file.status !== 'uploading') {
        console.log(`测试环境: 立即开始模拟上传 ${file.name}`);
        const index = fileList.value.findIndex((f) => f.uid === file.uid);
        if (index !== -1) {
            fileList.value[index].status = "uploading"; // 标记为上传中

            // 模拟进度
            isUploading.value = true;
            currentFileName.value = file.name;
            uploadStatus.value = "warning";
            let progress = 0;
            uploadPercent.value = progress;

            const progressInterval = setInterval(() => {
                progress += 10;
                uploadPercent.value = Math.min(progress, 100); // 确保不超过100

                if (progress >= 100) {
                    clearInterval(progressInterval);
                    setTimeout(() => {
                        const mockResponse = {
                            fileId: `mock_diag_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
                            fileName: file.name,
                            success: true,
                        };
                        handleSuccess(mockResponse, { uid: file.uid, name: file.name, size: file.size, status: 'success' });
                    }, 200);
                }
            }, 100);
        }
    }

  } else {
    const index = fileList.value.findIndex((f) => f.uid === file.uid);
    if (index !== -1) {
      // 仅当新状态不是 undefined 时才更新
      if (file.status) {
        fileList.value[index].status = file.status;
      }
      // 仅当新响应不是 undefined 时才更新
      if (file.response) {
        fileList.value[index].response = file.response;
      }
      console.log(`文件 ${file.name} 状态更新为: ${fileList.value[index].status}`);
    }
  }
};


// 处理超出限制 (与分割视图类似)
const handleExceed = (files) => {
  ElMessage.warning(`最多只能上传10个文件，当前已超出限制`);
};

// 删除文件 (与分割视图类似)
const removeFile = (index) => {
  fileList.value.splice(index, 1);
};

// 清空文件列表 (与分割视图类似)
const clearFiles = () => {
  if (fileList.value.length > 0) {
    ElMessageBox.confirm("确定要清空所有文件吗?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        fileList.value = [];
        ElMessage.success("已清空文件列表");
      })
      .catch(() => {});
  }
};

// 开始处理 - **修改为调用诊断接口，并包含模型信息**
const startProcess = async () => {
  if (!canStartProcess.value) {
     if (fileList.value.length === 0) {
        ElMessage.warning("请先上传文件");
     } else if (!selectedModel.value) {
        ElMessage.warning("请选择一个诊断模型");
     } else {
        ElMessage.warning("请等待当前上传完成");
     }
    return;
  }

  try {
    isProcessing.value = true;
    processingStatus.value = "warning";
    processingPercent.value = 0;

    // 获取选中的模型信息
    const modelInfo = currentModel.value;
    ElMessage.info(`正在使用 ${modelInfo?.name || '选定模型'} 进行诊断分析`);
    console.log("fileList 当前内容：", JSON.stringify(fileList.value, null, 2));
    // 准备请求数据
    fileList.value.forEach(file => {
      if (Array.isArray(file.response)) {
        file.response = {
          fileId: file.response[0],
          originalResponse: file.response,
          success: true,
        };
      }
    });
    const fileIds = fileList.value
      .filter((file) => file.status === "success" && file.response?.fileId)
      .map((file) => file.response.fileId);
    

    //打印文件ID
    console.log("提取的文件ID:", fileIds);

    if (fileIds.length === 0) {
        ElMessage.error("没有成功上传的文件可供处理");
        isProcessing.value = false;
        return;
    }

    console.log("提取的用于诊断的文件ID:", fileIds);

    // 准备发送到诊断服务的请求体 - **包含模型ID**
    const requestData = {
      userid: userId.value, // 用户ID，若无则用默认
      fileNames: fileIds, // 这里用 fileIds，确保是已提取的文件ID数组
      modelName: currentModel.value.id, // 选中的模型ID
      flag: "pancreas-cancer", // 用页面标题作为flag
    };

    console.log("准备发送诊断请求:", requestData);

    // 模拟进度增长 (与分割视图类似)
    let progressCompleted = false;
    const interval = setInterval(() => {
      let step = processingPercent.value < 80 ? 5 : 2;
      processingPercent.value = Math.min(processingPercent.value + step, 100);

      if (processingPercent.value >= 100) {
        clearInterval(interval);
        progressCompleted = true;
        processingStatus.value = "success";

        setTimeout(() => {
          isProcessing.value = false;
          ElMessage.success("诊断分析任务已提交");
          setTimeout(() => {
            router.push("/tasks");
          }, 500);
        }, 1000);
      }
    }, 200);

    // **修改 API 路径为诊断服务的路径**
    // const apiUrl = "diagnosis-service/start-analysis"; // 假设的诊断服务API路径
    // 沿用分割的模拟路径，需要根据实际情况修改
    const apiUrl = "file-service/sendToFastAPI"; // 假设诊断也用这个入口

    // 实际调用后端API
    if (isTestEnv.value) {
      console.log("测试环境: 模拟调用诊断API接口");
      setTimeout(() => {
        console.log("测试环境诊断API模拟请求完成");
      }, 1000);
    } else {
      console.log("诊断API请求发送中...");
      // 发送请求，不阻塞前端
      axios.post(apiUrl, requestData, { timeout: 0 }) // 使用修改后的 requestData
        .then((res) => {
          console.log("诊断API请求成功发送，状态码:", res.status);
        })
        .catch((err) => {
          console.error("诊断API请求发送失败，但继续执行流程:", err);
          ElMessage.warning("诊断请求提交过程中出现问题，但任务可能已被接收");
        });
    }

    // 发送通知 (与分割视图类似)
    if (progressCompleted && "Notification" in window) {
      if (Notification.permission === "granted") {
        new Notification(`${pageTitle.value}任务已提交`, {
          body: "您的影像诊断分析任务已提交到服务器",
          icon: "/favicon.ico",
        });
      } else if (Notification.permission !== "denied") {
        Notification.requestPermission();
      }
    }

  } catch (error) {
    processingStatus.value = "exception";
    console.error("诊断请求失败:", error);

    if (isTestEnv.value) {
      console.warn("测试环境: 诊断处理发生错误，但会继续流程");
      ElMessage({ message: "测试环境：诊断处理出现异常，但会继续展示流程", type: "warning", duration: 2000 });
      setTimeout(() => {
        processingPercent.value = 100;
        processingStatus.value = "success";
        isProcessing.value = false;
        ElMessage.success("测试环境：诊断处理已完成");
        setTimeout(() => { router.push("/tasks"); }, 500);
      }, 1000);
      return;
    }

    ElMessage.error("诊断处理失败: " + (error.response?.data?.message || error.message || "未知错误"));
    isProcessing.value = false;
  }
};

// 格式化文件大小 (与分割视图相同)
const formatFileSize = (size) => {
  if (!size) return "0 B";
  if (size < 1024) return size + " B";
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + " KB";
  return (size / 1024 / 1024).toFixed(2) + " MB";
};

// 获取文件状态类型 (与分割视图相同)
const getFileStatusType = (status) => {
  switch (status) {
    case "success": return "success";
    case "error": return "danger";
    case "uploading": return "warning";
    default: return "info";
  }
};

// 获取文件状态文本 (与分割视图相同)
const getFileStatusText = (status) => {
  switch (status) {
    case "success": return "上传成功";
    case "error": return "上传失败";
    case "uploading": return "上传中";
    case "waiting": return "等待上传";
    default: return "等待上传";
  }
};

// 测试环境特有方法：添加示例文件 (与分割视图类似)
const addTestFiles = () => {
  if (!isTestEnv.value) return;
  const testFiles = [
    { name: "测试CT影像1.dcm", size: 6 * 1024 * 1024 },
    { name: "测试MRI影像2.nii.gz", size: 12 * 1024 * 1024 },
  ];
  testFiles.forEach((testFile, index) => {
    const uid = `mock-diag-${Date.now()}-${index}`;
    const file = {
      uid, name: testFile.name, size: testFile.size, status: "success",
      response: { fileId: `mock_diag_file_${uid}`, success: true },
    };
    fileList.value.push(file);
  });
  ElMessage.success("已添加测试文件");
};

// 组件挂载时的处理
onMounted(() => {
  console.log("胰腺癌诊断视图已挂载");
  // 确保默认选中模型
  if (filteredModels.value.length > 0 && !selectedModel.value) {
    selectedModel.value = filteredModels.value[0].id;
  }
  // 测试环境的 XHR 拦截逻辑可以保留或移除，取决于是否需要模拟上传
});

</script>

<style scoped>
/* 复制 SegmentationView.vue 的样式，并将类名 .segmentation-container 改为 .diagnosis-container */
/* ... (复制 SegmentationView.vue 的 <style scoped> 内容) ... */

/* 页面容器样式 */
.diagnosis-container {
  padding: 0 0 40px;
  min-height: 100vh;
  background-color: var(--bg-secondary, #f5f7fa);
  position: relative;
  max-width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

/* 头部导航栏样式 */
.header-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 24px;
  background-color: var(--card-bg, #ffffff);
  border-bottom: 1px solid var(--border-color, #e8eaed);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  position: sticky;
  top: 0;
  z-index: 100;
  margin-bottom: 0; /* 移除与下方内容的间距 */
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary, #303133);
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-icon {
  color: var(--primary-color, #409eff);
  font-size: 20px;
}

.divider {
  height: 24px;
  width: 1px;
  background-color: var(--border-color, #e8eaed);
  margin: 0 4px;
}

.nav-button {
  border-radius: 8px;
  padding: 8px 16px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
}

.user-dropdown {
  margin-left: 10px;
}

.nav-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.user-dropdown {
  cursor: pointer;
}

.user-avatar {
  background-color: var(--primary-color, #409eff);
  color: #fff;
  font-size: 14px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.back-button {
  display: flex;
  align-items: center;
  font-size: 15px;
  color: var(--text-secondary, #606266);
  padding: 8px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.back-button:hover {
  color: var(--primary-color, #409eff);
  background-color: rgba(64, 158, 255, 0.1);
  transform: translateX(-3px);
}

.back-icon {
  margin-right: 4px;
  font-size: 16px;
}

/* 下拉菜单自定义样式 */
:deep(.el-dropdown-menu) {
  padding: 0;
  border-radius: 10px;
  overflow: hidden;
  width: 220px;
}

.dropdown-divider {
  height: 1px;
  background-color: var(--border-color, #e8eaed);
  margin: 4px 0;
}

:deep(.el-dropdown-item) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
}

:deep(.el-dropdown-item i) {
  font-size: 16px;
  margin-right: 0;
}

/* 内容区域 */
.diagnosis-content {
  /* 保持与 SegmentationView 一致或根据需要调整 */
  max-width: 1100px;
  margin: 24px auto 0;
  padding: 30px;
  background-color: var(--card-bg, #ffffff);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
  box-sizing: border-box;
}

/* --- 添加 Tabs 相关样式 --- */
.diagnosis-tabs {
  margin-bottom: 20px;
}

:deep(.el-tabs__header) {
  margin-bottom: 25px;
}

:deep(.el-tabs__nav) {
  display: flex;
  width: 100%;
}

:deep(.el-tabs__item) {
  flex: 1;
  text-align: center;
  font-size: 16px;
}
/* --- Tabs 相关样式结束 --- */


/* 描述文本 */
.description {
  text-align: center;
  color: var(--text-secondary);
  margin-bottom: 30px;
  font-size: 16px;
  line-height: 1.6;
}

/* --- 添加模型选择区域样式 --- */
.model-selection {
  margin-bottom: 30px;
  padding: 20px;
  border-radius: 8px;
  background-color: rgba(64, 158, 255, 0.05);
  border: 1px solid rgba(64, 158, 255, 0.1);
}

.model-selection h3 {
  margin-bottom: 15px;
  color: var(--text-primary);
  font-weight: 500;
}

.model-radio-group {
  margin-bottom: 20px;
  width: 100%;
  display: flex;
}

:deep(.el-radio-button) {
  flex: 1;
}

:deep(.el-radio-button__inner) {
  width: 100%;
  text-align: center;
}

.selected-model-info {
  margin-top: 20px;
}
/* --- 模型选择区域样式结束 --- */


/* 上传区域样式 */
.upload-section {
  margin-top: 20px; /* 调整与描述/模型选择的间距 */
}

.upload-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.upload-area {
  padding: 10px 0;
}

.upload-box {
  width: 100%;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  padding: 40px 0;
  text-align: center;
  transition: border-color 0.3s;
}

.upload-box:hover {
  border-color: var(--primary-color);
}

.upload-icon {
  font-size: 64px;
  color: var(--primary-color);
  margin-bottom: 16px;
}

.upload-title {
  font-size: 18px;
  color: var(--text-primary);
}

.upload-hint {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 8px;
}

/* 文件列表区域 */
.file-list-area {
  padding: 10px 0;
}

.compact-upload {
  margin-bottom: 15px;
  display: flex;
  justify-content: flex-end;
}

.files-table {
  margin-bottom: 15px;
}

.file-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-status-icon {
  font-size: 16px;
}

.file-status-icon.success { color: #67c23a; }
.file-status-icon.error { color: #f56c6c; }
.file-status-icon.uploading {
  color: #e6a23c;
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 上传进度样式 */
.upload-progress {
  margin-top: 15px;
  padding: 15px;
  border-radius: 8px;
  background-color: #f9f9f9;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 14px;
}


/* 处理状态样式 */
.processing-status {
  margin: 20px 0;
}

.processing-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
}

.processing-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.processing-progress {
  margin-bottom: 20px;
}

.percentage-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
}

.percentage-label {
  display: block;
  color: #909399;
  font-size: 16px;
  margin-top: 4px;
}

.processing-info {
  margin-top: 20px;
  text-align: center;
}

.processing-info h4 {
  font-size: 18px;
  margin-bottom: 10px;
  color: var(--text-primary);
}

.processing-desc {
  color: var(--text-secondary);
  font-size: 14px;
}


/* 操作按钮样式 */
.action-buttons {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.start-button {
  padding: 12px 30px;
  font-size: 16px;
}

/* --- 添加模型信息区域样式 --- */
.model-info-container {
  padding: 10px;
}

.model-info-container h3 {
  margin-bottom: 20px;
  color: var(--text-primary);
  font-weight: 500;
}

.model-details {
  padding: 5px 10px;
}

.model-detail-item {
  margin-bottom: 10px;
  line-height: 1.6;
}

.model-usage-guide {
  margin-top: 40px;
  padding: 20px;
  background-color: rgba(64, 158, 255, 0.05);
  border-radius: 8px;
}

.model-usage-guide ol {
  padding-left: 20px;
  margin-top: 15px;
}

.model-usage-guide ol li {
  margin-bottom: 10px;
  color: var(--text-primary);
}
/* --- 模型信息区域样式结束 --- */


/* 确保表格不会导致水平滚动 */
:deep(.el-table) {
  width: 100% !important;
  overflow-x: auto;
}

/* 响应式布局调整 */
@media (max-width: 768px) {
  .header-nav {
    flex-direction: column;
    padding: 10px;
    gap: 10px;
  }
  .diagnosis-content {
    padding: 20px;
  }
  /* 使模型选择按钮垂直排列 */
  .model-radio-group {
    flex-direction: column;
    gap: 10px;
  }
  :deep(.el-radio-button:first-child .el-radio-button__inner) {
    border-radius: 4px 4px 0 0;
  }
  :deep(.el-radio-button:last-child .el-radio-button__inner) {
    border-radius: 0 0 4px 4px;
  }
}
</style>
