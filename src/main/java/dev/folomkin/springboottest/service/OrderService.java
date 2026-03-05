package dev.folomkin.springboottest.service;


import dev.folomkin.springboottest.exception.OrderNotFoundException;
import dev.folomkin.springboottest.exception.UserAlreadyExistsException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.mapper.OrderMapper;
import dev.folomkin.springboottest.model.repository.OrderRepository;
import dev.folomkin.springboottest.model.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.proxy.EntityNotFoundDelegate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public OrderResponseDto create(OrderRequestDto dto) {
        User user = userRepository.findById(dto.userId()).orElseThrow(
                () -> new UserNotFoundException("Пользователь с таким id не найден")
        );
        Order order = OrderMapper.toEntity(dto, user);
        return OrderMapper.toOrderResponseDto(orderRepository.save(order));
    }

    public List<OrderResponseDto> getAllOrders(){
        return OrderMapper.orderResponseDtos(orderRepository.findAll());
    }

    public OrderResponseDto getOrderById(Long id){

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));

        return OrderMapper.toOrderResponseDto(order);

    }

    public void deleteOrder(Long id){
        if(!orderRepository.existsById(id)){
            throw new EntityNotFoundException("Order not found");
        }
        orderRepository.deleteById(id);
    }
}
