package com.example.digital_wallet.kafka.event;


import com.example.digital_wallet.transaction.entity.BaseTransaction;
import com.example.digital_wallet.transaction.entity.TransactionType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class OutboxService {
    OutboxEventRepository outboxEventRepository;
    ObjectMapper objectMapper;




    public void saveTransactionCompletedEvent(
            BaseTransaction transaction,
            TransactionCompletedEvent event
    ) {


        try {

            String payload =
                    objectMapper.writeValueAsString(event);

            TransactionType transactionType = event.getTransactionType();

            OutboxEvent outboxEvent =
                    OutboxEvent.builder()
                            .transactionType(transactionType)
                            .transactionId(transaction.getId())
                            .transactionStatus(transaction.getStatus())
                            .payload(payload)
                            .status(OutboxStatus.PENDING)
                            .createdAt(OffsetDateTime.now())
                            .build();

            outboxEventRepository.save(outboxEvent);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot serialize outbox event",
                    e
            );
        }
    }
}
