/**
 * 模拟服务 - 用于测试环境
 * 提供模拟数据和模拟API响应，便于前端测试
 */

import axios from 'axios';
import { ElMessage } from 'element-plus';

// 创建一个 axios 实例，专门用于拦截测试环境的请求
const mockAxios = axios.create();

/**
 * 设置拦截器，拦截所有以 /api/mock 开头的请求
 */
mockAxios.interceptors.request.use((config) => {
  console.log('拦截到测试环境请求:', config.url);
  return config;
}, (error) => {
  return Promise.reject(error);
});

/**
 * 响应拦截器 - 模拟各种API响应
 */
mockAxios.interceptors.response.use((response) => {
  // 模拟延迟
  return new Promise(resolve => {
    setTimeout(() => {
      resolve(response);
    }, 800); // 延迟800ms，模拟网络请求
  });
}, (error) => {
  return Promise.reject(error);
});

/**
 * 初始化模拟服务
 * 拦截所有 /api/mock 开头的请求
 */
export function setupMockService() {
  // 只在测试环境启用
  if (import.meta.env.VITE_IS_TEST !== 'true') {
    console.log('非测试环境，不启用模拟服务');
    return;
  }

  console.log('启用模拟服务，将拦截测试API请求');
  
  // 设置全局请求拦截
  const originalFetch = window.fetch;
  window.fetch = function(url, options) {
    // 如果是模拟URL，则拦截处理
    if (typeof url === 'string' && url.includes('/api/mock')) {
      console.log('拦截fetch请求:', url);
      
      // 返回成功的模拟响应
      return new Promise(resolve => {
        setTimeout(() => {
          resolve({
            ok: true,
            status: 200,
            json: () => Promise.resolve({ success: true, message: '模拟数据' }),
            text: () => Promise.resolve(JSON.stringify({ success: true, message: '模拟数据' })),
          });
        }, 800);
      });
    }
    
    // 测试环境下，拦截所有 /api/ 相关请求
    if (typeof url === 'string' && url.includes('/api/') && !url.includes('/api/mock')) {
      console.log('测试环境: 拦截常规API请求:', url);
      
      // 将常规API请求重定向到模拟API
      const mockUrl = url.replace('/api/', '/api/mock/');
      console.log('重定向到模拟API:', mockUrl);
      
      return new Promise(resolve => {
        setTimeout(() => {
          resolve({
            ok: true,
            status: 200,
            json: () => Promise.resolve({ success: true, message: '模拟数据(重定向)' }),
            text: () => Promise.resolve(JSON.stringify({ success: true, message: '模拟数据(重定向)' })),
          });
        }, 800);
      });
    }
    
    // 其它请求正常处理
    return originalFetch(url, options);
  };
  
  // 拦截 axios 请求
  const originalAxiosPost = axios.post;
  const originalAxiosGet = axios.get;
  
  // 拦截 POST 请求
  axios.post = function(url, data, config) {
    if (url.includes('/api/mock')) {
      console.log('拦截axios POST请求:', url, data);
      
      // 模拟不同的API响应
      if (url.includes('/segmentation/upload')) {
        return mockUploadResponse(data);
      }
      else if (url.includes('/segmentation/process')) {
        return mockProcessResponse(data);
      }
      
      // 默认模拟响应
      return Promise.resolve({
        data: { success: true, message: '模拟数据' }
      });
    }
    
    // 测试环境下，处理所有常规API请求
    if (url.includes('/api/') && !url.includes('/api/mock') && import.meta.env.VITE_IS_TEST === 'true') {
      console.log('测试环境: 拦截常规POST请求:', url);
      
      // 将常规API请求重定向到模拟API
      const mockUrl = url.replace('/api/', '/api/mock/');
      return axios.post(mockUrl, data, config);
    }
    
    return originalAxiosPost(url, data, config);
  };
  
  // 拦截 GET 请求
  axios.get = function(url, config) {
    if (url.includes('/api/mock')) {
      console.log('拦截axios GET请求:', url);
      
      // 返回通用模拟响应
      return Promise.resolve({
        data: { success: true, message: '模拟GET数据' }
      });
    }
    
    // 测试环境下，处理所有常规API请求
    if (url.includes('/api/') && !url.includes('/api/mock') && import.meta.env.VITE_IS_TEST === 'true') {
      console.log('测试环境: 拦截常规GET请求:', url);
      
      // 将常规API请求重定向到模拟API
      const mockUrl = url.replace('/api/', '/api/mock/');
      return axios.get(mockUrl, config);
    }
    
    return originalAxiosGet(url, config);
  };
  
  ElMessage({
    message: '测试环境模拟服务已启用',
    type: 'success',
    duration: 3000,
    appendTo: document.body, // 确保消息能够正确显示
    offset: 70 // 调整位置，避免被固定的提示遮挡
  });
}

