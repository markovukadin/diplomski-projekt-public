package hr.fer.thesis_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SocketDTO {

    private String socketId;
    private boolean state;
    private double power;
    private double voltage;
    private double current;
    private double energy;

}
