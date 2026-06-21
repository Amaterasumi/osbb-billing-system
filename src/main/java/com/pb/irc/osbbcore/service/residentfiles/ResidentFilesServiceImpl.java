package com.pb.irc.osbbcore.service.residentfiles;

import com.pb.irc.osbbcore.dto.files.ImportResidentsResponseDto;
import com.pb.irc.osbbcore.exception.NotImplementedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResidentFilesServiceImpl implements ResidentFilesService {

    @Override
    public ImportResidentsResponseDto importResidents(String osbbId, MultipartFile file) {
        throw new NotImplementedException(
                "Метод імпорту мешканців не реалізований — піди допиши його!"
        );
    }

    @Override
    public byte[] exportResidents(String osbbId) {
        throw new NotImplementedException(
                "Метод експорту мешканців не реалізований — піди допиши його!"
        );
    }
}
