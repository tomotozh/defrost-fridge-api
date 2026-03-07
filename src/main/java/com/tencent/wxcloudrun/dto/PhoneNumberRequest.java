package com.tencent.wxcloudrun.dto;

public class PhoneNumberRequest {
    private String encryptedData;  // 加密数据
    private String iv;             // 初始化向量
    private String code;           // 微信登录凭证code

    public String getEncryptedData() {
        return encryptedData;
    }

    public void setEncryptedData(String encryptedData) {
        this.encryptedData = encryptedData;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}