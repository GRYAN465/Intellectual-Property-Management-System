package com.GJSMZ.patent.util;

import com.aliyun.api.gateway.demo.util.HttpUtils;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.Header;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class SmsUtil {
    @Value("${aliyun.market.sms.host}")
    private String host; // host：https://gyytz.market.alicloudapi.com
    @Value("${aliyun.market.sms.path}")
    private String path; // path：/sms/smsSend
    @Value("${aliyun.market.sms.appcode}")
    private String appcode; // AppCode
    @Value("${aliyun.market.sms.smsSignId}")
    private String smsSignId; // 短信前缀ID
    @Value("${aliyun.market.sms.templateId}")
    private String templateId; // 短信模板ID

    /**
     * 发送短信验证码（官方的HttpUtils）
     */
    public boolean sendSms(String phone, String code) {
        String method = "POST";
        // 1. 构建请求头
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "APPCODE " + appcode);

        // 2. 构建请求参数
        Map<String, String> querys = new HashMap<>();
        querys.put("mobile", phone);
        querys.put("param", "**code**:" + code + ",**minute**:5"); // 合规模板参数
        querys.put("smsSignId", smsSignId);
        querys.put("templateId", templateId);

        // 3. 请求体（官方要求为空）
        Map<String, String> bodys = new HashMap<>();

        try {
            // 4. 调用官方HttpUtils发送请求
            HttpResponse response = HttpUtils.doPost(host, path, method, headers, querys, bodys);

            // 输出完整官方回传信息
            // 1. 输出HTTP响应状态码（官方提示的403/200等）
            int statusCode = response.getStatusLine().getStatusCode();
            System.out.println("===== 官方接口回传信息 =====");
            System.out.println("1. HTTP响应状态码：" + statusCode);

            // 2. 输出响应头（完整）
            System.out.println("2. 响应头：");
            Header[] allHeaders = response.getAllHeaders();
            for (Header header : allHeaders) {
                System.out.println("   " + header.getName() + ": " + header.getValue());
            }

            // 3. 输出官方完整响应体（核心回传数据）
            String responseBody = EntityUtils.toString(response.getEntity());
            System.out.println("3. 官方完整响应体：" + responseBody);
            System.out.println("===========================");

            // ========== 日志同步记录（便于线上排查） ==========
            log.info("【短信接口】HTTP状态码：{}，官方完整响应体：{}", statusCode, responseBody);

            // ========== 解析响应 ==========
            // 校验HTTP状态码
            if (statusCode != 200) {
                System.out.println("【错误】HTTP响应状态码非200，可能原因：" +
                        (statusCode == 403 ? "AppCode错误/次数用完/权限不足" : "接口地址错误/网络问题"));
                log.error("短信接口HTTP异常，状态码：{}，手机号：{}", statusCode, phone);
                return false;
            }

            // 解析JSON响应体
            Map<String, Object> respMap = JSONUtil.toBean(responseBody, Map.class);
            String respCode = (String) respMap.get("code");

            // 成功判定（官方code=0）
            if ("0".equals(respCode)) {
                String smsid = (String) respMap.get("smsid");
                String balance = (String) respMap.get("balance");
                System.out.println("【成功】短信发送请求提交成功！smsid：" + smsid + "，剩余次数：" + balance);
                log.info("短信发送成功，手机号：{}，验证码：{}，smsid：{}，剩余次数：{}",
                        phone, code, smsid, balance);
                return true;
            } else {
                // 错误解析（官方ILLEGAL_WORDS字段）
                String msg = (String) respMap.get("msg");
                Object illegalWords = respMap.get("ILLEGAL_WORDS");
                System.out.println("【失败】短信发送失败！错误码：" + respCode + "，错误信息：" + msg +
                        (illegalWords != null ? "，敏感词：" + illegalWords : ""));
                log.error("短信发送失败，手机号：{}，错误码：{}，错误信息：{}，敏感词：{}",
                        phone, respCode, msg, illegalWords);
                return false;
            }
        } catch (Exception e) {
            System.out.println("【异常】短信发送过程出错：" + e.getMessage());
            log.error("短信发送异常，手机号：{}", phone, e);
            return false;
        }
    }
}
