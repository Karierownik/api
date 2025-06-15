package pl.lodz.p.it.ssbd2025.ssbd01.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class InvalidParam {

    private String name;
    private String reason;
}
