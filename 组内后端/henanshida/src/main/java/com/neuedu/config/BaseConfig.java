package com.neuedu.config;

import com.neuedu.entity.SysDept;
import jakarta.annotation.Resource;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.time.Duration;

/**
 * 基础环境配置：跨域、异步超时、密码编码器、Redis 序列化与缓存管理器。
 *
 * <p>其中两项与患者端联调直接相关：</p>
 * <ul>
 *   <li>{@link #corsFilter()}：放行本地前端（127.0.0.1 / localhost 的任意开发端口）的跨域请求，
 *       未放行的源会被浏览器拦截，表现为"后端有日志但前端拿不到数据"；</li>
 *   <li>{@link #asyncConfigurer()}：把 Servlet 异步请求超时放宽到 300 秒，
 *       AI 流式接口（{@code /ai/chat/stream}、{@code /patient/recommend/stream}）依赖它，
 *       否则长回答会被容器提前掐断。</li>
 * </ul>
 */
@Configuration
public class BaseConfig {

    @Resource
    RedisConnectionFactory connectionFactory;

    /**
     * 调整 Spring MVC 异步请求的超时时间。
     *
     * <p>背景：返回 {@code StreamingResponseBody} 的接口会进入 Servlet 3 异步模式，
     * 默认超时通常不足 30 秒，模型生成长文本时会被强制中断（前端表现为流突然结束）。
     * 这里统一放宽到 300 秒，与模型侧 {@code timeout: 300000} 保持一致。</p>
     *
     * @return 仅负责异步超时配置的 WebMvcConfigurer
     */
    @Bean
    org.springframework.web.servlet.config.annotation.WebMvcConfigurer asyncConfigurer() {
        return new org.springframework.web.servlet.config.annotation.WebMvcConfigurer() {
            @Override
            public void configureAsyncSupport(org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer configurer) {
                configurer.setDefaultTimeout(300000);
            }
        };
    }

    /**
     * 全局跨域过滤器：允许任意方法、任意请求头，来源白名单覆盖本地开发的任意端口。
     *
     * <p>注意此处未开启 {@code allowCredentials}，因此前端不能携带 Cookie 跨域；
     * 本系统的登录态走请求头 {@code Authorization} 传 token，正好不依赖 Cookie。</p>
     *
     * @return 对全部请求路径生效的 CORS 过滤器
     */
    @Bean
    CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOriginPattern("http://127.0.0.1:*");
        configuration.addAllowedOriginPattern("http://localhost:*");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        source.registerCorsConfiguration("/**", configuration);
        CorsFilter corsFilter = new CorsFilter(source);
        return corsFilter;
    }

    /**
     * 密码编码器：用户密码以 BCrypt 哈希入库，登录时用 {@code matches} 校验，不可逆。
     *
     * @return BCrypt 编码器
     */
    @Bean
    PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 业务用 RedisTemplate：String key + JSON value。
     *
     * <p>命名为 {@code wyRedisTemplate} 是为了与 Spring Boot 自动装配的默认 {@code redisTemplate} 区分；
     * AI 会话记忆（{@link com.neuedu.chat.RedisChatMemoryStore}）就是通过这个名字注入使用的。</p>
     *
     * @return 可存储任意对象的 RedisTemplate
     */
    @Bean(name = "wyRedisTemplate")
    RedisTemplate<String, Object> getRedisTemplate() {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return redisTemplate;
    }

    /**
     * Spring Cache 管理器（Redis 实现），统一 TTL 90 天。
     *
     * <p>key 用 String 序列化便于在 Redis 中排查，value 用 Jackson 序列化以支持对象缓存。</p>
     *
     * @return 基于 Redis 的缓存管理器
     */
    @Bean
    CacheManager getCacheManager () {
        CacheManager cacheManager = new RedisCacheManager(
                RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory),
                RedisCacheConfiguration.defaultCacheConfig()
                        .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                        .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()))
                        .entryTtl(Duration.ofDays(90))
        );
        return cacheManager;
    }


}
