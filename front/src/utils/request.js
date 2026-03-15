import axios from 'axios'
import { useUserStore } from '@/store/userStore'
import router from '../router'
import { ElMessage } from 'element-plus'

// 基础配置：开发时直连后端，Docker 部署时用 /api 由 nginx 代理
export const BASE_URL = process.env.VUE_APP_API_BASE || 'http://localhost:8081'

// 创建Axios实例
const service = axios.create({
    baseURL: BASE_URL,
    timeout: 30000,
    withCredentials: true
})

// 请求拦截器：携带JWT Token（核心逻辑保留，补充容错）
service.interceptors.request.use(
    config => {
        // 避免Token为空时仍携带
        const token = localStorage.getItem('token')
        if (token && token.trim()) { // 校验Token非空且非空白
            config.headers.Authorization = `Bearer ${token.trim()}` // 去除首尾空格
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器：统一处理响应
service.interceptors.response.use(
    response => {
        // 如果是文件流，直接返回
        if (response.config.responseType === 'blob' || response.data instanceof Blob) {
            return response.data
        }
        
        const res = response.data
        if (res.code !== 200) {
            ElMessage.error(res.msg || '请求失败')
            return Promise.reject(new Error(res.msg || '请求失败'))
        }
        return res
    },
    error => {
        // 改为延迟获取store，避免运行时错误
        const getStore = () => {
            try {
                return useUserStore()
            } catch (e) {
                return null
            }
        }

        // Token过期/无效（401）处理
        if (error.response?.status === 401) {
            const userStore = getStore()
            userStore?.logout() // 安全调用：有store则清除状态
            localStorage.removeItem('token') // 强制清空Token
            // 避免重复跳转登录页
            if (router.currentRoute.fullPath !== '/auth?type=login') {
                router.push('/auth?type=login')
            }
            ElMessage.error('登录已过期，请重新登录')
        }
        // 5. 其他错误分类提示（更精准）
        else if (error.response?.status === 500) {
            ElMessage.error('服务器内部错误，请稍后重试')
        }
        else if (error.message.includes('timeout')) {
            ElMessage.error('请求超时，请检查网络')
        }
        else {
            ElMessage.error(error.message || '网络异常，请重试')
        }

        return Promise.reject(error)
    }
)

export default service