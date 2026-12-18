package com.campus.pet.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后端根路径说明页：避免把 8080 当成前端地址时只看到一个 404。
 * 真正的前端地址由 app.frontend-url 配置，默认是 Vite 开发服务器。
 */
@RestController
public class RootController {

    private final String frontendUrl;

    public RootController(@Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String index() {
        return """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>爪伴 · 后端服务已启动</title>
                  <style>
                    body{margin:0;min-height:100vh;display:grid;place-items:center;
                         font-family:"PingFang SC","Microsoft YaHei",sans-serif;
                         background:linear-gradient(150deg,#1f4438,#2e6b5a);color:#eef5ef}
                    .card{background:#fff;color:#1b2b26;border-radius:24px;padding:40px 44px;
                          box-shadow:0 24px 60px rgba(0,0,0,.25);text-align:center;max-width:520px}
                    .paw{font-size:44px}
                    h1{font-size:24px;margin:12px 0 8px}
                    p{color:#6b7c76;font-size:14px;line-height:1.8;margin:0 0 20px}
                    a{display:inline-block;background:#2e6b5a;color:#fff;text-decoration:none;
                      padding:12px 26px;border-radius:12px;font-weight:600}
                    a:hover{background:#1f4d3f}
                    code{background:#eef3ed;border-radius:6px;padding:2px 6px;font-size:12px;color:#3c5049}
                  </style>
                </head>
                <body>
                  <div class="card">
                    <div class="paw">🐾</div>
                    <h1>后端服务已启动</h1>
                    <p>
                      这里是 API 服务（端口 8080），页面在另一个地址。<br>
                      前端开发服务器：<code>%s</code>
                    </p>
                    <a href="%s">打开爪伴前端页面</a>
                  </div>
                </body>
                </html>
                """.formatted(frontendUrl, frontendUrl);
    }
}
