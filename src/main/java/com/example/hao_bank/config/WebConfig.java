package com.example.hao_bank.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 設定類別
 *
 * 主要用途：設定 CORS（跨來源資源共享）
 *
 * 為什麼需要 CORS？
 * 前端 React 開發伺服器運行在 http://localhost:3000
 * 後端 Spring Boot 運行在 http://localhost:8080
 * 瀏覽器基於安全考量，預設不允許不同來源（Origin）之間的請求。
 * 設定 CORS 後，允許前端跨域呼叫後端 API。
 *
 * @Configuration 標記此類別為 Spring 設定類別，
 * Spring 啟動時會自動載入並套用其中的設定。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * 設定 CORS 規則
     *
     * addMapping("/**")：對所有 API 路徑生效
     * allowedOrigins：允許的前端來源網址
     * allowedMethods：允許的 HTTP 方法
     * allowedHeaders("*")：允許所有請求標頭
     * allowCredentials(true)：允許攜帶 Cookie（如果需要的話）
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:3000")  // React 開發伺服器預設埠號
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
