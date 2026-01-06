import server from '@/utils/request.js';

export async function submitForm(params){
    console.log(params)
    const response = await server.post('/api/copyright/application', params);
    console.log(response.data)
    return response.data
}