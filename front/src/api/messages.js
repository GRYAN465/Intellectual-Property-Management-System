import axios from 'axios'
import { useUserStore } from '@/store/userStore'

axios.defaults.baseURL = 'http://localhost:8081'
/**
 * 从 Pinia userStore 里获取 receiverId
 * 也支持调用时显式传 receiverId（优先用显式传入的）
 */
function getReceiverId(receiverId) {
    if (receiverId) return receiverId
    try {
        const userStore = useUserStore()
        return userStore?.userInfo?.userId
    } catch (e) {
        // 某些极端情况下（Pinia 未初始化）可能抛错
        return undefined
    }
}

/**
 * 兼容后端统一返回体 Resp<T>：{code,msg,data}
 * - 如果是 Resp，就返回 data
 * - 如果不是 Resp（比如你临时返回裸对象/数组），就直接返回
 */
function unwrapAxios(resp) {
    const body = resp?.data
    if (body && typeof body === 'object' && 'code' in body && 'data' in body) {
        if (body.code === 200) return body.data
        throw new Error(body.msg || '请求失败')
    }
    return body
}

/**
 * =========================
 * 消息中心 API（/api/messages）
 * =========================
 */

// 统计卡片
export function apiFetchSummary(receiverId) {
    const rid = getReceiverId(receiverId)
    return axios.get('/api/messages/summary', { params: { receiverId: rid } }).then(unwrapAxios)
}

// 消息列表分页
export function apiFetchMessages(params = {}) {
    const { page, pageSize, tab, eventType, keyword, receiverId } = params
    const rid = getReceiverId(receiverId)
    return axios
        .get('/api/messages', {
            params: {
                receiverId: rid,
                page,
                pageSize,
                tab,
                eventType,
                keyword
            }
        })
        .then(unwrapAxios)
}

// 标记已读
export function apiMarkRead(messageId, receiverId) {
    const rid = getReceiverId(receiverId)
    return axios.post('/api/messages/read', { receiverId: rid, messageId }).then(unwrapAxios)
}

// 标记已处理
export function apiMarkHandled(messageId, receiverId) {
    const rid = getReceiverId(receiverId)
    return axios.post('/api/messages/handled', { receiverId: rid, messageId }).then(unwrapAxios)
}

// 删除（软删）
export function apiDeleteMessage(messageId, receiverId) {
    const rid = getReceiverId(receiverId)
    return axios.post('/api/messages/delete', { receiverId: rid, messageId }).then(unwrapAxios)
}


/**
 * =========================
 * 申请流程时间轴 API（审批流程图）
 * =========================
 * GET /api/applications/{applicationId}/timeline
 */
export function apiFetchApprovalTimeline(applicationId) {
    return axios.get(`/api/applications/${applicationId}/timeline`).then(unwrapAxios)
}
