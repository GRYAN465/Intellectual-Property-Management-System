import server from '@/utils/request.js';
/**
 * 提交专利申请
 * @param params
 * @returns {Promise<any>}
 */
export async function submitForm(params){
    console.log(params)
    const response = await server.post('/api/patents/application', params);
    console.log(response.data)
    return response.data
}
/**
 * 提交文件
 * @param file
 * @returns {Promise<any>}
 */
export async function submitFile(file){
    const formData = new FormData()
    formData.append('file', file)  // 这里的 'file' 必须和后端参数名对应
    const response = await server.post('/api/uploadFile', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
    console.log(response.data)
    return response.data
}