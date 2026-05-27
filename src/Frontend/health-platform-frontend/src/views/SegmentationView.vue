<template>
  <div class="segmentation-container">
    <!-- 统一头部导航栏 -->
    <!-- 现代化头部导航栏 -->
    <div class="header-nav">
      <div class="header-left">
        <el-button type="text" @click="$router.push('/')" class="back-button">
          <el-icon class="back-icon"><ArrowLeft /></el-icon>
          <span>返回</span>
        </el-button>
        <div class="divider"></div>
        <div class="page-title">
          <el-icon class="page-icon"><Operation /></el-icon>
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
              <!-- <div class="dropdown-header"> -->
              <!-- <el-avatar class="dropdown-avatar">{{
                  userName.charAt(0).toUpperCase()
                }}</el-avatar> -->
              <!-- <div class="dropdown-user-info"> -->
              <!-- <div class="dropdown-username">{{ userName || "用户" }}</div> -->
              <!-- <div class="dropdown-role">医疗专家</div> -->
              <!-- </div> -->
              <!-- </div> -->
              <!-- <div class="dropdown-divider"></div> -->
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

    <!-- <div class="alert-wrapper">
      <el-alert
        :title="alertTitle"
        :description="alertDescription"
        type="info"
        :closable="false"
        center
        show-icon
        class="segmentation-alert"
      />
    </div> -->

    <div class="segmentation-content">
      <!-- <h1 class="segmentation-title">{{ pageTitle }}</h1> -->

      <el-tabs v-model="activeTab" class="segmentation-tabs">
        <el-tab-pane label="上传文件" name="upload">
          <p class="description">{{ segmentationDescription }}</p>

          <!-- 模型选择区域 -->
          <div class="model-selection">
            <h3>选择分割模型</h3>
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
                <el-descriptions-item label="适用目标">{{
                  currentModel.target
                }}</el-descriptions-item>
                <el-descriptions-item label="准确率">{{
                  currentModel.accuracy
                }}</el-descriptions-item>
                <el-descriptions-item label="说明">{{
                  currentModel.description
                }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </div>

          <!-- 文件上传区域 - 重新设计的上传和文件列表部分 -->
          <div class="upload-section">
            <el-card class="upload-card">
              <template #header>
                <div class="card-header">
                  <h3>上传影像文件</h3>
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
                      <span class="percentage-label">影像处理中</span>
                    </template>
                  </el-progress>
                  <div class="processing-info">
                    <h4>
                      {{ currentModel?.name || "选定模型" }}正在处理您的文件
                    </h4>
                    <p class="processing-desc">
                      AI模型正在识别和分割图像中的{{
                        pageTitle.replace("分割", "")
                      }}区域，请耐心等待...
                    </p>
                  </div>
                </div>
              </el-card>
            </div>

            <!-- 开始分割按钮 -->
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
                <el-icon><VideoPlay /></el-icon> 开始分割处理
              </el-button>
            </div>
          </div>
        </el-tab-pane>
        <el-tab-pane label="模型说明" name="model-info">
          <div class="model-info-container">
            <h3>可用分割模型列表</h3>
            <el-collapse v-model="activeCollapse">
              <el-collapse-item
                v-for="model in filteredModels"
                :key="model.id"
                :title="model.name"
                :name="model.id"
              >
                <div class="model-details">
                  <div class="model-detail-item">
                    <strong>适用目标：</strong> {{ model.target }}
                  </div>
                  <div class="model-detail-item">
                    <strong>模型准确率：</strong> {{ model.accuracy }}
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
                <li>在"上传文件"选项卡中选择适合您需求的分割模型</li>
                <li>上传需要分割的医学影像文件（DICOM、NIfTI或JPEG格式）</li>
                <li>点击"开始分割处理"按钮启动AI分割过程</li>
                <li>等待处理完成后，系统将展示分割结果</li>
              </ol>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import {
  UploadFilled,
  Delete,
  ArrowLeft,
  Check,
  Close,
  Plus,
  Loading,
  VideoPlay,
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter, useRoute } from "vue-router";
import axios from "axios";

const router = useRouter();
const route = useRoute();
const activeTab = ref("upload");
const activeCollapse = ref([]);

// 在setup函数内增加
const userName = ref(localStorage.getItem("userName") || "用户");

// 获取当前用户ID
const userId = ref(localStorage.getItem("userId") || "");

// 获取路由参数
const type = computed(() => route.params.type || "pancreas"); // 默认为胰腺分割

// 环境标识
const isDev = computed(() => import.meta.env.DEV);
// 增强测试环境标识，即使VITE_IS_TEST未设置，在开发环境也当作测试环境
const isTestEnv = computed(() => import.meta.env.VITE_IS_TEST === "true");

const handleLogout = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("userName");
  router.push("/login");
};

