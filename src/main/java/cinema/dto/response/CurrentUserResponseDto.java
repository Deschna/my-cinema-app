package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record CurrentUserResponseDto(
        @Schema(format = "email", example = "viewer@example.com") String email,
        @ArraySchema(schema = @Schema(example = "ROLE_USER")) List<String> roles) {
    public CurrentUserResponseDto(String email, List<String> roles) {
        this.email = email;
        this.roles = List.copyOf(roles);
    }
}
