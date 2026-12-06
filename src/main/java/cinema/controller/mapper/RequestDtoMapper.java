package cinema.controller.mapper;

public interface RequestDtoMapper<D, T> {
    T mapToModel(D dto);
}
