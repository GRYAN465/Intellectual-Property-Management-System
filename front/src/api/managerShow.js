import axios, {request} from "axios";
axios.create({
    // 基础请求地址，根据实际后端接口地址配置
    baseURL: 'https://localhost:8080',
    timeout: 100000 // 请求超时时间
});
export const getCoreStats = () => {
    return request({
        url: 'api/Dashboard/coreStats',
        method: 'get'
    });
};

// 2. 获取待审批产权列表 - GET请求
export const getPendingPatents = () => {
    return request({
        url: 'api/Dashboard/pendingPatents',
        method: 'get'
    });
};

// 3. 获取年份列表（用于下拉选择）- GET请求
export const getYearList = () => {
    return request({
        url: 'api/Dashboard/yearList',
        method: 'get'
    });
};

// 4. 按年份获取年报数据（核心交互：前端传年份参数）- GET请求 + params传参
export const getAnnualReportByYear = (params) => {
    return request({
        url: 'api/Dashboard/annualReport',
        method: 'get',
        params // 传递年份参数，格式：{ year: "2024" }
    });
};