package com.GJSMZ.patent.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 阿里云市场国阳云短信API工具类（完全适配官方示例）
 * 官方示例：POST请求 + AppCode认证 + 指定host/path
 */
@Slf4j
@Component
public class SmsUtil {
    // 1. 官方示例中的核心配置（从yml读取，替换为你的真实值）
    @Value("${aliyun.market.sms.host}")
    private String host; // 官方示例：https://gyytz.market.alicloudapi.com
    @Value("${aliyun.market.sms.path}")
    private String path; // 官方示例：/sms/smsSend
    @Value("${aliyun.market.sms.appcode}")
    private String appcode; // 你的AppCode（官方示例中强调的认证参数）
    @Value("${aliyun.market.sms.smsSignId}")
    private String smsSignId; // 官方示例：2e65b1bb3d054466b82f0c9d125465e2
    @Value("${aliyun.market.sms.templateId}")
    private String templateId; // 官方示例：908e94ccf08b4476ba6c876d13f084ad

    /**
     * 发送短信验证码（完全对齐官方示例）
     * @param phone 接收验证码的手机号（11位）
     * @param code 6位数字验证码
     * @return 发送是否成功
     */
    public boolean sendSms(String phone, String code) {
        try {
            // 2. 构建请求头（官方示例：Authorization = APPCODE + 空格 + appcode）
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "APPCODE " + appcode);
            headers.put("Content-Type", "application/x-www-form-urlencoded");

            // 3. 构建Query参数（完全对齐官方示例的参数）
            Map<String, Object> querys = new HashMap<>();
            querys.put("mobile", phone); // 接收手机号
            querys.put("param", "**code**:" + code + ",**minute**:5"); // 模板参数（官方格式）
            querys.put("smsSignId", smsSignId); // 短信前缀ID（官方示例固定值替换为你的）
            querys.put("templateId", templateId); // 短信模板ID（官方示例固定值替换为你的）

            // 4. 发送POST请求（官方示例指定method=POST）
            // 拼接完整请求地址：host + path
            String fullUrl = host + path;
            HttpResponse response = HttpRequest.post(fullUrl)
                    .addHeaders(headers)
                    .form(querys) // 传递Query参数（官方示例用querys传递）
                    .timeout(5000)
                    .execute();

            // 5. 解析响应结果（Hutool JSON，无fastjson依赖）
            if (response.isOk()) {
                String result = response.body();
                JSONObject jsonResult = JSONUtil.parseObj(result);

                // 按需调整成功标识（根据接口实际返回的字段，比如code=0/成功=true）
                // 先打印响应结果，方便你确认字段名
                log.info("短信接口响应结果：{}", result);

                // 通用判断逻辑（可根据实际返回调整）
                String respCode = jsonResult.getStr("code");
                String respMsg = jsonResult.getStr("msg");

                if ("0".equals(respCode) || "success".equals(respMsg) || "成功".equals(respMsg)) {
                    log.info("阿里云市场短信发送成功，手机号：{}，验证码：{}", phone, code);
                    return true;
                } else {
                    log.error("短信发送失败，手机号：{}，错误信息：{}", phone, respMsg);
                    return false;
                }
            } else {
                log.error("短信接口调用失败，手机号：{}，HTTP状态码：{}", phone, response.getStatus());
                return false;
            }
        } catch (Exception e) {
            log.error("短信发送异常，手机号：{}，异常信息：{}", phone, e.getMessage(), e);
            return false;
        }
    }
}