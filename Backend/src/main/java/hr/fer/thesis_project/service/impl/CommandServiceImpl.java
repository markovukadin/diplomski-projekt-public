package hr.fer.thesis_project.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import hr.fer.thesis_project.dto.CommandDTO;
import hr.fer.thesis_project.mqtt.MqttGateway;
import hr.fer.thesis_project.service.CommandService;

@Service
public class CommandServiceImpl implements CommandService {

    @Autowired
    private MqttGateway mqttGateway;

    @Autowired
    private SocketServiceImpl socketService;

    @Override
    public void executeCommand(CommandDTO command) {
        String topic = "sockets/" + command.getSocketId() + "/command";
        
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            String payload = objectMapper.writeValueAsString(command);

            mqttGateway.sendToMqtt(payload, topic);

            if (command.getCommandType().equals("TURN")) {
                boolean newState = command.getCommandValue().equals("ON");
                socketService.updateSocketState(command.getSocketId(), newState);
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing command to JSON", e);
        }
    }

}
