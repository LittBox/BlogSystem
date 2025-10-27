package com.example.service.impl;

import com.example.entity.auth.Account;
import com.example.mapper.UserMapper;
import com.example.service.AuthorizeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthorizeServiceImpl implements AuthorizeService {

    @Value("${spring.mail.username}")
    String from;



    @Resource
    UserMapper mapper;

    @Resource
    MailSender mailSender;

    // 移除 RedisTemplate 依赖
    // @Resource
    // StringRedisTemplate template;

    // 添加内存缓存替代 Redis
    private final Map<String, CacheItem> memoryCache = new ConcurrentHashMap<>();

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 缓存项类，包含值和过期时间
    private static class CacheItem {
        String value;
        long expireTime;

        CacheItem(String value, long expireTime) {
            this.value = value;
            this.expireTime = expireTime;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    // 清理过期缓存的方法
    private void cleanExpiredCache() {
        memoryCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if(username == null)
            throw new UsernameNotFoundException("用户名不能为空");
        Account account = mapper.findAccountByNameOrEmail(username);
        if(account == null)
            throw new UsernameNotFoundException("用户名或密码错误");
        return User
                .withUsername(account.getUsername())
                .password(account.getPassword())
                .roles("user")
                .build();
    }

    @Override
    public String sendValidateEmail(String email, String sessionId, boolean hasAccount) {
        // 先清理过期缓存
        cleanExpiredCache();

        String key = "email:" + sessionId + ":" + email + ":" + hasAccount;

        // 检查内存缓存中是否已存在
        if(memoryCache.containsKey(key)) {
            CacheItem item = memoryCache.get(key);
            if(!item.isExpired()) {
                long expire = (item.expireTime - System.currentTimeMillis()) / 1000;
                if(expire > 120) return "请求频繁，请稍后再试";
            }
        }

        Account account = mapper.findAccountByNameOrEmail(email);
        if(hasAccount && account == null) return "没有此邮件地址的账户";
        if(!hasAccount && account != null) return "此邮箱已被其他用户注册";

        Random random = new Random();
        int code = random.nextInt(899999) + 100000;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("您的验证邮件");
        message.setText("验证码是：" + code);

        try {
            mailSender.send(message);
            // 存储到内存缓存，3分钟过期
            long expireTime = System.currentTimeMillis() + 3 * 60 * 1000; // 3分钟
            memoryCache.put(key, new CacheItem(String.valueOf(code), expireTime));
            return null;
        } catch (MailException e) {
            e.printStackTrace();
            return "邮件发送失败，请检查邮件地址是否有效";
        }
    }

    @Override
    public String validateAndRegister(String username, String password, String email, String code, String sessionId) {
        // 先清理过期缓存
        cleanExpiredCache();

        String key = "email:" + sessionId + ":" + email + ":false";

        if(memoryCache.containsKey(key)) {
            CacheItem item = memoryCache.get(key);
            if(item.isExpired()) {
                memoryCache.remove(key);
                return "验证码失效，请重新请求";
            }

            String cachedCode = item.value;
            if(cachedCode.equals(code)) {
                Account account = mapper.findAccountByNameOrEmail(username);
                if(account != null) return "此用户名已被注册，请更换用户名";

                // 删除缓存
                memoryCache.remove(key);

                password = encoder.encode(password);
                if (mapper.createAccount(username, password, email) > 0) {
                    return null;
                } else {
                    return "内部错误，请联系管理员";
                }
            } else {
                return "验证码错误，请检查后再提交";
            }
        } else {
            return "请先请求一封验证码邮件";
        }
    }

    @Override
    public String validateOnly(String email, String code, String sessionId) {
        // 先清理过期缓存
        cleanExpiredCache();

        String key = "email:" + sessionId + ":" + email + ":true";

        if(memoryCache.containsKey(key)) {
            CacheItem item = memoryCache.get(key);
            if(item.isExpired()) {
                memoryCache.remove(key);
                return "验证码失效，请重新请求";
            }

            String cachedCode = item.value;
            if(cachedCode.equals(code)) {
                // 删除缓存
                memoryCache.remove(key);
                return null;
            } else {
                return "验证码错误，请检查后再提交";
            }
        } else {
            return "请先请求一封验证码邮件";
        }
    }

    @Override
    public boolean resetPassword(String password, String email) {
        password = encoder.encode(password);
        return mapper.resetPasswordByEmail(password, email) > 0;
    }
}