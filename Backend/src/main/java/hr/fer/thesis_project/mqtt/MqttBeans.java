package hr.fer.thesis_project.mqtt;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.Router;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.integration.router.AbstractMessageRouter;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

import hr.fer.thesis_project.dto.SocketDTO;
import hr.fer.thesis_project.service.SocketService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Collection;
import java.util.List;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;


@Configuration
@EnableIntegration
public class MqttBeans {
    
    private final SocketService socketService;
    public MqttBeans(SocketService socketService) {
        this.socketService = socketService;
    }

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();

        options.setServerURIs(new String[] {"tcp://localhost:1883"});
        options.setUserName("admin");
        options.setPassword("diplomskiprojekt".toCharArray());
        options.setCleanSession(true);

        factory.setConnectionOptions(options);

        return factory;
    }

    @Bean(name = "mqttInputChannel")
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean(name = "mqttStatusChannel")
    public MessageChannel mqttStatusChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageProducer inbound() {
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
            "serverIn",
            mqttClientFactory(), 
            "sockets/+/status/response");
        
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(1);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    @Bean
    @Router (inputChannel = "mqttInputChannel")
    public AbstractMessageRouter mqttRouter(MessageChannel mqttStatusChannel) {
        return new AbstractMessageRouter() {
            @Override
            protected Collection<MessageChannel> determineTargetChannels(Message<?> message) {
                String topic = message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC).toString();
                //System.out.println("Received message on topic: " + topic);
                
                if (topic.contains("status/response")){
                    //System.out.println("Routing to mqttStatusChannel");
                    return List.of(mqttStatusChannel);
                }
                return List.of();
            }
        };
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttStatusChannel")
    public MessageHandler statusHandler() {
        return message -> {
            String payload = message.getPayload().toString();
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                SocketDTO socket = objectMapper.readValue(payload, SocketDTO.class);
                socketService.updateSocket(socket);
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }

    @Bean(name = "mqttOutboundChannel")
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler mqttOutbound(){
        MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler("serverOut", mqttClientFactory());

        messageHandler.setAsync(true);
        messageHandler.setDefaultTopic("sockets/server/out");
        messageHandler.setDefaultRetained(false);
        return messageHandler;
    }
    
}