// 根据分割类型设置页面标题和描述
const pageTitle = computed(() => {
  switch (type.value) {
    case "pancreas-cancer":
      return "胰腺癌分割";
    default:
      return "胰腺分割";
  }
});

// 根据分割类型设置提示信息
const alertTitle = computed(() => {
  return `${pageTitle.value}提示`;
});

// const alertDescription = computed(() => {
//   switch (type.value) {
//     case "pancreas-cancer":
//       return "请上传胰腺癌CT/MRI影像文件，系统将自动进行分割处理。";
//     default:
//       return "请上传胰腺CT/MRI影像文件，系统将自动进行分割处理。";
//   }
// });

// 根据分割类型设置描述信息
const segmentationDescription = computed(() => {
  switch (type.value) {
    case "pancreas-cancer":
      return "通过AI深度学习模型自动分割胰腺癌影像，精确识别癌变区域";
    default:
      return "通过AI深度学习模型自动分割胰腺影像，提取关键解剖结构";
  }
});

// 完整的模型数据
const allModels = [
  {
    id: "nnunet-pancreas",
    name: "nnUNet 胰腺专用模型",
    target: "胰腺CT/MRI图像",
    accuracy: "94.8%",
    description: "针对胰腺分割优化的nnUNet模型，可准确识别胰腺轮廓和内部结构。",
    reference: "https://arxiv.org/pdf/2404.09556",
    type: "pancreas",
  },
  {
    id: "transunet-pancreas",
    name: "TransUNet 胰腺专用模型",
    target: "胰腺CT/MRI图像",
    accuracy: "96.2%",
    description: "结合Transformer和nnUNet的混合架构，特别适用于胰腺分割任务。",
    reference: "https://arxiv.org/pdf/2102.04306",
    type: "pancreas",
  },
  {
    id: "unet-pancreas-cancer",
    name: "nnUNet 胰腺癌专用模型",
    target: "胰腺癌CT/MRI图像",
    accuracy: "93.5%",
    description:
      "针对胰腺癌分割优化的nnUNet模型，可准确识别肿瘤边界和扩散区域。",
    reference: "https://arxiv.org/abs/1505.04597",
    type: "pancreas-cancer",
  },
  {
    id: "attention-pancreas-cancer",
    name: "注意力增强胰腺癌模型",
    target: "胰腺癌CT/MRI图像",
    accuracy: "95.6%",
    description:
      "采用注意力机制增强的深度学习模型，特别针对胰腺癌的不同分期进行了优化。",
    reference: "https://arxiv.org/abs/1804.03999",
    type: "pancreas-cancer",
  },
  {
    id: "transunet-multi",
    name: "TransUNet 通用模型",
    target: "多器官分割",
    accuracy: "96.1%",
    description:
      "结合Transformer和nnUNet的混合架构，适用于多种器官的分割任务，具有更强的上下文信息获取能力。",
    reference: "https://arxiv.org/abs/2102.04306",
    type: ["pancreas", "pancreas-cancer"],
  },
];

