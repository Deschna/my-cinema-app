package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public class MovieResponseDto {
    @Schema(example = "1")
    private Long id;
    @Schema(example = "Interstellar")
    private String title;
    @Schema(nullable = true, example = "A crew travels beyond Earth in search of a new home.")
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
