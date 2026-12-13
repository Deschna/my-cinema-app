package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CsrfTokenResponseDto(
        @Schema(example = "X-CSRF-TOKEN") String headerName,
        @Schema(example = "_csrf") String parameterName,
        @Schema(example = "example-csrf-token") String token) {
}
