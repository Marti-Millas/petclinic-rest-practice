package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.mapper.UserMapper;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.dto.UserDto;
import org.springframework.samples.petclinic.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRestControllerUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    private UserRestController controller;

    @BeforeEach
    void setUp() {
        controller = new UserRestController(userService, userMapper);
    }

    @Test
    void addUserShouldReturnCreated() {
        UserDto input = new UserDto();
        User user = new User();
        UserDto output = new UserDto();

        when(userMapper.toUser(input)).thenReturn(user);
        when(userMapper.toUserDto(user)).thenReturn(output);

        ResponseEntity<UserDto> response = controller.addUser(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(output, response.getBody());
        verify(userService).saveUser(user);
    }
}
