package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.model.mapper.UserMapper;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.*;

public class UserServiceTest {

//    private final UserRepository userRepository = mock(UserRepository.class);
//    private final UserMapper mapper = mock(UserMapper.class);
//    private final UserService userService = new UserService(userRepository, mapper);

    @MockitoBean
    private UserRepository userRepository;

    // @MockitoBean
    // private UserMapper userMapper;   ← закомментировано, будем маппить вручную

    @InjectMocks
    private UserService userService;

    @Test
    public void createUserTest() {

    }
}
