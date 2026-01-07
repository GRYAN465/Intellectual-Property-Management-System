import service from '../utils/request'
/**
 * 获取待续费知识产权列表
 * @param {Object} params - 分页+查询参数（pageNum、pageSize、ipName、ipNo 等）
 * @returns {Promise} - 接口响应数据
 */
export function getPendingRenewIp(params) {
    return service({
        url: '/api/ip/renew/pending',
        method: 'GET',
        params
    })
}

/**
 * 获取单个知识产权详情
 * @param {string} ipId - 知识产权编号
 * @returns {Promise} - 接口响应数据
 */
export function getIpInfo(ipId) {
    return service({
        url: `/api/ip/renew/ipInfo/${encodeURIComponent(ipId)}`,
        method: 'GET'
    })
}

/**
 * 提交知识产权续费
 * @param {Object} data - 续费提交参数（ipNo、renewYears、validUntil 等）
 * @returns {Promise} - 接口响应数据
 */
export function doRenew(data) {
    return service({
        url: '/api/ip/renew/doRenew',
        method: 'POST',
        data
    })
    // 简化写法：
    // return service.post('/ip/renew/doRenew', data)
}

/**
 * 获取续费记录分页列表
 * @param {Object} params - 分页+查询参数（pageNum、pageSize、ipNo、startTime 等）
 * @returns {Promise} - 接口响应数据
 */
export function getRenewRecordPage(params) {
    return service({
        url: '/api/ip/renew/record',
        method: 'GET',
        params
    })
    // 简化写法：
    // return service.get('/ip/renew/record', { params })
}

/**
 * 获取续费记录导出URL（保留原有逻辑，仅调整基础URL）
 * @param {Object} params - 导出查询参数
 * @returns {string} - 完整导出URL
 */
export function exportRenewRecordUrl(params) {
    const url = new URL('http://localhost:8081/api/ip/renew/export')
    // 保留原有参数拼接逻辑，过滤无效参数
    Object.entries(params || {}).forEach(([k, v]) => {
        if (v !== undefined && v !== null && String(v).length > 0) {
            url.searchParams.append(k, v)
        }
    })
    return url.toString()
}

/**
 * 上传金额 Excel
 * @param {File} file - Excel 文件
 * @returns {Promise} - 接口响应数据
 */
export function importRenewAmountExcel(file) {
    const formData = new FormData()
    formData.append('file', file)
    return service({
        url: '/api/ip/renew/import-amount',
        method: 'POST',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' }
    })
}

/**
 * 下载续费记录导出 Excel（带上 Authorization，返回 Blob）
 * @param {Object} params
 * @returns {Promise<Blob>}
 */
export function downloadRenewRecordExcel(params) {
    return service({
        url: '/api/ip/renew/export',
        method: 'GET',
        params,
        responseType: 'blob'
    })
}
