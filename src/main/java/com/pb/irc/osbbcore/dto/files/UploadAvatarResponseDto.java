package com.pb.irc.osbbcore.dto.files;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UploadAvatarResponseDto extends BaseResponseDto {

    private String avatarUrl;

    public UploadAvatarResponseDto(String avatarUrl) {
        super(ResponseStatusEnum.SUCCESS); // Статус проставится сам!
        this.avatarUrl = avatarUrl;
    }
}
