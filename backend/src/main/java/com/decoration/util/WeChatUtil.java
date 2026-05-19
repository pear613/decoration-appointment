package com.decoration.util;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WeChatUtil {

    @Value("${wechat.appId:your-app-id}")
    private String appId;

    @Value("${wechat.appSecret:your-app-secret}")
    private String appSecret;

    @Value("${wechat.dev-mode:false}")
    private boolean devMode;

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    public String getOpenid(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }

        if (devMode || "your-app-id".equals(appId)) {
            return "dev_openid_" + code;
        }

        try {
            JSONObject params = new JSONObject();
            params.set("appid", appId);
            params.set("secret", appSecret);
            params.set("js_code", code);
            params.set("grant_type", "authorization_code");

            String response = HttpUtil.get(CODE2SESSION_URL, params);
            JSONObject result = JSONUtil.parseObj(response);

            if (result.containsKey("openid")) {
                return result.getStr("openid");
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public String getSessionKey(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }

        if (devMode || "your-app-id".equals(appId)) {
            return "dev_session_key";
        }

        try {
            JSONObject params = new JSONObject();
            params.set("appid", appId);
            params.set("secret", appSecret);
            params.set("js_code", code);
            params.set("grant_type", "authorization_code");

            String response = HttpUtil.get(CODE2SESSION_URL, params);
            JSONObject result = JSONUtil.parseObj(response);

            if (result.containsKey("session_key")) {
                return result.getStr("session_key");
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}