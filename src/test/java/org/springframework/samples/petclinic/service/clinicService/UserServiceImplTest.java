package org.springframework.samples.petclinic.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.repository.UserRepository;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;

    @InjectMocks private UserServiceImpl userService;

    @Test
    void shouldSaveUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("secret");
        user.setEnabled(true);
        user.addRole("ROLE_ADMIN");

        userService.saveUser(user);

        verify(userRepository).save(user);
    }
}
