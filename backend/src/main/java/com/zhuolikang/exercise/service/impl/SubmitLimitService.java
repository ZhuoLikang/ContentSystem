package com.zhuolikang.exercise.service.impl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Slf4j
public class SubmitLimitService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 综合检查：频次限制 + 防重复提交
     */
    public SubmitCheckResult checkAndSubmit(String userId, String bizType, int maxPerDay) {
        String today = LocalDate.now().toString();

        // ===== 1. 频次限制（一天内总次数） =====
        String freqKey = String.format("freq:%s:%s:%s", userId, bizType, today);
        Long currentCount = redisTemplate.opsForValue().increment(freqKey);

        if (currentCount == 1) {
            // 首次提交，设置过期到当天结束
            long secondsToEndDay = getSecondsToEndOfDay();
            redisTemplate.expire(freqKey, Duration.ofSeconds(secondsToEndDay));
        }

        if (currentCount > maxPerDay) {
            // 超过限制，回退计数（虽然不完美，但可接受）
            redisTemplate.opsForValue().decrement(freqKey);
            return SubmitCheckResult.fail(String.format(
                    "您今天已提交%d次，最多%d次，请明天再试",
                    maxPerDay, maxPerDay
            ));
        }

        // ===== 2. 幂等防重（5秒内禁止重复） =====
        String idempotentKey = String.format("idempotent:%s:%s", userId, bizType);
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(idempotentKey, "1", Duration.ofSeconds(5));

        if (Boolean.FALSE.equals(acquired)) {
            // 幂等锁获取失败，说明5秒内重复提交
            // 需要回退频次计数
            redisTemplate.opsForValue().decrement(freqKey);
            return SubmitCheckResult.fail("操作太频繁，请稍后再试");
        }

        // ===== 3. 通过校验 =====
        log.info("用户 {} 提交 {} 通过，今日已提交 {} 次", userId, bizType, currentCount);
        return SubmitCheckResult.success();
    }

    /**
     * 获取到当天结束的秒数
     */
    private long getSecondsToEndOfDay() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime midnight = now.toLocalDate().atStartOfDay().plusDays(1);
        return Duration.between(now, midnight).getSeconds();
    }
}


