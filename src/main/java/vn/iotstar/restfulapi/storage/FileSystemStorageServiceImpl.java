package vn.iotstar.restfulapi.storage;

import org.apache.commons.io.FilenameUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;

@Service
public class FileSystemStorageServiceImpl implements IStorageService {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");
    private final Path rootLocation;

    public FileSystemStorageServiceImpl(StorageProperties properties) {
        this.rootLocation = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
    }

    @Override
    public String getSorageFilename(MultipartFile file, String id) {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new StorageException("Chỉ chấp nhận ảnh JPG, PNG, GIF hoặc WEBP");
        }
        return "p" + id + "." + extension;
    }

    @Override
    public void store(MultipartFile file, String storeFilename) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("Failed to store empty file");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new StorageException("Kích thước ảnh vượt quá 10MB");
        }

        Path destinationFile = resolveInsideRoot(storeFilename);
        try {
            byte[] signature;
            try (InputStream inputStream = file.getInputStream()) {
                signature = inputStream.readNBytes(12);
                if (!hasValidImageSignature(FilenameUtils.getExtension(storeFilename), signature)) {
                    throw new StorageException("Định dạng nội dung ảnh không hợp lệ");
                }
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new StorageException("Failed to store file: " + storeFilename, exception);
        }
    }

    @Override
    public Path load(String filename) {
        return resolveInsideRoot(filename);
    }

    @Override
    public Resource loadAsResource(String filename) {
        try {
            Path file = load(filename).toRealPath();
            if (!file.startsWith(rootLocation.toRealPath())) {
                throw new StorageException("Cannot read file outside storage directory");
            }
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new StorageFileNotFoundException("Cannot read file: " + filename, null);
        } catch (IOException exception) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, exception);
        }
    }

    @Override
    public void delete(String storeFilename) throws Exception {
        Path destinationFile = resolveInsideRoot(storeFilename);
        if (Files.exists(destinationFile)) {
            Path realFile = destinationFile.toRealPath();
            if (!realFile.startsWith(rootLocation.toRealPath())) {
                throw new StorageException("Cannot delete file outside storage directory");
            }
            Files.delete(realFile);
        }
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException exception) {
            throw new StorageException("Could not initialize storage directory", exception);
        }
    }

    private Path resolveInsideRoot(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new StorageException("Invalid filename");
        }
        Path destination = rootLocation.resolve(filename).normalize();
        if (!destination.startsWith(rootLocation) || destination.equals(rootLocation)) {
            throw new StorageException("Cannot access file outside storage directory");
        }
        return destination;
    }

    private boolean hasValidImageSignature(String extension, byte[] content) {
        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        return switch (normalizedExtension) {
            case "jpg", "jpeg" -> content.length >= 3
                    && (content[0] & 0xFF) == 0xFF
                    && (content[1] & 0xFF) == 0xD8
                    && (content[2] & 0xFF) == 0xFF;
            case "png" -> content.length >= 8
                    && (content[0] & 0xFF) == 0x89
                    && content[1] == 0x50 && content[2] == 0x4E && content[3] == 0x47
                    && content[4] == 0x0D && content[5] == 0x0A && content[6] == 0x1A && content[7] == 0x0A;
            case "gif" -> content.length >= 6
                    && content[0] == 0x47 && content[1] == 0x49 && content[2] == 0x46
                    && content[3] == 0x38 && (content[4] == 0x37 || content[4] == 0x39) && content[5] == 0x61;
            case "webp" -> content.length >= 12
                    && content[0] == 0x52 && content[1] == 0x49 && content[2] == 0x46 && content[3] == 0x46
                    && content[8] == 0x57 && content[9] == 0x45 && content[10] == 0x42 && content[11] == 0x50;
            default -> false;
        };
    }
}
