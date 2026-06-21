package com.pb.irc.osbbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSessionDto {
    private String userId;
    private String osbbId;
}
