import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 创建axios实例
 */
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * 请求拦截器
 * @param {Object} config - axios请求配置对象
 * @param {boolean} [config.showError=true] - 是否显示错误消息
 * @param {boolean} [config.loading=false] - 是否显示全局loading
 */
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 */
request.interceptors.response.use(
  (response) => {
    const { data } = response
    // 业务层面的错误处理
    // 检查响应是否为数组或者对象，如果是直接返回数据
    if (Array.isArray(data) || (typeof data === 'object' && data !== null && !data.hasOwnProperty('success') && !data.hasOwnProperty('code'))) {
      return data
    }
    
    // 兼容不同接口返回格式
    // 检查success字段或将code转为数字进行比较
    if (data.success === false || (data.code !== undefined && data.code !== 0 && data.code !== '0')) {
      const errorMsg = data.message || '操作未成功，请重试'
      if (config.showError !== false) {
        ElMessage.error(errorMsg)
      }
      return Promise.reject(new Error(errorMsg))
    }
    
    // 返回数据，如果存在data.data则返回，否则返回data
    return data.data !== undefined ? data.data : data
  },
  (error) => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // 未授权，清除token并跳转登录页
          localStorage.removeItem('token')
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error('没有权限访问该资源')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error('网络异常，请稍后重试')
      }
    } else if (error.message.includes('timeout')) {
      ElMessage.error('请求超时，请检查网络连接')
    } else {
      ElMessage.error('网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request