package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record TicketResponseDto(
        Long ticketId,
        Long movieSessionId,
        Long movieId,
        String movieTitle,
        Long cinemaHallId,
        @Schema(implementation = String.class, example = "2030-01-15T19:30:00")
        LocalDateTime showTime) {
}
