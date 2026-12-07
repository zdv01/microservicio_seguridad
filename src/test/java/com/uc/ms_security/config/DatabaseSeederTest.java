package com.uc.ms_security.config;

import com.uc.ms_security.entity.Permission;
import com.uc.ms_security.entity.Role;
import com.uc.ms_security.entity.User;
import com.uc.ms_security.repository.PermissionRepository;
import com.uc.ms_security.repository.RolePermissionRepository;
import com.uc.ms_security.repository.RoleRepository;
import com.uc.ms_security.repository.UserRepository;
import com.uc.ms_security.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PermissionRepository permissionRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final Map<String, Role> roles = new HashMap<>();
    private final Map<String, Permission> permissions = new HashMap<>();
    private final Set<String> roleAssignments = new HashSet<>();
    private final Set<String> userAssignments = new HashSet<>();

    @BeforeEach
    void configureRepositories() {
        AtomicLong nextRoleId = new AtomicLong();
        when(roleRepository.findByNameIgnoreCase(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(
                        roles.get(invocation.getArgument(0, String.class))
                ));
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            role.setId(nextRoleId.incrementAndGet());
            roles.put(role.getName(), role);
            return role;
        });

        AtomicLong nextPermissionId = new AtomicLong();
        when(permissionRepository.findFirstByUrlAndMethodOrderByIdAsc(
                anyString(),
                anyString()
        )).thenAnswer(invocation -> Optional.ofNullable(
                permissions.get(permissionKey(
                        invocation.getArgument(0, String.class),
                        invocation.getArgument(1, String.class)
                ))
        ));
        when(permissionRepository.save(any(Permission.class))).thenAnswer(invocation -> {
            Permission permission = invocation.getArgument(0);
            permission.setId(nextPermissionId.incrementAndGet());
            permissions.put(permissionKey(permission.getUrl(), permission.getMethod()), permission);
            return permission;
        });

        User admin = new User();
        admin.setId(10L);
        when(userRepository.findByEmail("admin@uc.edu.co")).thenReturn(Optional.of(admin));

        when(rolePermissionRepository.countByRoleIdAndPermissionId(anyLong(), anyLong()))
                .thenAnswer(invocation -> roleAssignments.contains(
                        assignmentKey(
                                invocation.getArgument(0, Long.class),
                                invocation.getArgument(1, Long.class)
                        )
                ) ? 1L : 0L);
        doAnswer(invocation -> {
            roleAssignments.add(assignmentKey(
                    invocation.getArgument(0, Long.class),
                    invocation.getArgument(1, Long.class)
            ));
            return null;
        }).when(rolePermissionRepository).insertAssignment(anyLong(), anyLong());

        when(userRoleRepository.countByUserIdAndRoleId(anyLong(), anyLong()))
                .thenAnswer(invocation -> userAssignments.contains(
                        assignmentKey(
                                invocation.getArgument(0, Long.class),
                                invocation.getArgument(1, Long.class)
                        )
                ) ? 1L : 0L);
        doAnswer(invocation -> {
            userAssignments.add(assignmentKey(
                    invocation.getArgument(0, Long.class),
                    invocation.getArgument(1, Long.class)
            ));
            return null;
        }).when(userRoleRepository).insertAssignment(anyLong(), anyLong());
    }

    @Test
    void seedsFollowPermissionsForInitialAndSportsAdministratorRolesIdempotently()
            throws Exception {
        DatabaseSeeder seeder = new DatabaseSeeder(
                userRepository,
                roleRepository,
                permissionRepository,
                userRoleRepository,
                rolePermissionRepository,
                passwordEncoder
        );
        CommandLineRunner runner = seeder.seedDatabase();

        runner.run();
        int assignmentsAfterFirstRun = roleAssignments.size();
        runner.run();
        assertEquals(assignmentsAfterFirstRun, roleAssignments.size());

        long systemAdminId = roles.get("ADMIN").getId();
        long sportsAdminId = roles.get("ADMINISTRADOR DEPORTIVO").getId();
        long initialUserId = roles.get("USUARIO INICIAL").getId();
        assertRoleHasPermission(
                systemAdminId,
                "GET",
                "/api/partidos/en-juego"
        );
        assertRoleHasPermission(
                systemAdminId,
                "GET",
                "/api/partidos/{id}/pizarra"
        );
        assertRoleHasPermission(
                systemAdminId,
                "GET",
                "/api/partidos/{id}/posiciones"
        );
        assertRoleHasPermission(
                systemAdminId,
                "PUT",
                "/api/partidos/{id}/pelota"
        );
        assertRoleHasPermission(
                sportsAdminId,
                "GET",
                "/api/partidos/en-juego"
        );
        assertRoleHasPermission(
                sportsAdminId,
                "GET",
                "/api/partidos/{id}/pizarra"
        );
        assertRoleHasPermission(
                sportsAdminId,
                "GET",
                "/api/partidos/{id}/posiciones"
        );
        assertRoleHasPermission(
                sportsAdminId,
                "PUT",
                "/api/partidos/{id}/pelota"
        );
        assertRoleHasPermission(
                initialUserId,
                "GET",
                "/api/partidos/en-juego"
        );
        assertRoleHasPermission(
                initialUserId,
                "GET",
                "/api/partidos/{id}/pizarra"
        );
        assertRoleDoesNotHavePermission(
                initialUserId,
                "GET",
                "/api/partidos/{id}/posiciones"
        );
        assertRoleDoesNotHavePermission(
                initialUserId,
                "PUT",
                "/api/partidos/{id}/pelota"
        );
    }

    private void assertRoleHasPermission(long roleId, String method, String url) {
        Permission permission = permissions.get(permissionKey(url, method));
        assertTrue(permission != null, method + " " + url + " was not seeded");
        assertTrue(
                roleAssignments.contains(assignmentKey(roleId, permission.getId())),
                "Role " + roleId + " is missing " + method + " " + url
        );
    }

    private void assertRoleDoesNotHavePermission(long roleId, String method, String url) {
        Permission permission = permissions.get(permissionKey(url, method));
        assertTrue(permission != null, method + " " + url + " was not seeded");
        assertFalse(
                roleAssignments.contains(assignmentKey(roleId, permission.getId())),
                "Role " + roleId + " should not have " + method + " " + url
        );
    }

    private static String permissionKey(String url, String method) {
        return method + ":" + url;
    }

    private static String assignmentKey(long roleId, long permissionId) {
        return roleId + ":" + permissionId;
    }
}
