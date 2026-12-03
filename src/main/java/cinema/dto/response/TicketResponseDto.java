package cinema.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public record TicketResponseDto(
        Long ticketId,
        Long movieSessionId,
        Long movieId,
        String movieTitle,
        Long cinemaHallId,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime showTime) {
}
