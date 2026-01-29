package hr.fer.thesis_project.service;

import hr.fer.thesis_project.dto.CommandDTO;

public interface CommandService {

    void executeCommand(CommandDTO command);

}
