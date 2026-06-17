package com.casdore.people_crud.data;

import com.casdore.people_crud.exception.StorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
public class FileStorageRepository {

    @Value("${STORAGE_FOLDER}")
    private String storageFolder;

    public void save( String originalFilename, InputStream inputStream) {
        try {
            Path filePath = Path.of(storageFolder).resolve(originalFilename).normalize();
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
            throw new StorageException(e);
        }
    }

    public Resource findByName(String filename) {
        try {
            Path filePath = Path.of(storageFolder).resolve(filename).normalize();
            return new UrlResource(filePath.toUri());
//            if(resource.exists() && resource.isReadable()) {
//                return resource;
//            }
//            return new UrlResource(Path.of(storageFolder).resolve("default.jpg").normalize().toUri());

        } catch (MalformedURLException e) {
            e.printStackTrace();
            throw new StorageException(e);
        }

    }

    public void deleteAllByName(Collection<String> filenames) {
        try {
            for (String filename: filenames.stream().filter(Objects::nonNull).collect(Collectors.toSet())) {
                Path filePath = Path.of(storageFolder).resolve(filename).normalize().toAbsolutePath();
                if(Files.exists(filePath) && Files.isRegularFile(filePath)) {
                    Files.delete(filePath);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new StorageException(e);
        }
    }
}
