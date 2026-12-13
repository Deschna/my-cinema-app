package cinema.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import javax.validation.constraints.Future;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class MovieSessionRequestDto {
    @NotNull
    @Positive
    @Schema(minimum = "1", example = "1")
    private Long movieId;
    @NotNull
    @Positive
    @Schema(minimum = "1", example = "1")
    private Long cinemaHallId;
    // Use a plain string schema so Swagger keeps the example without a time zone.
    @NotNull
    @Future
    @Schema(implementation = String.class,
            description = "Future local date and time",
            example = "2030-01-15T19:30:00")
    private LocalDateTime showTime;

    public Long getMovieId() {
        return movieId;
    }

    public Long getCinemaHallId() {
        return cinemaHallId;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }
}