// 根据当前分割类型过滤模型
const filteredModels = computed(() => {
  return allModels.filter((model) => {
    if (Array.isArray(model.type)) {
      return model.type.includes(type.value);
    }
    return model.type === type.value || model.type === "all";
  });
});

// 当前选中的模型
const selectedModel = ref("");

// 当路由参数改变时，更新选中的模型
watch(
  filteredModels,
  (newModels) => {
    if (
      newModels.length > 0 &&
      (!selectedModel.value ||
        !newModels.find((m) => m.id === selectedModel.value))
    ) {
      selectedModel.value = newModels[0].id;
    }
  },
  { immediate: true }
);

// 当前选中的模型信息
const currentModel = computed(() => {
  return allModels.find((model) => model.id === selectedModel.value);
});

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

  // 在测试环境添加特殊的标识头
  if (isTestEnv.value) {
    headers["X-Test-Environment"] = "true";
  }

  return headers;
});

// 上传的额外数据
const uploadData = computed(() => {
  return {
    userId: userId.value,
  };
});

// 上传地址 - 使用了正确的方式
const uploadAction = computed(() => {
  if (isTestEnv.value) {
    return "api/mock/segmentation/upload";
  }
  return "/health-platform/api/file-service/file-upload";
});

// 计算属性：是否可以启动处理
const canStartProcess = computed(() => {
  return (
    fileList.value.length > 0 &&
    !isUploading.value &&
    !fileList.value.some((file) => file.status === "uploading") &&
    !isProcessing.value
  );
});

// 上传前检查文件
const beforeUpload = (file) => {
  console.log(`准备上传文件: ${file.name}, 大小: ${formatFileSize(file.size)}`);
  // 检查文件类型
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

  if (!isAcceptedType) {
    ElMessage.error("请上传DICOM、NIfTI或JPEG格式的医学影像文件");
    return false;
  }

  // 检查文件大小（100MB）
  const isLessThan100MB = file.size / 1024 / 1024 < 100;
  if (!isLessThan100MB) {
    ElMessage.error("文件大小不能超过100MB");
    return false;
  }

  // 检查总文件大小
  const totalSize =
    fileList.value.reduce((total, file) => total + file.size, 0) + file.size;
  const isLessThan500MB = totalSize / 1024 / 1024 < 500;
  if (!isLessThan500MB) {
    ElMessage.error("总文件大小不能超过500MB");
    return false;
  }

  // 测试环境下，总是返回true，允许任何类型的文件
  if (isTestEnv.value) {
    console.log("测试环境: 允许上传任何文件类型");
    return true;
  }

  return true;
};

