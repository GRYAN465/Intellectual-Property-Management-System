import server from '@/utils/request.js';

export async function submitForm(params){
    const response = await server.post('/', params);
    console.log(params)
    console.log(response.data)
    return response.data
}