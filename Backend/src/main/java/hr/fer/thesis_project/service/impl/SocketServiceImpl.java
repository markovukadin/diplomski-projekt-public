package hr.fer.thesis_project.service.impl;

import org.springframework.stereotype.Service;

import hr.fer.thesis_project.dto.SocketDTO;
import hr.fer.thesis_project.service.SocketService;
import hr.fer.thesis_project.websocket.SocketWebSocketPublisher;

@Service
public class SocketServiceImpl implements SocketService {

    private static final String DEFAULT_SOCKET_ID = "socket-001";   // U buducnosti omoguciti vise socket-a
    private SocketDTO socket = new SocketDTO(DEFAULT_SOCKET_ID, false, 0.0, 0.0, 0.0, 0.0);

    private final SocketWebSocketPublisher wsPublisher;
    public SocketServiceImpl(SocketWebSocketPublisher wsPublisher) {
        this.wsPublisher = wsPublisher;
    }

    @Override
    public SocketDTO getSocketById(String socketId) {
        return socket;
    }

    @Override
    public SocketDTO getSocketFromEsp(String socketId) {
        //String topic = "sockets/" + socketId + "/status";
        return socket;
    }

    @Override
    public void updateSocket(SocketDTO updatedSocket) {
        socket = updatedSocket;
        wsPublisher.sendSocketUpdate(socket);
    }

    @Override
    public void updateSocketState(String socketId, boolean state) {
        socket.setState(state);
    }
}
