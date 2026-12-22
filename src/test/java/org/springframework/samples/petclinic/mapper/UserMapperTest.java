package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.dto.RoleDto;
import org.springframework.samples.petclinic.rest.dto.UserDto;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserMapperTest {

    private UserMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(UserMapper.class);
    }

    @Test
    void shouldMapUserRoleAndDtos() {
        Role role = new Role();
        role.setName("OWNER_ADMIN");

        RoleDto roleDto = mapper.toRoleDto(role);
        assertNotNull(roleDto);

        Role fromRoleDto = mapper.toRole(roleDto);
        assertNotNull(fromRoleDto);
        assertNull(fromRoleDto.getId());

        Collection<RoleDto> roleDtos = mapper.toRoleDtos(List.of(role));
        assertEquals(1, roleDtos.size());

        Collection<Role> roles = mapper.toRoles(List.of(roleDto));
        assertEquals(1, roles.size());

        User user = new User();
        user.setUsername("admin");
        UserDto userDto = mapper.toUserDto(user);
        assertNotNull(userDto);
        assertNotNull(mapper.toUser(userDto));
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toRoleDto(null));
        assertNull(mapper.toRole(null));
        assertNull(mapper.toUserDto(null));
        assertNull(mapper.toUser(null));
        assertNull(mapper.toRoleDtos(null));
        assertNull(mapper.toRoles(null));
    }
}
