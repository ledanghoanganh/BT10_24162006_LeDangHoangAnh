package com.hoanganh.baitap10.dto;

import java.util.Date;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Integer id;

    private String username;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String fullName;

    private String images;

    private String phone;

    private int roleid;

    @NotNull
    private Long roleId;

    private String roleName;

    private boolean enabled;

    private long productCount;

    private Date createdAt;
}
