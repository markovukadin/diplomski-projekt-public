package hr.fer.thesis_project.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import hr.fer.thesis_project.dto.SocketDTO;
import hr.fer.thesis_project.service.SocketService;
import lombok.AllArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@AllArgsConstructor
@RestController
@RequestMapping("/api/sockets")
public class SocketController {

    private SocketService socketService;

    @GetMapping("/{socketId}")
    public ResponseEntity<SocketDTO> getSocket(@PathVariable ("socketId") String socketId) {
        SocketDTO socket = socketService.getSocketById(socketId);
        return ResponseEntity.ok(socket);
    }
    

}
