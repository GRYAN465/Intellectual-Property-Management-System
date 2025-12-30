import axios from 'axios'
import { useUserStore } from '@/store/userStore'
import router from '../router'

// 创建 Axios 实例
const service = axios.create({
    baseURL: '', // 后续替换为真实后端接口地址
    timeout: 5000
})

// 请求拦截器：携带 JWT Token
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}` // Token 格式：Bearer + 空格 + token
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器：处理 Token 过期
service.interceptors.response.use(
    response => response.data,
    error => {
        if (error.response?.status === 401) {
            const userStore = useUserStore()
            userStore.logout() // 清除登录状态
            router.push('/auth?type=login') // 跳登录页
            alert('登录已过期，请重新登录')
        }
        return Promise.reject(error)
    }
)

export default service