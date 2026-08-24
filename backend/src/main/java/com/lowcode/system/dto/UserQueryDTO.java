package com.lowcode.system.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
    private String username;
    private String phone;
    private Integer status;
}