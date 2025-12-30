import axios from 'axios'
import { useUserStore } from '@/store/userStore'
import router from '../router'

// 创建Axios实例，配置后端基础地址
const service = axios.create({
    baseURL: 'http://localhost:8081', // 后端接口地址（端口8081）
    timeout: 5000,
    withCredentials: true // 允许携带Cookie（跨域需要）
})

// 请求拦截器：携带JWT Token
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}` // 格式：Bearer + 空格 + token
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器：统一处理后端返回格式
service.interceptors.response.use(
    response => {
        const res = response.data
        // 后端返回code≠200则视为失败
        if (res.code !== 200) {
            alert(res.msg || '请求失败')
            return Promise.reject(new Error(res.msg || 'Error'))
        }
        return res // 成功则返回完整响应数据
    },
    error => {
        // Token过期/无效（后端返回401）
        if (error.response?.status === 401) {
            const userStore = useUserStore()
            userStore.logout() // 清除登录状态
            router.push('/auth?type=login')
            alert('登录已过期，请重新登录')
        }
        alert(error.message || '网络异常')
        return Promise.reject(error)
    }
)

export default service