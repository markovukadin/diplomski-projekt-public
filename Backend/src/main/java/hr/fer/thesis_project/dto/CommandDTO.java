package hr.fer.thesis_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommandDTO {

    private String socketId;
    private String commandType;
    private String commandValue;

}
