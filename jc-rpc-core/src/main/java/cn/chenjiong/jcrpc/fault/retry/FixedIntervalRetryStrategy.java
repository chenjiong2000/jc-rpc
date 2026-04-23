package cn.chenjiong.jcrpc.fault.retry;

import cn.chenjiong.jcrpc.model.RpcResponse;
import com.github.rholder.retry.*;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * 固定时间间隔 - 重试策略
 *
 */
@Slf4j
public class FixedIntervalRetryStrategy implements RetryStrategy {

    // 最大重试次数
    private final int maxRetryAttempt;
    // 单次重试等待时间
    private final int fixedWaitTime;
    // 单次重试等待时间单位
    private final TimeUnit waitTimeUnit;

    private static final int DEFAULT_MAX_RETRY_ATTEMPT = 3;
    private static final int DEFAULT_FIXED_WAIT_TIME = 3;
    private static final TimeUnit DEFAULT_WAIT_TIME_UNIT = TimeUnit.SECONDS;

    public FixedIntervalRetryStrategy(int fixedWaitTime, int maxRetryAttempt, TimeUnit waitTimeUnit) {
        this.fixedWaitTime = fixedWaitTime;
        this.maxRetryAttempt = maxRetryAttempt;
        this.waitTimeUnit = waitTimeUnit;
    }

    public FixedIntervalRetryStrategy() {
        this(DEFAULT_FIXED_WAIT_TIME, DEFAULT_MAX_RETRY_ATTEMPT, DEFAULT_WAIT_TIME_UNIT);
    }

    /**
     * 重试
     *
     * @param callable
     * @return
     * @throws ExecutionException
     * @throws RetryException
     */
    public RpcResponse doRetry(Callable<RpcResponse> callable) throws ExecutionException, RetryException {
        Retryer<RpcResponse> retryer = RetryerBuilder.<RpcResponse>newBuilder()
                .retryIfExceptionOfType(Exception.class)
                .withWaitStrategy(WaitStrategies.fixedWait(this.fixedWaitTime, this.waitTimeUnit))
                .withStopStrategy(StopStrategies.stopAfterAttempt(this.maxRetryAttempt))
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        log.info("重试次数 {}", attempt.getAttemptNumber());
                    }
                })
                .build();
        return retryer.call(callable);
    }

}
