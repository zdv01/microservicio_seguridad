package com.uc.ms_security.service;

import com.uc.ms_security.dto.user.CreateUserDTO;
import com.uc.ms_security.dto.user.UserResponseDTO;
import com.uc.ms_security.entity.Role;
import com.uc.ms_security.entity.User;
import com.uc.ms_security.mapper.UserMapper;
import com.uc.ms_security.repository.RoleRepository;
import com.uc.ms_security.repository.UserRepository;
import com.uc.ms_security.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void assignsInitialRoleWhenCreatingANewUser() {
        CreateUserDTO dto = new CreateUserDTO();
        dto.setName("Hincha nuevo");
        dto.setEmail("hincha@example.test");
        dto.setPassword("Password1!");

        User user = new User();
        user.setId(42L);
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        Role role = new Role();
        role.setId(7L);
        role.setName("USUARIO INICIAL");

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encoded");
        when(userMapper.toEntity(dto, "encoded")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(roleRepository.findByNameIgnoreCase("USUARIO INICIAL"))
                .thenReturn(Optional.of(role));
        when(userMapper.toResponseDTO(user))
                .thenReturn(new UserResponseDTO(42L, dto.getName(), dto.getEmail()));

        UserResponseDTO response = userService.create(dto);

        assertEquals(42L, response.getId());
        verify(userRoleRepository).insertAssignment(42L, 7L);
    }
}
