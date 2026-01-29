package hr.fer.thesis_project.service;

import hr.fer.thesis_project.dto.SocketDTO;

public interface SocketService {
    
    SocketDTO getSocketById(String socketId);
    void updateSocket(SocketDTO updatedSocket);
    SocketDTO getSocketFromEsp(String socketId);
    void updateSocketState(String socketId, boolean state);
}
