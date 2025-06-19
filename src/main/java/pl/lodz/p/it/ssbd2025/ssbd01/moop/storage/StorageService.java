package pl.lodz.p.it.ssbd2025.ssbd01.moop.storage;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface StorageService {
    void validateIsPDf(MultipartFile file);

    String uploadTechnologyImage(MultipartFile file);

    String uploadCompanyImage(MultipartFile file);

    String uploadAccountImage(MultipartFile file);

    String getPresignedCvUrl(String cvUrl);

    void removeFile(String fileUrl);

    String uploadApplicationPdfFile(MultipartFile file);
}
