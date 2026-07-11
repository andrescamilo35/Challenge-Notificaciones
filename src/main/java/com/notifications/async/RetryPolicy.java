package com.notifications.async;

public class RetryPolicy {

    private final int maxAttempts;
    private final long initialDelayMillis;
    private final long maxDelayMillis;
    private final double backoffMultiplier;
    private final boolean exponentialBackoff;

    private RetryPolicy(Builder builder) {
        this.maxAttempts = builder.maxAttempts;
        this.initialDelayMillis = builder.initialDelayMillis;
        this.maxDelayMillis = builder.maxDelayMillis;
        this.backoffMultiplier = builder.backoffMultiplier;
        this.exponentialBackoff = builder.exponentialBackoff;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static RetryPolicy defaultPolicy() {
        return builder().build();
    }

    public static RetryPolicy noRetry() {
        return builder().maxAttempts(1).build();
    }

    public static RetryPolicy fixedDelay(int maxAttempts, long delayMillis) {
        return builder()
                .maxAttempts(maxAttempts)
                .initialDelayMillis(delayMillis)
                .exponentialBackoff(false)
                .build();
    }

    public static RetryPolicy exponentialBackoff(int maxAttempts, long initialDelayMillis) {
        return builder()
                .maxAttempts(maxAttempts)
                .initialDelayMillis(initialDelayMillis)
                .exponentialBackoff(true)
                .build();
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getInitialDelayMillis() {
        return initialDelayMillis;
    }

    public long getMaxDelayMillis() {
        return maxDelayMillis;
    }

    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }

    public boolean isExponentialBackoff() {
        return exponentialBackoff;
    }

    public long getDelayForAttempt(int attempt) {
        if (!exponentialBackoff) {
            return initialDelayMillis;
        }
        long delay = (long) (initialDelayMillis * Math.pow(backoffMultiplier, attempt - 1));
        return Math.min(delay, maxDelayMillis);
    }

    public static class Builder {
        private int maxAttempts = 3;
        private long initialDelayMillis = 1000L;
        private long maxDelayMillis = 30000L;
        private double backoffMultiplier = 2.0;
        private boolean exponentialBackoff = true;

        public Builder maxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
            return this;
        }

        public Builder initialDelayMillis(long initialDelayMillis) {
            this.initialDelayMillis = initialDelayMillis;
            return this;
        }

        public Builder maxDelayMillis(long maxDelayMillis) {
            this.maxDelayMillis = maxDelayMillis;
            return this;
        }

        public Builder backoffMultiplier(double backoffMultiplier) {
            this.backoffMultiplier = backoffMultiplier;
            return this;
        }

        public Builder exponentialBackoff(boolean exponentialBackoff) {
            this.exponentialBackoff = exponentialBackoff;
            return this;
        }

        public RetryPolicy build() {
            return new RetryPolicy(this);
        }
    }
}
