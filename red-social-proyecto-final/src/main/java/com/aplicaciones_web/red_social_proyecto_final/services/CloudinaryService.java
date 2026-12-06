package com.aplicaciones_web.red_social_proyecto_final.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class CloudinaryService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryService.class);
    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final Set<String> TIPOS = Set.of("image/png", "image/jpeg", "image/webp");

    /** Resultado de una subida: la URL pública y el identificador para poder borrarla después. */
    public record ImagenSubida(String url, String publicId) {
    }

    private final Cloudinary cloudinary;

    @Value("${cloudinary.cloud_name:}")
    private String cloudName;

    @Value("${cloudinary.api_key:}")
    private String apiKey;

    @Value("${cloudinary.api_secret:}")
    private String apiSecret;

    @Value("${cloudinary.folder:thespot}")
    private String carpetaBase;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /** Indica si hay credenciales configuradas. */
    public boolean estaConfigurado() {
        return !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();
    }

    /**
     * Valida y sube la imagen que llega de un formulario.
     *
     * @param subcarpeta carpeta dentro de la carpeta base, por ejemplo "lugares"
     * @throws IllegalArgumentException si falta la imagen, no es PNG/JPG/WebP, pesa más de 10 MB
     *                                  o no se pudo subir
     */
    public ImagenSubida subir(MultipartFile archivo, String subcarpeta) {
        validar(archivo);
        try {
            return subir(archivo.getBytes(), subcarpeta, null);
        } catch (IOException ex) {
            throw new IllegalArgumentException("No se pudo leer la imagen.");
        }
    }

    /**
     * Sube bytes ya leídos (migración de imágenes locales y datos de prueba).
     *
     * @param publicId nombre fijo dentro de la carpeta; si es null Cloudinary genera uno único.
     *                 Con nombre fijo, subir de nuevo reemplaza la imagen en vez de duplicarla.
     */
    public ImagenSubida subir(byte[] contenido, String subcarpeta, String publicId) {
        if (!estaConfigurado()) {
            throw new IllegalArgumentException(
                    "Cloudinary no está configurado. Define CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY y CLOUDINARY_API_SECRET.");
        }
        try {
            Map<String, Object> opciones = ObjectUtils.asMap(
                    "folder", carpetaBase + "/" + subcarpeta,
                    "resource_type", "image");
            if (publicId != null) {
                opciones.put("public_id", publicId);
                opciones.put("overwrite", true);
            }
            Map<?, ?> resultado = cloudinary.uploader().upload(contenido, opciones);
            return new ImagenSubida(resultado.get("secure_url").toString(), resultado.get("public_id").toString());
        } catch (Exception ex) {
            log.error("No se pudo subir la imagen a Cloudinary", ex);
            throw new IllegalArgumentException("No se pudo subir la imagen. Intenta de nuevo.");
        }
    }

    /** Borra una imagen. Un fallo no debe impedir la operación que lo pidió, solo se registra. */
    public void borrar(String publicId) {
        if (publicId == null || publicId.isBlank() || !estaConfigurado()) return;
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
        } catch (Exception ex) {
            log.warn("No se pudo borrar {} de Cloudinary: {}", publicId, ex.getMessage());
        }
    }

    private static void validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) throw new IllegalArgumentException("La imagen es obligatoria.");
        if (archivo.getSize() > MAX_BYTES) throw new IllegalArgumentException("La imagen no puede pasar de 10 MB.");
        String tipo = archivo.getContentType() == null ? "" : archivo.getContentType().toLowerCase(Locale.ROOT);
        if (!TIPOS.contains(tipo)) throw new IllegalArgumentException("La imagen debe ser PNG, JPG o WebP.");
    }

}
