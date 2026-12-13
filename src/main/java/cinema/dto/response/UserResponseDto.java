package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public class UserResponseDto {
    @Schema(example = "1")
    private Long id;
    @Schema(format = "email", example = "viewer@example.com")
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
