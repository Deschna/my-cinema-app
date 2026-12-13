package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record TicketResponseDto(
        @Schema(example = "1") Long id,
        @Schema(example = "1") Long movieSessionId,
        @Schema(example = "1") Long movieId,
        @Schema(example = "Interstellar") String movieTitle,
        @Schema(example = "1") Long cinemaHallId,
        @Schema(implementation = String.class, example = "2030-01-15T19:30:00")
        LocalDateTime showTime) {
}
