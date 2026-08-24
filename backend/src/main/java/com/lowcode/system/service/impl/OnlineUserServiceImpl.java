package com.lowcode.system.service.impl;

import com.lowcode.common.exception.BizException;
import com.lowcode.system.entity.SysUser;
import com.lowcode.system.service.OnlineUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 在线用户管理：基于 Redis，key 设计 login:token:{userId}。
 * 面试点：为什么用 Redis 而非 DB？—— 高频读写、天然 TTL 过期、支持集群共享。
 * 数据存在 Hash 中，字段：userId/username/nickname/roles/loginTime。
 */
@Service
public class OnlineUserServiceImpl implements OnlineUserService {

    private static final String LOGIN_KEY_PREFIX = "login:token:";
    private static final Duration LOGIN_TTL = Duration.ofMinutes(30);

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public void recordLogin(SysUser user, List<String> roles) {
        String key = LOGIN_KEY_PREFIX + user.getId();
        Map<String, String> map = new HashMap<>();
        map.put("userId", String.valueOf(user.getId()));
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname() == null ? "" : user.getNickname());
        map.put("roles", String.join(",", roles == null ? List.of() : roles));
        map.put("loginTime", java.time.LocalDateTime.now().toString());
        redisTemplate.opsForHash().putAll(key, map);
        redisTemplate.expire(key, LOGIN_TTL);
    }

    @Override
    public void removeLogin(Long userId) {
        redisTemplate.delete(LOGIN_KEY_PREFIX + userId);
    }

    @Override
    public List<Map<String, Object>> listOnline() {
        Set<String> keys = redisTemplate.keys(LOGIN_KEY_PREFIX + "*");
        List<Map<String, Object>> result = new ArrayList<>();
        if (keys == null) {
            return result;
        }
        for (String key : keys) {
            Map<Object, Object> hash = redisTemplate.opsForHash().entries(key);
            if (hash.isEmpty()) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            hash.forEach((k, v) -> item.put(String.valueOf(k), v));
            item.put("ttl", redisTemplate.getExpire(key, TimeUnit.SECONDS));
            result.add(item);
        }
        result.sort((a, b) -> String.valueOf(b.get("loginTime")).compareTo(String.valueOf(a.get("loginTime"))));
        return result;
    }

    @Override
    public void forceLogout(Long userId) {
        Boolean deleted = redisTemplate.delete(LOGIN_KEY_PREFIX + userId);
        if (deleted == null || !deleted) {
            throw new BizException("该用户不在线");
        }
    }
}