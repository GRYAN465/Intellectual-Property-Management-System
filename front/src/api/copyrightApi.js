import server from '@/utils/request.js';

/**
 * 提交著作权申请
 * @param params
 * @returns {Promise<any>}
 */
export async function submitForm(params){
    console.log(params)
    const response = await server.post('/api/copyright/application', params);
    console.log(response.data)
    return response.data
}