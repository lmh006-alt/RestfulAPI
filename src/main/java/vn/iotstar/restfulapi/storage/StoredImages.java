package vn.iotstar.restfulapi.storage;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
@Slf4j
public class StoredImages {
    private final IStorageService storage;

    public String replace(String current, MultipartFile upload) {
        if (upload == null || upload.isEmpty()) {
            return current;
        }
        String filename = storage.getSorageFilename(upload, UUID.randomUUID().toString());
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    delete(filename);
                }
            }
        });
        storage.store(upload, filename);
        deleteAfterCommit(current);
        return filename;
    }

    public void deleteAfterCommit(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                delete(filename);
            }
        });
    }

    private void delete(String filename) {
        try {
            storage.delete(filename);
        } catch (Exception exception) {
            log.warn("Unable to delete stored image {}", filename, exception);
        }
    }
}