/**
 * 模拟上传响应
 */
function mockUploadResponse(data) {
  return new Promise(resolve => {
    setTimeout(() => {
      resolve({
        data: {
          success: true,
          fileId: `mock_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
          message: '文件上传成功(模拟数据)'
        }
      });
    }, 800);
  });
}

/**
 * 模拟处理响应
 */
function mockProcessResponse(data) {
  return new Promise(resolve => {
    setTimeout(() => {
      resolve({
        data: {
          success: true,
          taskId: `task_${Date.now()}`,
          message: '任务已创建，正在处理中(模拟数据)',
          files: (data.fileIds || []).map(fileId => ({
            id: fileId,
            status: 'processing'
          }))
        }
      });
    }, 1000);
  });
}

/**
 * 生成模拟任务数据 - 旧版格式
 * 注意：此函数保留用于兼容现有代码
 */
export function generateMockTasks(count = 10) {
  const tasks = [];
  const types = ['segmentation', 'classification', 'detection'];
  const statuses = ['pending', 'processing', 'completed', 'failed'];
  const models = ['unet', 'deeplab', 'transunet'];
  
  for (let i = 0; i < count; i++) {
    const type = types[Math.floor(Math.random() * types.length)];
    const status = statuses[Math.floor(Math.random() * statuses.length)];
    const model = models[Math.floor(Math.random() * models.length)];
    
    // 创建日期（最近30天内）
    const createdDate = new Date();
    createdDate.setDate(createdDate.getDate() - Math.floor(Math.random() * 30));
    
    // 完成日期（创建日期之后1小时到5小时）
    const completedDate = new Date(createdDate);
    completedDate.setHours(completedDate.getHours() + 1 + Math.floor(Math.random() * 4));
    
    tasks.push({
      id: `mock_task_${i + 1}`,
      name: `测试${type === 'segmentation' ? '分割' : type === 'classification' ? '分类' : '检测'}任务 #${i + 1}`,
      type,
      status,
      fileCount: Math.floor(Math.random() * 5) + 1,
      createdAt: createdDate.toLocaleString(),
      completedAt: status === 'completed' ? completedDate.toLocaleString() : null,
      progress: status === 'processing' ? Math.floor(Math.random() * 100) : 100,
      model,
      errorMessage: status === 'failed' ? '测试环境：模拟错误信息' : ''
    });
  }
  
  return tasks;
}

/**
 * 获取实际 API 格式的模拟任务数据
 * 基于实际后端 API 返回的数据结构
 */
export function getMockTasksApiResponse(current = 1, size = 10, filters = {}) {
  // 模拟固定任务数据，符合后端API返回格式
  // 只保留代表性的测试数据，包含各种可能的状态和类型组合
  const mockApiTasks = [
    // --- 1. 成功的分割任务 (ID: 1) ---
    {
      "createTime": "2025-04-17T01:28:53.000+00:00",
      "updateTime": "2025-04-17T01:34:18.000+00:00",
      "delFlag": 0,
      "taskId": 1, 
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "nnUNet",
      "taskNum": 1,
      "taskName": "胰腺分割任务示例", 
      "flag": "胰腺分割", 
      "completionStatus": "已完成",
      "segmentationResult": null,
      "errorMessage": "No error",
      "remark": null
    },
    // --- 2. 成功的诊断任务 (ID: 2) ---
    {
      "createTime": "2025-04-18T10:30:00.000+00:00", 
      "updateTime": "2025-04-18T10:35:00.000+00:00",
      "delFlag": 0,
      "taskId": 2,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "RadiomicsML",
      "taskNum": 2,
      "taskName": "胰腺癌诊断任务示例",
      "flag": "胰腺癌诊断", 
      "completionStatus": "已完成",
      "segmentationResult": null,
      "errorMessage": "No error",
      "remark": "诊断结果：高度疑似"
    },
    // --- 3. 失败的分割任务 (ID: 3) ---
    {
      "createTime": "2025-04-16T11:07:34.000+00:00",
      "updateTime": "2025-04-16T11:09:22.000+00:00",
      "delFlag": 0,
      "taskId": 3,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "nnUNet",
      "taskNum": 1,
      "taskName": "失败分割任务示例",
      "flag": "胰腺癌分割", 
      "completionStatus": "已失败",
      "segmentationResult": null,
      "errorMessage": "Command 'bash -c 'source $(conda info --base)/etc/profile.d/conda.sh && conda activate hp0101 && CUDA_VISIBLE_DEVICES=0,1 nnUNetv2_predict -i /home/panr/home/modules/md03_hd/source/1908038732632911872/51/files -o /home/panr/home/modules/md03_hd/source/1908038732632911872/51/results -d 002 -c 3d_fullres --save_probabilities'' returned non-zero exit status 1.",
      "remark": null
    },
    // --- 4. 失败的诊断任务 (ID: 4) ---
    {
      "createTime": "2025-04-15T09:30:00.000+00:00",
      "updateTime": "2025-04-15T09:35:00.000+00:00",
      "delFlag": 0,
      "taskId": 4,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "EfficientNet",
      "taskNum": 1,
      "taskName": "失败诊断任务示例",
      "flag": "胰腺癌诊断",
      "completionStatus": "已失败",
      "segmentationResult": null,
      "errorMessage": "模型加载失败：无法找到预训练权重文件",
      "remark": null
    },
    // --- 5. 进行中的分割任务 (ID: 5) ---
    {
      "createTime": "2025-04-19T11:05:34.000+00:00",
      "updateTime": "2025-04-19T11:05:34.000+00:00",
      "delFlag": 0,
      "taskId": 5,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "TransUNet",
      "taskNum": 1,
      "taskName": "进行中分割任务示例",
      "flag": "胰腺分割",
      "completionStatus": "进行中",
      "segmentationResult": null,
      "errorMessage": null,
      "remark": null
    },
    // --- 6. 进行中的诊断任务 (ID: 6) ---
    {
      "createTime": "2025-04-18T11:00:00.000+00:00",
      "updateTime": "2025-04-18T11:05:00.000+00:00",
      "delFlag": 0,
      "taskId": 6,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "EfficientNet",
      "taskNum": 3,
      "taskName": "进行中诊断任务示例",
      "flag": "胰腺癌诊断",
      "completionStatus": "进行中",
      "segmentationResult": null,
      "errorMessage": null,
      "remark": null
    },
    // --- 7. 等待中的分割任务 (ID: 7) ---
    {
      "createTime": "2025-04-19T14:00:00.000+00:00",
      "updateTime": "2025-04-19T14:00:00.000+00:00",
      "delFlag": 0,
      "taskId": 7,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "AttentionUNet",
      "taskNum": 2,
      "taskName": "等待中分割任务示例",
      "flag": "胰腺癌分割",
      "completionStatus": "等待中",
      "segmentationResult": null,
      "errorMessage": null,
      "remark": null
    },
    // --- 8. 等待中的诊断任务 (ID: 8) ---
    {
      "createTime": "2025-04-19T15:30:00.000+00:00",
      "updateTime": "2025-04-19T15:30:00.000+00:00",
      "delFlag": 0,
      "taskId": 8,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "Transformer",
      "taskNum": 1,
      "taskName": "等待中诊断任务示例",
      "flag": "胰腺癌诊断",
      "completionStatus": "等待中",
      "segmentationResult": null,
      "errorMessage": null,
      "remark": null
    },
    // --- 9. 无任务名称的分割任务 (ID: 9) ---
    {
      "createTime": "2025-04-14T09:43:25.000+00:00",
      "updateTime": "2025-04-14T10:15:30.000+00:00",
      "delFlag": 0,
      "taskId": 9,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "nnUNet",
      "taskNum": 1,
      "taskName": null,
      "flag": "胰腺分割",
      "completionStatus": "已完成",
      "segmentationResult": null,
      "errorMessage": "No error",
      "remark": null
    },
    // --- 10. 无任务标识(flag)的分割任务 (ID: 10) ---
    {
      "createTime": "2025-04-13T08:12:13.000+00:00",
      "updateTime": "2025-04-13T08:20:45.000+00:00",
      "delFlag": 0,
      "taskId": 10,
      "userId": 1908038732632911872,
      "filePath": "/home/swap/1908038732632911872/tasks/",
      "modelName": "nnUNet",
      "taskNum": 1,
      "taskName": "无标识分割任务",
      "flag": null,
      "completionStatus": "已完成",
      "segmentationResult": null,
      "errorMessage": "No error",
      "remark": null
    }
  ];

  // 应用筛选
  let filteredTasks = [...mockApiTasks];

  if (filters.flag) {
    filteredTasks = filteredTasks.filter(task => task.flag === filters.flag);
  }

  if (filters.completionStatus) {
    filteredTasks = filteredTasks.filter(task => task.completionStatus === filters.completionStatus);
  }

  if (filters.modelName) {
    filteredTasks = filteredTasks.filter(task => task.modelName === filters.modelName);
  }

  if (filters.startDate && filters.endDate) {
    const startDate = new Date(filters.startDate).getTime();
    const endDate = new Date(filters.endDate + ' 23:59:59').getTime();

    filteredTasks = filteredTasks.filter(task => {
      const taskDate = new Date(task.createTime).getTime();
      return taskDate >= startDate && taskDate <= endDate;
    });
  }

  // 应用排序
  if (filters.orderBy) {
    const orderKey = filters.orderBy;
    const isAsc = filters.orderDir === 'asc';

    filteredTasks.sort((a, b) => {
      let valA, valB;

      // 根据排序字段获取值
      switch(orderKey) {
        case 'taskId':
          valA = a.taskId;
          valB = b.taskId;
          break;
        case 'createTime':
          valA = new Date(a.createTime).getTime();
          valB = new Date(b.createTime).getTime();
          break;
        case 'taskName':
          valA = a.taskName || '';
          valB = b.taskName || '';
          break;
        case 'modelName':
          valA = a.modelName || '';
          valB = b.modelName || '';
          break;
        case 'taskNum':
          valA = a.taskNum;
          valB = b.taskNum;
          break;
        case 'flag':
          valA = a.flag || '';
          valB = b.flag || '';
          break;
        default: // 默认按创建时间
          valA = new Date(a.createTime).getTime();
          valB = new Date(b.createTime).getTime();
      }

      // 根据排序方向比较
      if (isAsc) {
        // 处理 null 或 undefined，将它们排在最后
        if (valA == null && valB != null) return 1;
        if (valA != null && valB == null) return -1;
        if (valA == null && valB == null) return 0;
        return valA > valB ? 1 : (valA < valB ? -1 : 0);
      } else {
        // 处理 null 或 undefined，将它们排在最后
        if (valA == null && valB != null) return 1;
        if (valA != null && valB == null) return -1;
        if (valA == null && valB == null) return 0;
        return valA < valB ? 1 : (valA > valB ? -1 : 0);
      }
    });
  } else {
    // 默认按创建时间倒序
    filteredTasks.sort((a, b) => {
      return new Date(b.createTime).getTime() - new Date(a.createTime).getTime();
    });
  }

  // 计算分页
  const total = filteredTasks.length;
  const startIndex = (current - 1) * size;
  const endIndex = Math.min(startIndex + size, total);
  const records = filteredTasks.slice(startIndex, endIndex);

  // 返回符合API格式的响应
  return {
    records,
    size,
    total,
    current,
    orders: [],
    optimizeCountSql: true,
    searchCount: true,
    maxLimit: null,
    countId: null,
    pages: Math.ceil(total / size)
  };
}
