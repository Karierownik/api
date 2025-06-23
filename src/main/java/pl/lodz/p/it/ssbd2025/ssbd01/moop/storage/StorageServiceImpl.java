package pl.lodz.p.it.ssbd2025.ssbd01.moop.storage;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.BadFileTypeException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.ImageDeleteException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.ImageUploadException;

import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.MinioConsts.*;

@Service
public class StorageServiceImpl implements StorageService {

    private final MinioClient minioClient;

    public StorageServiceImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    private String uploadFile(String bucketName, MultipartFile file) {
        String fileName = generateFileName();
        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName).stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());
            return "/" + bucketName + "/" + fileName;
        } catch (Exception e) {
            throw new ImageUploadException();
        }
    }

    public void removeFile(String fileUrl) {
        String[] urlParts = fileUrl.split("/");
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(urlParts[urlParts.length - 2])
                            .object(urlParts[urlParts.length - 1])
                            .build()
            );
        } catch (Exception e) {
            throw new ImageDeleteException();
        }
    }

    private void validateIsImage(MultipartFile file) {
        List<String> allowedTypes = List.of("image/jpeg", "image/png", "image/svg+xml");
        if (!allowedTypes.contains(file.getContentType())) {
            throw new BadFileTypeException();
        }
    }

    @Override
    public void validateIsPDf(MultipartFile file) {
        if (!"application/pdf".equals(file.getContentType())) {
            throw new BadFileTypeException();
        }
    }

    private String generateFileName() {
        return UUID.randomUUID().toString();
    }

    @Override
    public String uploadTechnologyImage(MultipartFile file) {
        validateIsImage(file);
        return uploadFile(TECHNOLOGY_IMAGE_BUCKET, file);
    }

    @Override
    public String uploadCompanyImage(MultipartFile file) {
        validateIsImage(file);
        return uploadFile(COMPANY_IMAGE_BUCKET, file);
    }

    @Override
    public String uploadAccountImage(MultipartFile file) {
        validateIsImage(file);
        return uploadFile(ACCOUNT_IMAGE_BUCKET, file);
    }

    private String generatePresignedUrl(String bucketName,
                                        String objectName,
                                        int expiryDuration,
                                        TimeUnit timeUnit) {
        try {
            GetPresignedObjectUrlArgs args = GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(expiryDuration, timeUnit)
                    .build();

            String fullPresignedUrl = minioClient.getPresignedObjectUrl(args);
            URI uri = new URI(fullPresignedUrl);
            return uri.getPath() + (uri.getQuery() != null ? "?" + uri.getQuery() : "");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getPresignedCvUrl(String cvUrl) {
        String[] urlParts = cvUrl.split("/");
        String objectName = urlParts[urlParts.length - 1];
        return generatePresignedUrl(
                JOB_APPLICATIONS_PDF_BUCKET,
                objectName,
                2,
                TimeUnit.HOURS
        );
    }

    @Override
    public String uploadApplicationPdfFile(MultipartFile file) {
        return uploadFile(JOB_APPLICATIONS_PDF_BUCKET, file);
    }
}