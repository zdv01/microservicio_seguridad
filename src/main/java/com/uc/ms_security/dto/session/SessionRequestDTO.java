package com.uc.ms_security.dto.session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public abstract class SessionRequestDTO {

    @NotBlank(message = "El token es obligatorio")
    @Size(max = 512, message = "El token no debe superar 512 caracteres")
    private String token;

    @NotNull(message = "La fecha de expiración es obligatoria")
    private LocalDateTime expirationDate;

    @Size(max = 20, message = "El código 2FA no debe superar 20 caracteres")
    private String code2FA;

    @NotNull(message = "El usuario es obligatorio")
    private Long userId;
}
