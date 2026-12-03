package cinema.service.impl;

import cinema.dao.MovieDao;
import cinema.exception.ResourceNotFoundException;
import cinema.model.Movie;
import cinema.service.MovieService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieServiceImpl implements MovieService {
    private final MovieDao movieDao;

    public MovieServiceImpl(MovieDao movieDao) {
        this.movieDao = movieDao;
    }

    @Override
    @Transactional
    public Movie add(Movie movie) {
        return movieDao.add(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public Movie get(Long id) {
        return movieDao.get(id).orElseThrow(
                () -> new ResourceNotFoundException("Movie not found by id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movie> getAll() {
        return movieDao.getAll();
    }
}