// 处理上传进度
const handleProgress = (event, file) => {
  isUploading.value = true;
  currentFileName.value = file.name;
  uploadPercent.value = Math.round(event.percent);
  uploadStatus.value = "warning"; // 使用warning状态显示黄色进度条

  // 检查是否需要将文件添加到列表中
  const existingFile = fileList.value.find((f) => f.uid === file.uid);
  if (!existingFile) {
    fileList.value.push({
      uid: file.uid,
      name: file.name,
      size: file.size,
      status: "uploading",
    });
    console.log(`文件 ${file.name} 正在上传中，已添加到列表`);
  }

  // 测试环境中，模拟进度到达一定值时自动成功
  if (isTestEnv.value && event.percent >= 95) {
    // 防止重复触发
    if (file.status !== "success") {
      setTimeout(() => {
        handleSuccess(
          {
            fileId: `mock_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
            fileName: file.name,
            success: true,
          },
          file
        );
      }, 200);
    }
  }
};

// 修改上传成功的处理函数，以支持多文件上传响应
const handleSuccess = (response, file) => {
  isUploading.value = false;
  uploadStatus.value = "success";
  uploadPercent.value = 100;

  console.log("文件上传成功，服务器响应:", response);

  // 处理不同的响应格式
  let fileId = null;

  // 1. 如果响应是数组格式(如 ["pancreas_2757_0000_20250418025456.nii.gz"])
  if (Array.isArray(response)) {
    // 单元素数组的处理 - 直接使用第一个元素作为文件ID
    if (response.length === 1) {
      fileId = response[0];
      console.log(`从单元素数组响应中提取文件ID: ${fileId}`);
    } else {
      // 多元素数组的处理 - 尝试匹配
      const fileName = file.name;
      const baseName =
        fileName.substring(0, fileName.lastIndexOf(".")) || fileName;

      // 查找包含原始文件名的返回结果
      const matchedFile = response.find((item) => item.includes(baseName));
      fileId = matchedFile || response[0]; // 如果找不到匹配的，则使用第一个
    }
  }
  // 2. 如果响应是包装格式 {code, data, success}
  else if (response && response.data !== undefined) {
    if (Array.isArray(response.data)) {
      // 单元素数组的特殊处理
      if (response.data.length === 1) {
        fileId = response.data[0];
        console.log(`从包装响应的单元素数组中提取文件ID: ${fileId}`);
      } else {
        // 同样尝试匹配文件名
        const fileName = file.name;
        const baseName =
          fileName.substring(0, fileName.lastIndexOf(".")) || fileName;
        const matchedFile = response.data.find((item) =>
          item.includes(baseName)
        );
        fileId = matchedFile || response.data[0];
      }
    } else {
      fileId = response.data;
    }
  }
  // 3. 如果响应有fileId字段
  else if (response && response.fileId) {
    fileId = response.fileId;
  }
  // 4. 如果响应本身就是字符串
  else if (typeof response === "string") {
    fileId = response;
  }

  // 如果无法提取有效的文件标识，生成一个随机ID
  if (!fileId) {
    console.warn(`无法从响应中提取文件 ${file.name} 的ID，使用随机ID`);
    fileId = `file_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
  }

  // 更新文件状态
  const index = fileList.value.findIndex((item) => item.uid === file.uid);
  if (index !== -1) {
    fileList.value[index].status = "success";
    fileList.value[index].response = {
      fileId: fileId,
      fileName: file.name,
      originalResponse: response, // 保存原始响应，以便后续处理可能需要
      success: true,
    };
    console.log(`文件 ${file.name} 上传成功并更新状态，ID: ${fileId}`);
  } else {
    // 如果在fileList中找不到，可能是因为handleChange未被正确调用
    // 手动添加到列表中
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

  // 重置上传状态，准备下一次上传
  setTimeout(() => {
    if (!isUploading.value) {
      // 确保没有其他上传正在进行
      currentFileName.value = "";
    }
  }, 500);
};

// 修改上传失败处理函数
const handleError = (err, file) => {
  console.error("文件上传失败:", err);
  isUploading.value = false;
  uploadStatus.value = "exception";

  let errorMessage = "上传失败";

  // 尝试从错误响应中提取更有用的信息
  if (err.response && err.response.data) {
    if (typeof err.response.data === "string") {
      errorMessage = err.response.data;
    } else if (err.response.data.message) {
      errorMessage = err.response.data.message;
    }
  } else if (err.message) {
    errorMessage = err.message;
  }

  // 开发环境或测试环境下，不管是什么错误都模拟成功
  if (isTestEnv.value) {
    console.log("测试/开发环境: 模拟上传成功:", file.name);
    ElMessage({
      message: `测试环境: 模拟上传成功: ${file.name}`,
      type: "success",
      duration: 2000,
    });

    // 修改文件状态为成功
    const index = fileList.value.findIndex((item) => item.uid === file.uid);
    if (index !== -1) {
      fileList.value[index].status = "success";
      fileList.value[index].response = {
        fileId: `mock_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
        fileName: file.name,
        success: true,
      };
    } else {
      // 如果在fileList中找不到，手动添加
      fileList.value.push({
        uid: file.uid,
        name: file.name,
        size: file.size,
        status: "success",
        response: {
          fileId: `mock_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
          fileName: file.name,
          success: true,
        },
      });
    }

    // 重置上传状态
    setTimeout(() => {
      uploadPercent.value = 0;
      if (!isUploading.value) {
        currentFileName.value = "";
      }
    }, 500);

    return;
  }

  // 生产环境错误处理
  ElMessage.error(
    "处理失败: " +
      (error.response?.data?.message || error.message || "未知错误")
  );
  isProcessing.value = false;
};

// 处理文件变化
const handleChange = (file, uploadedFiles) => {
  // 将参数名从 fileList 改为 uploadedFiles
  console.log(`文件状态变更: ${file.name}, 状态: ${file.status}`);

  // 检查文件是否已经存在于我们的列表中
  const existingFile = fileList.value.find((f) => f.uid === file.uid);

  if (!existingFile) {
    // 新文件，添加到我们的列表中
    fileList.value.push({
      uid: file.uid,
      name: file.name,
      size: file.size,
      status: file.status || "waiting", // 确保有状态
      response: file.response,
    });
    console.log(
      `文件 ${file.name} 已添加到列表中，状态: ${file.status || "waiting"}`
    );

    // 测试环境中，立即模拟上传进度和成功
    if (isTestEnv.value && file.status !== "success") {
      console.log(`测试环境: 立即开始模拟上传 ${file.name}`);

      // 立即更新状态为上传中
      const index = fileList.value.findIndex((f) => f.uid === file.uid);
      if (index !== -1) {
        fileList.value[index].status = "uploading";

        // 模拟上传进度
        isUploading.value = true;
        currentFileName.value = file.name;
        uploadStatus.value = "warning";

        // 模拟进度增长
        let progress = 0;
        uploadPercent.value = progress;

        const progressInterval = setInterval(() => {
          progress += 10;
          uploadPercent.value = progress;

          if (progress >= 100) {
            clearInterval(progressInterval);

            // 模拟上传成功
            setTimeout(() => {
              const mockResponse = {
                fileId: `mock_${Date.now()}_${Math.floor(
                  Math.random() * 1000
                )}`,
                fileName: file.name,
                success: true,
              };

              // 调用成功处理函数
              handleSuccess(mockResponse, {
                uid: file.uid,
                name: file.name,
                size: file.size,
                status: "success",
              });
            }, 200);
          }
        }, 100);
      }
    }
  } else {
    // 文件已存在，更新其状态
    const index = fileList.value.findIndex((f) => f.uid === file.uid);
    if (index !== -1) {
      fileList.value[index].status =
        file.status || fileList.value[index].status;
      fileList.value[index].response =
        file.response || fileList.value[index].response;
      console.log(
        `文件 ${file.name} 状态更新为: ${fileList.value[index].status}`
      );
    }
  }
};

// 处理超出限制
const handleExceed = (files) => {
  ElMessage.warning(`最多只能上传10个文件，当前已超出限制`);
};

// 删除文件
const removeFile = (index) => {
  fileList.value.splice(index, 1);
};

// 清空文件列表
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

// 开始处理 - 修改为使用新的FastAPI接口
const startProcess = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning("请先上传文件");
    return;
  }

  try {
    isProcessing.value = true;
    processingStatus.value = "warning";
    processingPercent.value = 0;

    // 获取选中的模型信息，用于后端处理
    const modelInfo = currentModel.value;
    ElMessage.info(`正在使用 ${modelInfo.name} 进行分割处理`);

    // 准备请求数据
    const fileNames = fileList.value
      .filter((file) => file.status === "success")
      .map((file) => {
        // 输出调试信息，查看文件响应
        console.log(`检查文件 ${file.name} 的响应:`, file.response);
        // 更好的打印：file.response的原始响应
        console.log(
          `文件 ${file.name} 的原始响应:`,
          file.response?.originalResponse
        );

        // 直接使用handleSuccess中已经提取好的fileId
        if (file.response && file.response.fileId) {
          console.log(
            `使用文件 ${file.name} 的fileId: ${file.response.fileId}`
          );
          return file.response.fileId;
        }

        // 检查response本身是否是数组或代理数组
        if (file.response) {
          // 检查是否是代理数组
          if (typeof file.response === "object" && "0" in file.response) {
            console.log(`从response代理数组中提取文件ID: ${file.response[0]}`);
            return file.response[0];
          }

          // 检查是否是普通数组
          if (Array.isArray(file.response) && file.response.length > 0) {
            console.log(`从response数组中提取文件ID: ${file.response[0]}`);
            return file.response[0];
          }
        }

        // 检查原始响应
        if (file.response && file.response.originalResponse) {
          const origResp = file.response.originalResponse;

          // 处理可能是响应式代理的情况
          if (origResp && typeof origResp === "object") {
            // 检查是否有索引属性 '0'，这适用于代理数组
            if ("0" in origResp) {
              console.log(`从代理数组中提取文件ID: ${origResp[0]}`);
              return origResp[0];
            }

            // 尝试当作普通数组处理
            if (Array.isArray(origResp) && origResp.length > 0) {
              console.log(`从数组中提取文件ID: ${origResp[0]}`);
              return origResp[0];
            }
          }
        }

        // 如果没有fileId，则使用原始文件名作为后备
        console.warn(`无法从响应中提取文件 ${file.name} 的ID，使用原文件名`);
        return file.name;
      });

    console.log("提取的服务器返回文件名:", fileNames);

    // 准备发送到FastAPI的请求体
    const requestData = {
      userid: userId.value, // 使用用户ID，如果没有则使用默认值
      fileNames: fileNames,
      modelName: currentModel.value.id.replace(/-pancreas|-cancer/g, ""), // 从modelId中提取modelName
      flag: "胰腺分割", // 使用页面标题作为flag
    };

    console.log("准备发送处理请求:", requestData);

    // 模拟进度增长 - 修改为更合理的方式
    let progressCompleted = false;
    let step = 0;
    const interval = setInterval(() => {
      // 使用固定步长：前80%平滑增长，最后20%略慢
      if (processingPercent.value < 80) {
        step = 5; // 每次增加5%
      } else {
        step = 2; // 接近完成时放慢速度
      }

      processingPercent.value += step;
      if (processingPercent.value >= 100) {
        processingPercent.value = 100;
        clearInterval(interval);
        
        // 标记进度完成
        progressCompleted = true;
        
        // 处理完成状态
        processingStatus.value = "success";
        
        // 进度完成后再执行跳转操作
        setTimeout(() => {
          isProcessing.value = false;
          // 显示成功消息
          ElMessage.success("分割处理任务已提交");
          // 跳转到任务列表页面
          setTimeout(() => {
            router.push("/tasks");
          }, 500);
        }, 1000); // 给用户一些时间看到100%的状态
      }
    }, 200);

    // 直接设置 API 路径
    const apiUrl = "file-service/sendToFastAPI";

    // 实际调用后端API，区分测试环境与正常环境
    let response;
    if (isTestEnv.value) {
      console.log("测试环境: 模拟调用FastAPI接口");
      
      // 模拟API调用 - 无需等待，让进度条自然完成
      setTimeout(() => {
        console.log("测试环境API模拟请求完成");
        response = {
          data: {
            success: true,
            message: "测试环境：任务已提交至处理队列",
            taskId: `task_${Date.now()}`,
          },
        };
      }, 1000);
    } else {
      // 实际环境API调用 - 改为非阻塞方式
      console.log("API请求发送中，不等待响应...");
      
      // 发送请求但不设置超时，让浏览器和服务器自行处理连接
      axios
        .post(apiUrl, requestData, {
          timeout: 0, // 0表示不设置超时限制
        })
        .then((res) => {
          console.log("API请求成功发送，状态码:", res.status);
        })
        .catch((err) => {
          console.error("API请求发送失败，但继续执行流程:", err);
          // 显示警告但不阻止流程
          ElMessage.warning("请求提交过程中出现问题，但任务可能已被接收");
        });
    }

    // 发送通知到桌面（如果用户允许）
    if (progressCompleted && "Notification" in window) {
      if (Notification.permission === "granted") {
        new Notification(`${pageTitle.value}任务已提交`, {
          body: "您的影像分割处理任务已提交到服务器",
          icon: "/favicon.ico",
        });
      } else if (Notification.permission !== "denied") {
        Notification.requestPermission();
      }
    }
  } catch (error) {
    processingStatus.value = "exception";
    console.error("处理请求失败:", error);

    // 测试环境下，即使失败也继续流程
    if (isTestEnv.value) {
      console.warn("测试环境: 处理发生错误，但会继续流程");
      ElMessage({
        message: "测试环境：处理出现异常，但会继续展示流程",
        type: "warning",
        duration: 2000,
      });

      // 即使发生错误，在测试环境中也模拟成功
      setTimeout(() => {
        processingPercent.value = 100;
        processingStatus.value = "success";
        isProcessing.value = false;
        ElMessage.success("测试环境：处理已完成");
        // 跳转到任务列表
        setTimeout(() => {
          router.push("/tasks");
        }, 500);
      }, 1000);

      return;
    }

    // 生产环境错误处理
    ElMessage.error(
      "处理失败: " +
        (error.response?.data?.message || error.message || "未知错误")
    );
    isProcessing.value = false;
  }
};

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) {
    return size + " B";
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + " KB";
  } else {
    return (size / 1024 / 1024).toFixed(2) + " MB";
  }
};

