package dev.folomkin.springboottest.model.mapper;

import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {
    Order toEntity(OrderRequestDto orderRequestDto);

//    OrderRequestDto toOrderRequestDto(Order order);

//    Order toEntity(OrderResponseDto orderResponseDto);

    OrderResponseDto toOrderResponseDto(Order order);
}