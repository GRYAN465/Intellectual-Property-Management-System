import { defineStore } from 'pinia'

// 存储 JWT 和用户信息（localStorage 本地存储）
export const useUserStore = defineStore('user', {
    state: () => ({
        token: localStorage.getItem('token') || '', // JWT 令牌
        userInfo: JSON.parse(localStorage.getItem('userInfo')) || {
            id: 0,
            name: '',
            role: 'normal', // 权限：admin/normal（暂时测试 先写死了）
            phone: '',
            email: ''
        }
    }),
    actions: {
        // 登录成功：保存数据到本地存储
        loginSuccess(token, userInfo) {
            this.token = token
            this.userInfo = userInfo
            localStorage.setItem('token', token)
            localStorage.setItem('userInfo', JSON.stringify(userInfo))
        },
        // 退出登录：清除本地存储
        logout() {
            this.token = ''
            this.userInfo = { id: 0, name: '', role: 'normal', phone: '', email: '' }
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
        }
    }
})