// 获取文件状态类型
const getFileStatusType = (status) => {
  switch (status) {
    case "success":
      return "success";
    case "error":
      return "danger";
    case "uploading":
      return "warning";
    default:
      return "info";
  }
};

// 获取文件状态文本
const getFileStatusText = (status) => {
  switch (status) {
    case "success":
      return "上传成功";
    case "error":
      return "上传失败";
    case "uploading":
      return "上传中";
    case "waiting":
      return "等待上传";
    default:
      // 在测试环境下，如果状态不明确，尝试开始上传
      if (isTestEnv.value) {
        return "上传中";
      }
      return "等待上传";
  }
};

// 测试环境特有方法：添加示例文件
const addTestFiles = () => {
  if (!isTestEnv.value) return;

  // 创建几个测试文件 (只在测试环境中显示)
  const testFiles = [
    { name: "测试DICOM文件1.dcm", size: 5 * 1024 * 1024 },
    { name: "测试DICOM文件2.dcm", size: 8 * 1024 * 1024 },
    { name: "测试NIfTI文件.nii.gz", size: 15 * 1024 * 1024 },
  ];

  testFiles.forEach((testFile, index) => {
    const uid = `mock-${Date.now()}-${index}`;
    const file = {
      uid,
      name: testFile.name,
      size: testFile.size,
      status: "success",
      response: {
        fileId: `mock_file_${uid}`,
        success: true,
      },
    };

    fileList.value.push(file);
  });

  ElMessage.success("已添加测试文件");
};

