import axios from 'axios'

/**
 * =========================
 * 消息中心 API（/api/messages）
 * =========================
 */

// 统计卡片
export function apiFetchSummary() {
    return axios.get('/api/messages/summary').then((r) => r.data)
}

// 消息列表分页
export function apiFetchMessages(params) {
    const { page, pageSize, tab, eventType, keyword } = params
    return axios
        .get('/api/messages', { params: { page, pageSize, tab, eventType, keyword } })
        .then((r) => r.data)
}

// 标记已读
export function apiMarkRead(messageId) {
    return axios.post(`/api/messages/${messageId}/read`).then((r) => r.data)
}

// 标记已处理（待办类）
export function apiMarkHandled(messageId) {
    return axios.post(`/api/messages/${messageId}/handled`).then((r) => r.data)
}

// 删除（软删）
export function apiDeleteMessage(messageId) {
    return axios.delete(`/api/messages/${messageId}`).then((r) => r.data)
}

/**
 * =========================
 * 申请流程时间轴 API（审批流程图）
 * =========================
 * GET /api/applications/{applicationId}/timeline
 */
export function apiFetchApprovalTimeline(applicationId) {
    return axios.get(`/api/applications/${applicationId}/timeline`).then((r) => r.data)
}
