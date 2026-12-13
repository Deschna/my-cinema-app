package cinema.controller;

import cinema.controller.mapper.ResponseDtoMapper;
import cinema.dto.request.MovieSessionRequestDto;
import cinema.dto.response.MovieSessionResponseDto;
import cinema.model.MovieSession;
import cinema.service.MovieSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Movie sessions")
@RequestMapping(value = "/movie-sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class MovieSessionController {
    private final MovieSessionService movieSessionService;
    private final ResponseDtoMapper<MovieSessionResponseDto, MovieSession>
            movieSessionResponseDtoMapper;

    public MovieSessionController(MovieSessionService movieSessionService,
            ResponseDtoMapper<MovieSessionResponseDto, MovieSession>
                                      movieSessionResponseDtoMapper) {
        this.movieSessionService = movieSessionService;
        this.movieSessionResponseDtoMapper = movieSessionResponseDtoMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "(ADMIN) Schedule a movie session")
    public MovieSessionResponseDto add(@RequestBody @Valid MovieSessionRequestDto requestDto) {
        MovieSession movieSession = movieSessionService.create(
                requestDto.getMovieId(), requestDto.getCinemaHallId(), requestDto.getShowTime());
        return movieSessionResponseDtoMapper.mapToDto(movieSession);
    }

    @GetMapping
    @Operation(summary = "(ADMIN) List all movie sessions")
    public List<MovieSessionResponseDto> getAll() {
        return movieSessionService.getAll().stream()
                .map(movieSessionResponseDtoMapper::mapToDto)
                .toList();
    }

    @GetMapping("/available")
    @Operation(summary = "(USER / ADMIN) Find available sessions by movie and date")
    public List<MovieSessionResponseDto> findAvailableSessions(
            @RequestParam @Positive
            @Parameter(example = "1", schema = @Schema(minimum = "1")) Long movieId,
            @RequestParam(required = false)
            @Parameter(description = "Defaults to today.",
                    example = "2030-01-15", schema = @Schema(type = "string", format = "date"))
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return movieSessionService.findAvailableSessions(movieId, date)
                .stream()
                .map(movieSessionResponseDtoMapper::mapToDto)
                .toList();
    }

    @PutMapping("/{id}")
    @Operation(summary = "(ADMIN) Update a movie session")
    public MovieSessionResponseDto update(
            @PathVariable @Positive
            @Parameter(example = "1", schema = @Schema(minimum = "1")) Long id,
            @RequestBody @Valid MovieSessionRequestDto requestDto) {
        MovieSession movieSession = movieSessionService.update(id, requestDto.getMovieId(),
                requestDto.getCinemaHallId(), requestDto.getShowTime());
        return movieSessionResponseDtoMapper.mapToDto(movieSession);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "(ADMIN) Delete a movie session")
    public void delete(
            @PathVariable @Positive
            @Parameter(example = "1", schema = @Schema(minimum = "1")) Long id) {
        movieSessionService.delete(id);
    }
}
