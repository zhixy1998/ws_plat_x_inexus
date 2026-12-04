package com.persee.workstation.infra.mq;

public class MqttMessagePublisher implements MessagePublisher {

    private final MqttGateway gateway;

    public MqttMessagePublisher(MqttGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void publish(String topic, int qos, String payload) {
        gateway.sendToMqtt(topic, qos, payload);
    }

    @Override
    public void publish(String topic, String payload) {
        gateway.sendToMqtt(topic, payload);
    }
}
