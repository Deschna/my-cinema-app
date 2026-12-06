package cinema.controller.mapper;

public interface ResponseDtoMapper<D, T> {
    D mapToDto(T t);
}
