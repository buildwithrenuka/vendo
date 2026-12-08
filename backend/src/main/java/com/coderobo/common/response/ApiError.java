package com.coderobo.common.response;

import java.time.Instant;

public record ApiError(String code, String message, Instant timestamp) {
}
