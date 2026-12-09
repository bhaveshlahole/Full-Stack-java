package bhavesh.com.UsedCars.Services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

	private final Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();

	public String storeFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}

		try {
			Files.createDirectories(uploadDir);
			String originalName = file.getOriginalFilename();
			String extension = "";
			if (originalName != null && originalName.contains(".")) {
				extension = originalName.substring(originalName.lastIndexOf('.'));
			}
			String fileName = UUID.randomUUID() + extension;
			Path target = uploadDir.resolve(fileName);
			file.transferTo(target.toAbsolutePath());
			return fileName;
		} catch (IOException e) {
			throw new RuntimeException("Could not store file " + file.getOriginalFilename(), e);
		}
	}

	public void deleteFile(String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return;
		}
		try {
			Files.deleteIfExists(uploadDir.resolve(fileName));
		} catch (IOException ignored) {
		}
	}
}