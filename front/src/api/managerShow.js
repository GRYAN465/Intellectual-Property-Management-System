import axios from "axios";

// 1. 正确创建并导出axios实例
const request = axios.create({
    // 基础请求地址，根据实际后端接口地址配置
    baseURL: 'https://localhost:8081',
    timeout: 100000 // 请求超时时间
});

// 2. 获取核心统计数据（总产权数、活跃用户等）- GET请求
export const getCoreStats = () => {
    return request({
        url: 'api/MangerShow/coreStats', // 注意：原代码MangerShow拼写可能有误，确认后端接口名
        method: 'get'
    });
};

// 3. 获取年份列表（用于下拉选择）- GET请求
export const getYearList = () => {
    return request({
        url: 'api/ManagerShow/yearList',
        method: 'get'
    });
};

// 4. 按「年份+产权类型」获取年报数据
/**
 * @param {Object} params - 请求参数
 * @param {string} params.year - 年份（如"2024"）
 * @param {string} params.ipType - 产权类型（"专利"/"著作权"/"商标"）
 */
export const getAnnualReportByYear = (params) => {
    return request({
        url: 'api/ManagerShow/annualReport',
        method: 'get',
        params // 现在params包含：{ year: "2024", ipType: "专利" }
    });
};