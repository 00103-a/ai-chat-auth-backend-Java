package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class RedisConfig {

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    @Bean
    public DefaultRedisScript<Long> rateLimitScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setResultType(Long.class);
        script.setScriptText("""
                local current = redis.call('GET', KEYS[1])
                if current == false then
                    redis.call('SET', KEYS[1], 1, 'EX', tonumber(ARGV[1]))
                    return 1
                end
                if tonumber(current) < tonumber(ARGV[2]) then
                    local count = redis.call('INCR', KEYS[1])
                    return count
                end
                return -1
                """);
        return script;
    }
}
