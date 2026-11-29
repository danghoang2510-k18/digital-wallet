package com.example.digital_wallet.kafka.event;

import com.example.digital_wallet.transaction.entity.TransactionType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;


@JsonTypeInfo(
//      Sử dụng 1 tên định danh để phân biệt
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "transactionType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(
                value = TransferCompletedEvent.class,
                name = "TRANSFER"
        ),
        @JsonSubTypes.Type(
                value = TopUpCompletedEvent.class,
                name = "TOP_UP"
        ),
        @JsonSubTypes.Type(
                value = WithdrawCompletedEvent.class,
                name = "WITHDRAW"
        )
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class TransactionCompletedEvent {
    UUID eventId;
    UUID transactionId;
    TransactionType transactionType;
    BigDecimal amount;
    OffsetDateTime occurredAt;
}
