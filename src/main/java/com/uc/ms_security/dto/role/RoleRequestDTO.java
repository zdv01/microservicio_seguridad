package com.uc.ms_security.dto.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public abstract class RoleRequestDTO {

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String name;

    @Size(max = 255, message = "La descripción no debe superar 255 caracteres")
    private String description;

    private List<@NotNull Long> userIds;

    private List<@NotNull Long> permissionIds;
}
