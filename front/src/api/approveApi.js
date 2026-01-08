import server from '@/utils/request.js';

/**
 * 通过审批
 * @param params
 * @returns {Promise<any>}
 */
export async function approveApplication(params){
    console.log(params)
    const response = await server.post('/api/approval/action', params);
    console.log(response.data)
    return response.data
}
/**
 * 获取审批流程数据
 * @param params
 * @returns {Promise<any>}
 */
export async function getApprovalProcess(params){
    console.log(params)
    const response = await server.get('/api/approval/get/1');
    console.log(response.data)
    return response.data
}

/**
 * 获取审批流程数据
 * @param params
 * @returns {Promise<any>}
 */
export async function getApplicationById(params){
    console.log(params)
    const response = await server.get('/api/approval/getdetail/1');
    console.log(response.data)
    return response.data
}