// 组件挂载时的处理
onMounted(() => {
  if (filteredModels.value.length > 0) {
    selectedModel.value = filteredModels.value[0].id;
  }

  // 针对测试环境的特殊处理
  if (isTestEnv.value) {
    console.log("测试环境初始化: 准备模拟上传功能");

    // 如果测试环境存在旧的代理拦截器，先移除它
    if (window._mockXhrRestored) {
      window._mockXhrRestored();
    }

    // 保存原始的XMLHttpRequest
    const originalXHR = window.XMLHttpRequest;

    // 创建模拟的XMLHttpRequest
    window.XMLHttpRequest = function () {
      const xhr = new originalXHR();

      // 保存原始的open方法
      const originalOpen = xhr.open;

      // 替换open方法，以便记录URL
      xhr.open = function () {
        this._url = arguments[1];
        return originalOpen.apply(this, arguments);
      };

      // 保存原始的send方法
      const originalSend = xhr.send;

      // 替换send方法
      xhr.send = function () {
        // 检查是否为上传请求
        if (this._url && this._url.includes("/api/mock/segmentation/upload")) {
          console.log("测试环境: 检测到上传请求，将模拟上传过程");

          // 创建一个进度事件对象
          const createProgressEvent = (loaded, total) => {
            const event = new Event("progress");
            event.lengthComputable = true;
            event.loaded = loaded;
            event.total = total;
            event.percent = (loaded / total) * 100;
            return event;
          };

          // 模拟上传进度
          let progress = 0;
          const total = 100;
          const progressInterval = setInterval(() => {
            progress += 10;
            if (progress <= 100) {
              if (xhr.upload && typeof xhr.upload.onprogress === "function") {
                xhr.upload.onprogress(createProgressEvent(progress, total));
              }
            } else {
              clearInterval(progressInterval);
            }
          }, 100);

          // 模拟成功响应
          setTimeout(() => {
            const mockResponse = JSON.stringify({
              success: true,
              fileId: `mock_${Date.now()}`,
              fileName: "mock_file.dcm",
            });

            // 模拟响应属性
            Object.defineProperty(xhr, "responseText", {
              value: mockResponse,
            });

            Object.defineProperty(xhr, "status", {
              value: 200,
            });

            // 触发成功回调
            if (typeof xhr.onload === "function") {
              xhr.onload();
            }
          }, 1500);

          return;
        }

        return originalSend.apply(this, arguments);
      };

      return xhr;
    };

    // 添加还原函数
    window._mockXhrRestored = function () {
      window.XMLHttpRequest = originalXHR;
      delete window._mockXhrRestored;
    };
  }
});
</script>

