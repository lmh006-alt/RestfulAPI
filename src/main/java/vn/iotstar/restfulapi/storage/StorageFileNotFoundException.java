package vn.iotstar.restfulapi.storage;

public class StorageFileNotFoundException extends StorageException {

    private static final long serialVersionUID = 1L;

    public StorageFileNotFoundException(String message) {
        super(message);
    }

    public StorageFileNotFoundException(String message, Exception cause) {
        super(message, cause);
    }
}
