package com.uc.ms_security.dto.permission;

import lombok.Value;

import java.util.List;

@Value
public class PermissionResponseDTO {
    Long id;
    String url;
    String method;
    String model;
    List<Long> roleIds;
}
