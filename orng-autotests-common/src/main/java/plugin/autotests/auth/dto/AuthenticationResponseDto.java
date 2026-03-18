package plugin.autotests.auth.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthenticationResponseDto {

    private String accessToken;

    private String refreshToken;

}
