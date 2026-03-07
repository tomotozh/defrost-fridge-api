# 微信小程序获取用户手机号接口

## 接口说明

此接口用于从小程序前端获取用户的手机号码。小程序前端通过 `wx.getPhoneNumber` API 获取加密数据，然后发送到此后端接口进行解密获取真实手机号。

## 接口地址

POST /api/phone/get-phone-number

## 请求参数

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| encryptedData | string | 是 | 小程序前端获取的加密数据 |
| iv | string | 是 | 加密算法的初始向量 |
| code | string | 是 | 微信登录凭证code |

## 配置要求

在 `application.yml` 中配置以下微信小程序参数：

```yaml
wx:
  miniprogram:
    env-id: ${WX_ENV_ID:}  # 云开发环境ID，通过环境变量配置
    appid: ${WX_APPID:}   # 小程序APPID，通过环境变量配置
    secret: ${WX_SECRET:} # 小程序SECRET，通过环境变量配置
```

## 小程序前端调用示例

```javascript
// 获取手机号授权
wx.getPhoneNumber({
  complete: (res) => {
    console.log(res);

    // 发送加密数据到后端
    wx.request({
      url: 'http://your-server-domain/api/phone/get-phone-number',
      method: 'POST',
      data: {
        encryptedData: res.detail.encryptedData,
        iv: res.detail.iv,
        code: loginCode // 之前获取的登录code
      },
      success: (response) => {
        console.log('手机号信息:', response.data);
      }
    });
  }
});
```

## 响应格式

成功时返回:

```json
{
  "code": 0,
  "errorMsg": "",
  "data": {
    "phoneNumber": "13800138000",
    "purePhoneNumber": "13800138000",
    "countryCode": "86",
    "watermark": {
      "timestamp": 1234567890,
      "appid": "your-appid"
    }
  }
}
```

失败时返回:

```json
{
  "code": 0,
  "errorMsg": "错误信息",
  "data": {}
}
```