package com.uc.ms_security.dto.profile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public abstract class ProfileRequestDTO {

    @Size(max = 30, message = "El teléfono no debe superar 30 caracteres")
    private String phone;

    private LocalDate birthDate;

    @NotNull(message = "El usuario es obligatorio")
    private Long userId;
}
