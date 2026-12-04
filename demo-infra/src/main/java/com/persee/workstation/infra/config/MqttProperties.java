package com.persee.workstation.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "infra.mqtt")
public class MqttProperties {

    /** 默认关闭，避免依赖 demo-infra 的服务因为没有 broker 而启动失败 */
    private boolean enabled = false;
    private String brokerUrl = "tcp://127.0.0.1:1883";
    private String clientId = "demo-infra";
    private String username = "";
    private String password = "";
    private int defaultQos = 1;
    private String defaultTopic = "instrument/notify";
    /** 逗号分隔 */
    private String subscribeTopics = "";
    private int connectionTimeout = 30;
    private int keepAliveInterval = 60;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBrokerUrl() {
        return brokerUrl;
    }

    public void setBrokerUrl(String brokerUrl) {
        this.brokerUrl = brokerUrl;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getDefaultQos() {
        return defaultQos;
    }

    public void setDefaultQos(int defaultQos) {
        this.defaultQos = defaultQos;
    }

    public String getDefaultTopic() {
        return defaultTopic;
    }

    public void setDefaultTopic(String defaultTopic) {
        this.defaultTopic = defaultTopic;
    }

    public String getSubscribeTopics() {
        return subscribeTopics;
    }

    public void setSubscribeTopics(String subscribeTopics) {
        this.subscribeTopics = subscribeTopics;
    }

    public int getConnectionTimeout() {
        return connectionTimeout;
    }

    public void setConnectionTimeout(int connectionTimeout) {
        this.connectionTimeout = connectionTimeout;
    }

    public int getKeepAliveInterval() {
        return keepAliveInterval;
    }

    public void setKeepAliveInterval(int keepAliveInterval) {
        this.keepAliveInterval = keepAliveInterval;
    }
}
