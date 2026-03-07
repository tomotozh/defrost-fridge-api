package com.tencent.wxcloudrun.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureWebMvc
class PhoneCloudIdControllerTest {

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private WechatApiService wechatApiService;

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testGetPhoneByCloudId_Success() throws Exception {
        // 准备测试数据
        Map<String, Object> request = new HashMap<>();
        request.put("cloudid", "mock_cloud_id");

        // Mock 微信API的响应
        String mockApiResponse = "{\n" +
                "  \"data_list\": [\n" +
                "    {\n" +
                "      \"json\": \"{\\\"data\\\": {\\\"phoneNumber\\\": \\\"13800138000\\\"}}\"\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        given(wechatApiService.callWechatApi(anyString(), any(Map.class))).willReturn(mockApiResponse);

        // 执行测试并验证返回结果
        mockMvc.perform(post("/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("x-wx-openid", "mock_openid"))
                .andExpect(status().isOk())
                .andExpect(content().string("13800138000")); // 验证返回的手机号
    }

    @Test
    void testGetPhoneByCloudId_Failure_EmptyCloudId() throws Exception {
        // 准备测试数据
        Map<String, Object> request = new HashMap<>();
        request.put("cloudid", ""); // 空的cloudid

        // Mock 微信API服务
        given(wechatApiService.callWechatApi(anyString(), any(Map.class))).willReturn("{}");

        mockMvc.perform(post("/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("x-wx-openid", "mock_openid"))
                .andExpect(status().isOk())
                .andExpect(content().string("get phone failed")); // 验证返回失败信息
    }

    @Test
    void testGetPhoneByCloudId_Failure_NoCloudId() throws Exception {
        // 准备测试数据，不包含cloudid字段
        Map<String, Object> request = new HashMap<>();

        // Mock 微信API服务
        given(wechatApiService.callWechatApi(anyString(), any(Map.class))).willReturn("{}");

        mockMvc.perform(post("/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("x-wx-openid", "mock_openid"))
                .andExpect(status().isOk())
                .andExpect(content().string("get phone failed"));
    }

    @Test
    void testGetPhoneByCloudId_Failure_ApiCallReturnsNull() throws Exception {
        // 准备测试数据
        Map<String, Object> request = new HashMap<>();
        request.put("cloudid", "mock_cloud_id");

        // Mock 微信API服务返回null（表示API调用失败）
        given(wechatApiService.callWechatApi(anyString(), any(Map.class))).willReturn(null);

        mockMvc.perform(post("/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("x-wx-openid", "mock_openid"))
                .andExpect(status().isOk())
                .andExpect(content().string("get phone failed")); // 验证返回失败信息
    }

    @Test
    void testGetPhoneByCloudId_Failure_MalformedResponse() throws Exception {
        // 准备测试数据
        Map<String, Object> request = new HashMap<>();
        request.put("cloudid", "mock_cloud_id");

        // Mock 一个格式错误的响应
        String mockResponse = "{\n" +
                "  \"data_list\": []\n" +  // 空数组
                "}";

        given(wechatApiService.callWechatApi(anyString(), any(Map.class))).willReturn(mockResponse);

        mockMvc.perform(post("/phone")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("x-wx-openid", "mock_openid"))
                .andExpect(status().isOk())
                .andExpect(content().string("get phone failed")); // 验证返回失败信息
    }
}