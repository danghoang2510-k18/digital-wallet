package com.example.digital_wallet.redis.service;


import com.example.digital_wallet.transaction.entity.TransactionType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
@Slf4j
public class IdempotencyService {

    StringRedisTemplate redisTemplate;

    static String PREFIX = "idempotency:transaction:";

    public boolean tryAcquire(String idempotencyKey,
                              UUID userId,
                              TransactionType type)
    {
        String key = PREFIX
                + type + ":"
                + userId + ":"
                + idempotencyKey
                ;

        Boolean success = redisTemplate
                .opsForValue()
                .setIfAbsent(
                        key,
                        "PROCESSING",
                        Duration.ofSeconds(30)
                );

        return Boolean.TRUE.equals(success);

    }


    public void markCompleted(
            String idempotencyKey,
            UUID userId,
            TransactionType type,
            String transactionId
    ) {

        String key = PREFIX
                + type + ":"
                + userId + ":"
                + idempotencyKey
                ;

        redisTemplate.opsForValue()
                .set(
                        key,
                        transactionId,
                        Duration.ofHours(24)
                );
    }

    public void markCompletedAfterCommit(
            String idempotencyKey,
            UUID userId,
            TransactionType type,
            String transactionId
    ) {

        if (!TransactionSynchronizationManager
                .isSynchronizationActive()) {
            throw new IllegalStateException(
                    "No active transaction synchronization"
            );
        }

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCommit() {

                                try {
                                    markCompleted(
                                            idempotencyKey,
                                            userId,
                                            type,
                                            transactionId
                                    );

                                } catch (Exception ex) {

                                    log.error(
                                            "Failed to mark idempotency completed: {}",
                                            transactionId,
                                            ex
                                    );
                                }
                            }
                        }
                );
    }



    public String getValue(String idempotencyKey,
                           UUID userId,
                           TransactionType type) {
        String key = PREFIX
                + type + ":"
                + userId + ":"
                + idempotencyKey
                ;

        return redisTemplate
                .opsForValue()
                .get(key);
    }

    public void removeValue(String idempotencyKey,
                             UUID userId,
                             TransactionType type)
    {
        String key = PREFIX
                + type + ":"
                + userId + ":"
                + idempotencyKey
                ;
        redisTemplate.delete(key);
    }


    public void removeValueAfterRollback(
            String idempotencyKey,
            UUID userId,
            TransactionType type
    ) {

        if (!TransactionSynchronizationManager
                .isSynchronizationActive()) {
            throw new IllegalStateException(
                    "No active transaction synchronization"
            );
        }

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status ==
                                        TransactionSynchronization.STATUS_ROLLED_BACK) {

                                    try {
                                        removeValue(
                                                idempotencyKey,
                                                userId,
                                                type
                                        );

                                    } catch (Exception ex) {

                                        log.error(
                                                "Failed to remove idempotency key after rollback",
                                                ex
                                        );
                                    }
                                }
                            }
                        }
                );
    }


}
