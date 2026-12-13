package com.rishabh.Bookmyshowbackend.DTOs;

import com.rishabh.Bookmyshowbackend.Enums.AccountStatus;
import com.rishabh.Bookmyshowbackend.Enums.Role;
import com.rishabh.Bookmyshowbackend.Models.User;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class UserProfileDto {
    private Integer userId;
    private String name;
    private String emailId;
    private String mobNo;
    private Role role;
    private AccountStatus status;
    private Instant createdAt;

    public static UserProfileDto from(User user) {
        return UserProfileDto.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .emailId(user.getEmailId())
                .mobNo(user.getMobNo())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
