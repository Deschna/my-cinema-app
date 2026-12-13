package cinema.service.impl;

import cinema.dao.CinemaHallDao;
import cinema.exception.ResourceNotFoundException;
import cinema.model.CinemaHall;
import cinema.service.CinemaHallService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CinemaHallServiceImpl implements CinemaHallService {
    private final CinemaHallDao cinemaHallDao;

    public CinemaHallServiceImpl(CinemaHallDao cinemaHallDao) {
        this.cinemaHallDao = cinemaHallDao;
    }

    @Override
    @Transactional
    public CinemaHall add(CinemaHall cinemaHall) {
        return cinemaHallDao.add(cinemaHall);
    }

    @Override
    @Transactional(readOnly = true)
    public CinemaHall get(Long id) {
        return cinemaHallDao.get(id).orElseThrow(
                () -> new ResourceNotFoundException("Cinema hall not found by ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CinemaHall> getAll() {
        return cinemaHallDao.getAll();
    }
}
