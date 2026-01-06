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