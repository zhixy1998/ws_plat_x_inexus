package com.persee.workstation.infra.mq;

public interface MessagePublisher {

    void publish(String topic, int qos, String payload);

    default void publish(String topic, String payload) {
        publish(topic, 1, payload);
    }
}
