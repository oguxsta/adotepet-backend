package br.unipar.adotepetbackend.util;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String upload(MultipartFile file, String pasta) throws IOException {
        Map<?, ?> result = cloudinary.uploader().upload(
                file.getBytes(),
                Map.of("folder", pasta)
        );
        return (String) result.get("secure_url");
    }

    public void deletar(String url) throws IOException {
        String publicId = extrairPublicId(url);
        cloudinary.uploader().destroy(publicId, Map.of());
    }

    private String extrairPublicId(String url) {
        // ex: https://res.cloudinary.com/cloud/image/upload/v123/pasta/arquivo.jpg
        String[] partes = url.split("/upload/");
        String semVersao = partes[1].replaceAll("v\\d+/", "");
        return semVersao.substring(0, semVersao.lastIndexOf('.'));
    }
}