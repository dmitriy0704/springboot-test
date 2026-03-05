package dev.folomkin.springboottest.model.mapper;

import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;
import org.aspectj.weaver.ast.Or;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

public class OrderMapper {
    public static Order toEntity(OrderRequestDto orderRequestDto, User user) {
        return new Order(
                user,
                orderRequestDto.bookTitle(),
                orderRequestDto.totalAmount()
        );
    }

    public static OrderResponseDto toOrderResponseDto(Order order) {
        return new OrderResponseDto(
                order.getId(),
                order.getUser().getId(),
                order.getBookTitle(),
                order.getOrderDate(),
                order.getTotalAmount()
        );
    }


    public static List<OrderResponseDto> orderResponseDtos(List<Order> orders) {
        return orders.stream().map(
                OrderMapper::toOrderResponseDto
        ).toList();
    }
}