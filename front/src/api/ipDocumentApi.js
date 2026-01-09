import request from '@/utils/request';

/**
 * 搜索文档及相关知识产权
 * @param {Object} params { keyword, code }
 */
export function searchIpDocuments(params) {
    return request.get('/api/ip-documents/search', { params });
}

/**
 * 下载文档
 * @param {Number} docId 文档ID
 * @param {String} fileName 文件名
 */
export async function downloadDocument(docId, fileName) {
    const data = await request.get(`/api/ip-documents/download/${docId}`, {
        responseType: 'blob'
    });
    
    // 创建 Blob URL 并触发下载
    const url = window.URL.createObjectURL(new Blob([data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', fileName || 'download');
    document.body.appendChild(link);
    link.click();
    
    // 清理
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
}

/**
 * 预览文档
 * @param {Number} docId 文档ID
 * @returns {Promise<String>} Blob URL
 */
export async function previewDocument(docId) {
    const data = await request.get(`/api/ip-documents/preview/${docId}`, {
        responseType: 'blob'
    });
    return window.URL.createObjectURL(new Blob([data], { type: data.type }));
}
