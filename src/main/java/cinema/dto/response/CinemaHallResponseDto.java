package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public class CinemaHallResponseDto {
    @Schema(example = "1")
    private Long id;
    @Schema(example = "48")
    private int capacity;
    @Schema(nullable = true, example = "Main hall")
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
