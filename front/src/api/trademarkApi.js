import server from '@/utils/request.js';
/**
 * 提交商标申请
 * @param params
 * @returns {Promise<any>}
 */
export async function submitForm(params){
    console.log(params)
    const response = await server.post('/api/trademark/application', params);
    console.log(response.data)
    return response.data
}