package cinema.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public class ShoppingCartResponseDto {
    @Schema(example = "1")
    private Long id;
    private List<TicketResponseDto> tickets;

    public List<TicketResponseDto> getTickets() {
        return tickets;
    }

    public void setTickets(List<TicketResponseDto> tickets) {
        this.tickets = tickets;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
