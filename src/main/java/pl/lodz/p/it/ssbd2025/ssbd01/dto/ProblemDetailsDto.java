package pl.lodz.p.it.ssbd2025.ssbd01.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ToString
public class ProblemDetailsDto {
    String type;
    String title;
    String detail;
    String exception;
    int status;
    String instance;
    String message;

}
