package com.tencent.wxcloudrun.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取用户手机号控制器 - 基于CloudID（严格按照示例代码转换）
 */
@RestController
public class PhoneCloudIdController {

    final Logger logger = LoggerFactory.getLogger(PhoneCloudIdController.class);

    @Autowired
    private WxMaService wxMaService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WechatApiService wechatApiService;

    /**
     * 通过CloudID获取手机号，严格按照示例代码实现
     * 注意：微信的getopendata接口通常不用于获取手机号等敏感数据
     * 这里是为了符合示例代码而实现，实际生产中应使用专门的手机号获取接口
     *
     * @param cloudIdRequest 包含cloudId的请求体
     * @param openid 微信OpenID从请求头中获取
     * @return 手机号信息
     */
    @PostMapping("/phone")
    public ResponseEntity<?> getPhoneByCloudId(@RequestBody Map<String, Object> cloudIdRequest,
                                               @RequestHeader("x-wx-openid") String openid) {
        logger.info("获取手机号请求, OpenID: {}, Request: {}", openid, cloudIdRequest);

        try {
            // 从请求体中获取cloudID
            String cloudId = (String) cloudIdRequest.get("cloudid");

            if (cloudId == null || cloudId.isEmpty()) {
                return ResponseEntity.ok("get phone failed"); // 统一的错误处理
            }

            // 构建API URL，与示例代码一致
            String apiUrl = "https://api.weixin.qq.com/wxa/getopendata?openid=" + openid;

            // 准备请求体，与示例代码一致
            List<String> cloudIdList = new ArrayList<>();
            cloudIdList.add(cloudId);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("cloudid_list", cloudIdList.toArray());

            // 调用微信API
            String response = wechatApiService.callWechatApi(apiUrl, requestBody);

            if (response == null) {
                return ResponseEntity.ok("get phone failed");
            }

            // 解析响应，与示例代码一致
            JsonNode rootNode = objectMapper.readTree(response);

            // 获取 data_list[0]，与示例代码一致
            JsonNode dataListNode = rootNode.get("data_list");
            if (dataListNode != null && dataListNode.isArray() && dataListNode.size() > 0) {
                JsonNode dataNode = dataListNode.get(0);

                // 获取 data.json，与示例代码一致
                JsonNode jsonNode = dataNode.get("json");
                if (jsonNode != null) {
                    String jsonDataStr = jsonNode.asText();

                    // 解析嵌套的JSON数据，与示例代码一致
                    JsonNode jsonData = objectMapper.readTree(jsonDataStr);
                    JsonNode phoneDataNode = jsonData.get("data");

                    if (phoneDataNode != null) {
                        // 获取 phoneNumber，与示例代码一致
                        JsonNode phoneNumberNode = phoneDataNode.get("phoneNumber");
                        if (phoneNumberNode != null) {
                            String phoneNumber = phoneNumberNode.asText();
                            return ResponseEntity.ok(phoneNumber);
                        }
                    }
                }
            }

            return ResponseEntity.ok("get phone failed");
        } catch (Exception e) {
            logger.error("获取手机号失败", e);
            return ResponseEntity.ok("get phone failed");
        }
    }
}