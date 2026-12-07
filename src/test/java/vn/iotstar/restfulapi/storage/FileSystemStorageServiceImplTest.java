package vn.iotstar.restfulapi.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileSystemStorageServiceImplTest {

    @TempDir
    Path tempDir;

    private FileSystemStorageServiceImpl storage;
    private Path uploadDirectory;

    @BeforeEach
    void setUp() {
        uploadDirectory = tempDir.resolve("uploads");
        StorageProperties properties = new StorageProperties();
        properties.setLocation(uploadDirectory.toString());
        storage = new FileSystemStorageServiceImpl(properties);
        storage.init();
    }

    @Test
    void createsDocumentCompatibleUuidFilenameAndStoresImageSafely() {
        MockMultipartFile file = new MockMultipartFile(
                "icon", "..\\outside.jpg", "image/jpeg",
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1});
        String filename = storage.getSorageFilename(file, "1234");

        storage.store(file, filename);

        assertTrue(filename.matches("p1234\\.jpg"));
        assertTrue(Files.exists(uploadDirectory.resolve(filename)));
        assertTrue(storage.load(filename).normalize().startsWith(uploadDirectory));
    }

    @Test
    void rejectsUnsupportedFilesAndPathsOutsideStorageDirectory() {
        MockMultipartFile unsupported = new MockMultipartFile(
                "icon", "image.svg", "image/svg+xml", new byte[]{1, 2, 3});
        MockMultipartFile invalidImage = new MockMultipartFile(
                "icon", "image.png", "image/png", new byte[]{1, 2, 3});

        assertThrows(StorageException.class, () -> storage.getSorageFilename(unsupported, "1"));
        assertThrows(StorageException.class, () -> storage.store(invalidImage, "p1.png"));
        assertThrows(StorageException.class, () -> storage.load("..\\outside.png"));
    }
}
