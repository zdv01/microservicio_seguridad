package com.uc.ms_security.service;

import com.uc.ms_security.dto.role.CreateRoleDTO;
import com.uc.ms_security.dto.role.RoleResponseDTO;
import com.uc.ms_security.dto.role.UpdateRoleDTO;
import com.uc.ms_security.entity.Permission;
import com.uc.ms_security.entity.Role;
import com.uc.ms_security.entity.User;
import com.uc.ms_security.exception.ApplicationException;
import com.uc.ms_security.exception.ErrorCase;
import com.uc.ms_security.mapper.RoleMapper;
import com.uc.ms_security.repository.PermissionRepository;
import com.uc.ms_security.repository.RoleRepository;
import com.uc.ms_security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final RoleMapper roleMapper;

    public RoleResponseDTO create(CreateRoleDTO dto) {
        if (roleRepository.existsByName(dto.getName())) {
            throw new ApplicationException(
                    ErrorCase.ALREADY_EXISTS,
                    "Ya existe un rol con este nombre"
            );
        }

        Set<User> users = resolveUsers(dto.getUserIds());
        Set<Permission> permissions = resolvePermissions(dto.getPermissionIds());
        Role role = roleMapper.toEntity(dto);
        role.setPermissions(permissions);
        Role savedRole = roleRepository.save(role);

        for (User user : users) {
            user.getRoles().add(savedRole);
        }
        userRepository.saveAll(users);
        savedRole.setUsers(users);

        return roleMapper.toResponseDTO(savedRole);
    }

    @Transactional(readOnly = true)
    public List<RoleResponseDTO> findAll() {
        return roleMapper.toResponseDTOList(roleRepository.findAll());
    }

    @Transactional(readOnly = true)
    public RoleResponseDTO findById(Long id) {
        return roleMapper.toResponseDTO(findRole(id));
    }

    public RoleResponseDTO update(Long id, UpdateRoleDTO dto) {
        Role role = findRole(id);
        if (roleRepository.existsByNameAndIdNot(dto.getName(), id)) {
            throw new ApplicationException(
                    ErrorCase.ALREADY_EXISTS,
                    "El nombre pertenece a otro rol"
            );
        }

        roleMapper.updateEntity(dto, role);
        if (dto.getPermissionIds() != null) {
            role.setPermissions(resolvePermissions(dto.getPermissionIds()));
        }
        if (dto.getUserIds() != null) {
            Set<User> previousUsers = new LinkedHashSet<>(role.getUsers());
            Set<User> requestedUsers = resolveUsers(dto.getUserIds());
            Set<User> affectedUsers = new LinkedHashSet<>(previousUsers);
            affectedUsers.addAll(requestedUsers);

            for (User user : affectedUsers) {
                user.getRoles().remove(role);
            }
            for (User user : requestedUsers) {
                user.getRoles().add(role);
            }
            userRepository.saveAll(affectedUsers);
            role.setUsers(requestedUsers);
        }

        return roleMapper.toResponseDTO(roleRepository.save(role));
    }

    public void delete(Long id) {
        Role role = findRole(id);
        Set<User> users = new LinkedHashSet<>(role.getUsers());
        for (User user : users) {
            user.getRoles().remove(role);
        }
        userRepository.saveAll(users);
        roleRepository.delete(role);
    }

    private Role findRole(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCase.NOT_FOUND,
                        "Rol no encontrado con id: " + id
                ));
    }

    private Set<User> resolveUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new LinkedHashSet<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(userIds);
        Set<User> users = new LinkedHashSet<>(userRepository.findAllById(uniqueIds));
        if (users.size() != uniqueIds.size()) {
            throw new ApplicationException(
                    ErrorCase.NOT_FOUND,
                    "Uno o más usuarios no existen"
            );
        }
        return users;
    }

    private Set<Permission> resolvePermissions(List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new LinkedHashSet<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(permissionIds);
        Set<Permission> permissions =
                new LinkedHashSet<>(permissionRepository.findAllById(uniqueIds));
        if (permissions.size() != uniqueIds.size()) {
            throw new ApplicationException(
                    ErrorCase.NOT_FOUND,
                    "Uno o más permisos no existen"
            );
        }
        return permissions;
    }
}
