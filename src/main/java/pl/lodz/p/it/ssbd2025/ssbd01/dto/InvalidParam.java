package pl.lodz.p.it.ssbd2025.ssbd01.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
public class InvalidParam {

    private String name;
    private String reason;
}
