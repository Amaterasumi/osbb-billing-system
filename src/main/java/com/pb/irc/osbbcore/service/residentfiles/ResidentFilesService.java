package com.pb.irc.osbbcore.service.residentfiles;

import com.pb.irc.osbbcore.dto.files.ImportResidentsResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface ResidentFilesService {
    ImportResidentsResponseDto importResidents(String osbbId, MultipartFile file);
    byte[] exportResidents(String osbbId);
}
