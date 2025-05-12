package pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.LoginAttemptDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.LoginAttempt;

import java.util.List;

@Mapper
public interface LoginAttemptMapper {

    LoginAttemptMapper INSTANCE = Mappers.getMapper(LoginAttemptMapper.class);

    LoginAttemptDTO mapToDTO(LoginAttempt loginAttempt);

    List<LoginAttemptDTO> mapToDTO(List<LoginAttempt> loginAttempts);
}
