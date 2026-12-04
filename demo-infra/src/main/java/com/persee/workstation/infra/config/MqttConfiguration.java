package com.persee.workstation.infra.config;

import com.persee.workstation.infra.mq.MqttGateway;
import com.persee.workstation.infra.mq.MqttInboundHandler;
import com.persee.workstation.infra.mq.MqttMessagePublisher;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.UUID;

@Configuration
@EnableIntegration
@IntegrationComponentScan(basePackages = "com.persee.workstation.infra.mq")
@ConditionalOnProperty(prefix = "infra.mqtt", name = "enabled", havingValue = "true")
public class MqttConfiguration {

    @Bean
    public MqttPahoClientFactory infraMqttClientFactory(MqttProperties properties) {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{properties.getBrokerUrl()});
        options.setAutomaticReconnect(true);
        options.setCleanSession(false);
        options.setKeepAliveInterval(properties.getKeepAliveInterval());
        options.setConnectionTimeout(properties.getConnectionTimeout());
        if (StringUtils.hasText(properties.getUsername())) {
            options.setUserName(properties.getUsername());
            options.setPassword(properties.getPassword().toCharArray());
        }
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel infraMqttOutboundChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "infraMqttOutboundChannel")
    public MessageHandler infraMqttOutbound(MqttProperties properties, MqttPahoClientFactory factory) {
        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(
                uniqueClientId(properties.getClientId(), "out"), factory);
        handler.setAsync(true);
        handler.setAsyncEvents(true);
        handler.setDefaultQos(properties.getDefaultQos());
        handler.setDefaultTopic(properties.getDefaultTopic());
        handler.setDefaultRetained(false);
        return handler;
    }

    @Bean
    public MessageChannel infraMqttInputChannel() {
        return new org.springframework.integration.channel.DirectChannel();
    }

    @Bean
    public MessageProducer infraMqttInbound(MqttProperties properties, MqttPahoClientFactory factory,
                                            MessageChannel infraMqttInputChannel) {
        String[] topics = Arrays.stream(properties.getSubscribeTopics().split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toArray(String[]::new);
        if (topics.length == 0) {
            topics = new String[]{properties.getDefaultTopic()};
        }
        int[] qos = new int[topics.length];
        Arrays.fill(qos, properties.getDefaultQos());

        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                properties.getBrokerUrl(),
                uniqueClientId(properties.getClientId(), "in"),
                factory,
                topics);
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(qos);
        adapter.setOutputChannel(infraMqttInputChannel);
        return adapter;
    }

    @Bean
    public MqttMessagePublisher infraMqttMessagePublisher(MqttGateway gateway) {
        return new MqttMessagePublisher(gateway);
    }

    @Bean
    public MqttInboundHandler infraMqttInboundHandler(ApplicationEventPublisher eventPublisher) {
        return new MqttInboundHandler(eventPublisher);
    }

    private String uniqueClientId(String base, String suffix) {
        return base + "-" + suffix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
