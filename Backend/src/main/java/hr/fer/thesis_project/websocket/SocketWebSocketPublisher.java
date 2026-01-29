package hr.fer.thesis_project.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import hr.fer.thesis_project.dto.SocketDTO;

@Service
public class SocketWebSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public SocketWebSocketPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendSocketUpdate(SocketDTO socket) {
        messagingTemplate.convertAndSend(
            "/topic/sockets/" + socket.getSocketId(),
            socket
        );
    }
}
