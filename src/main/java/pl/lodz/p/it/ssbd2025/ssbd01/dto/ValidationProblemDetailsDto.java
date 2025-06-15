package pl.lodz.p.it.ssbd2025.ssbd01.dto;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ToString
public class ValidationProblemDetailsDto {
    String type;
    String title;
    String detail;
    int status;
    String instance;
    List<InvalidParam> invalidParams;
}
