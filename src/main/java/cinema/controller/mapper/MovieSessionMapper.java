package cinema.controller.mapper;

import cinema.dto.response.MovieSessionResponseDto;
import cinema.model.MovieSession;
import org.springframework.stereotype.Component;

@Component
public class MovieSessionMapper
        implements ResponseDtoMapper<MovieSessionResponseDto, MovieSession> {
    @Override
    public MovieSessionResponseDto mapToDto(MovieSession movieSession) {
        MovieSessionResponseDto responseDto = new MovieSessionResponseDto();
        responseDto.setMovieSessionId(movieSession.getId());
        responseDto.setCinemaHallId(movieSession.getCinemaHall().getId());
        responseDto.setMovieId(movieSession.getMovie().getId());
        responseDto.setMovieTitle(movieSession.getMovie().getTitle());
        responseDto.setShowTime(movieSession.getShowTime());
        return responseDto;
    }
}
