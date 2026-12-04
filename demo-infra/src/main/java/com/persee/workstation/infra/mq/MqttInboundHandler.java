package com.persee.workstation.infra.mq;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.Message;

import java.time.LocalDateTime;

public class MqttInboundHandler {

    private final ApplicationEventPublisher eventPublisher;

    public MqttInboundHandler(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @ServiceActivator(inputChannel = "infraMqttInputChannel")
    public void handle(Message<?> message) {
        Object topic = message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC);
        Object qos = message.getHeaders().get(MqttHeaders.RECEIVED_QOS);
        Object payload = message.getPayload();
        eventPublisher.publishEvent(new MqttMessageReceivedEvent(
                topic == null ? null : String.valueOf(topic),
                qos instanceof Number number ? number.intValue() : 0,
                payload == null ? null : String.valueOf(payload),
                LocalDateTime.now()
        ));
    }
}
