package com.hoanganh.baitap10.dto;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PendingProfileUpdate implements Serializable {
    private static final long serialVersionUID = 1L;
    private int userId;
    private String newFullname;
    private String newPhone;
    private String newEmail;
    private String newAvatar;
    private String otp;
    private long expireTime;
}
