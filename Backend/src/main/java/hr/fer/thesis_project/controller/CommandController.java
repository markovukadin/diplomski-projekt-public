package hr.fer.thesis_project.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import hr.fer.thesis_project.dto.CommandDTO;
import hr.fer.thesis_project.service.CommandService;
import lombok.AllArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@AllArgsConstructor
@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private CommandService commandService;
    
    @PostMapping("/execute")
    public ResponseEntity<String> executeCommand(@RequestBody CommandDTO command) {
        commandService.executeCommand(command);
        return ResponseEntity.ok("Command executed successfully");
    }
    
}