<style scoped>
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
  margin-bottom: 0;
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

.user-button {
  display: flex;
  align-items: center;
  gap: 5px;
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

.dropdown-header {
  background-color: #f5f7fa;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.dropdown-avatar {
  background-color: var(--primary-color, #409eff);
  color: #fff;
  font-size: 16px;
}

.dropdown-user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.dropdown-username {
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary, #303133);
}

.dropdown-role {
  font-size: 12px;
  color: var(--text-secondary, #909399);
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

/* 页面容器样式 - 更新 */
.segmentation-container {
  padding: 0 0 40px;
  min-height: 100vh;
  background-color: var(--bg-secondary, #f5f7fa);
  position: relative;
  max-width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

/* 提示框包装器样式更新 */
.alert-wrapper {
  display: flex;
  justify-content: center;
  margin: 24px auto 0;
  width: 100%;
}

.segmentation-alert {
  width: 800px;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

:deep(.el-alert__content) {
  padding: 16px 12px;
}

:deep(.el-alert__title),
:deep(.el-alert__description) {
  font-size: 14px;
}

.segmentation-content {
  max-width: 1100px;
  margin: 24px auto 0;
  padding: 30px;
  background-color: var(--card-bg, #ffffff);
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
  box-sizing: border-box;
}

/* 标签页样式 */
.segmentation-tabs {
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

/* 描述文本 */
.description {
  text-align: center;
  color: var(--text-secondary);
  margin-bottom: 30px;
  font-size: 16px;
}

/* 模型选择区域样式 */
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

/* 上传区域新样式 */
.upload-section {
  margin-top: 30px;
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

.file-status-icon.success {
  color: #67c23a;
}

.file-status-icon.error {
  color: #f56c6c;
}

.file-status-icon.uploading {
  color: #e6a23c;
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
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

/* 模型信息区域样式 */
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

/* 确保表格不会导致水平滚动 */
:deep(.el-table) {
  width: 100% !important;
  overflow-x: auto;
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

/* 添加标题样式 */
.segmentation-title {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  text-align: center;
  margin-bottom: 20px;
}

/* 响应式布局调整 */
@media (max-width: 768px) {
  .header-nav {
    flex-direction: column;
    padding: 10px;
    gap: 10px;
  }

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
