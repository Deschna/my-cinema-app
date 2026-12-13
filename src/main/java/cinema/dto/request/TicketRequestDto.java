package cinema.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class TicketRequestDto {
    @NotNull
    @Positive
    @Schema(minimum = "1", example = "1")
    private Long movieSessionId;

    public Long getMovieSessionId() {
        return movieSessionId;
    }
}
