package com.persee.workstation.infra.mq;

import java.time.LocalDateTime;

public record MqttMessageReceivedEvent(
        String topic,
        int qos,
        String payload,
        LocalDateTime receivedAt
) {
}
