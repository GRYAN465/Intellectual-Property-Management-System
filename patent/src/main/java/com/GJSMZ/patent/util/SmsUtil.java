package com.GJSMZ.patent.util;

import com.aliyun.api.gateway.demo.util.HttpUtils;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class SmsUtil {
    @Value("${aliyun.market.sms.host}")
    private String host; // 官方文档的host：https://gyytz.market.alicloudapi.com
    @Value("${aliyun.market.sms.path}")
    private String path; // 官方文档的path：/sms/smsSend
    @Value("${aliyun.market.sms.appcode}")
    private String appcode; // 你的AppCode
    @Value("${aliyun.market.sms.smsSignId}")
    private String smsSignId; // 官方文档示例：2e65b1bb3d054466b82f0c9d125465e2（替换为你的）
    @Value("${aliyun.market.sms.templateId}")
    private String templateId; // 官方文档示例：908e94ccf08b4476ba6c876d13f084ad（替换为你的）

    /**
     * 发送短信验证码（使用官方HttpUtils，完全适配接口要求）
     */
    public boolean sendSms(String phone, String code) {
        String method = "POST";
        // 1. 构建请求头（官方要求）
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "APPCODE " + appcode);

        // 2. 构建请求参数（严格按官方文档）
        Map<String, String> querys = new HashMap<>();
        querys.put("mobile", phone);
        querys.put("param", "**code**:" + code + ",**minute**:5"); // 合规模板参数
        querys.put("smsSignId", smsSignId); // 替换为你的短信前缀ID
        querys.put("templateId", templateId); // 替换为你的短信模板ID

        // 3. 请求体（官方文档中bodys为空）
        Map<String, String> bodys = new HashMap<>();

        try {
            // 4. 调用官方HttpUtils发送请求（核心修复）
            HttpResponse response = HttpUtils.doPost(host, path, method, headers, querys, bodys);
            // 5. 获取响应内容（官方要求的方式）
            String responseBody = EntityUtils.toString(response.getEntity());
            log.info("短信接口官方响应结果：{}", responseBody);

            // 6. 解析响应
            Map<String, Object> respMap = JSONUtil.toBean(responseBody, Map.class);
            String respCode = (String) respMap.get("code");

            // 7. 判断是否成功（官方code=0为成功）
            if ("0".equals(respCode)) {
                log.info("短信发送成功，手机号：{}，验证码：{}，smsid：{}",
                        phone, code, respMap.get("smsid"));
                return true;
            } else {
                String msg = (String) respMap.get("msg");
                log.error("短信发送失败，手机号：{}，错误码：{}，错误信息：{}",
                        phone, respCode, msg);
                return false;
            }
        } catch (Exception e) {
            log.error("短信发送异常，手机号：{}", phone, e);
            return false;
        }
    }
}
