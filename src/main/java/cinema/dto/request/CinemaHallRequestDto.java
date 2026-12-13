package cinema.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class CinemaHallRequestDto {
    @NotNull
    @Min(10)
    @Schema(example = "48")
    private Integer capacity;
    @Size(max = 200)
    @Schema(nullable = true, example = "Main hall")
    private String description;

    public Integer getCapacity() {
        return capacity;
    }

    public String getDescription() {
        return description;
    }
}
