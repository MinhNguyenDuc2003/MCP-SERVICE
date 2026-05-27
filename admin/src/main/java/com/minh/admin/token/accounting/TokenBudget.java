package com.minh.admin.token.accounting;

public record TokenBudget(long limit, long used) {
    public long remaining() { return limit - used; }
}
