package cinema.controller.mapper;

import cinema.dto.response.TicketResponseDto;
import cinema.model.MovieSession;
import cinema.model.Ticket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper implements ResponseDtoMapper<TicketResponseDto, Ticket> {
    @Override
    public TicketResponseDto mapToDto(Ticket ticket) {
        MovieSession session = ticket.getMovieSession();
        return new TicketResponseDto(
                ticket.getId(),
                session.getId(),
                session.getMovie().getId(),
                session.getMovie().getTitle(),
                session.getCinemaHall().getId(),
                session.getShowTime()
        );
    }
}
