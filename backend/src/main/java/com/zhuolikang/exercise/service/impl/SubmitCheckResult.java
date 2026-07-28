package com.zhuolikang.exercise.service.impl;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubmitCheckResult {
    private boolean success;
    private String message;

    public static SubmitCheckResult success() {
        return new SubmitCheckResult(true, null);
    }

    public static SubmitCheckResult fail(String message) {
        return new SubmitCheckResult(false, message);
    }
}
