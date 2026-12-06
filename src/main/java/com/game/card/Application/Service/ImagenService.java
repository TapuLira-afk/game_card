package com.game.card.Application.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.game.card.Application.UseCase.ImagenUseCase;

@Service
public class ImagenService implements ImagenUseCase {
    private static final long MAX_SIZE_BYTES = 1 * 1024 * 1024;
    private final Path carpetaCriaturas;
    private final Path carpetaTipos;
    private final Path carpetaDefecto;

    public ImagenService(
            @Value("${app.criaturas}") String criaturas,
            @Value("${app.tipos}") String tipos,
            @Value("${app.criaturas.default}") String defecto) {
        this.carpetaCriaturas = Path.of(criaturas).toAbsolutePath();
        this.carpetaTipos = Path.of(tipos).toAbsolutePath();
        this.carpetaDefecto = Path.of(defecto).toAbsolutePath();
    }

    @Override
    public String imagenDefecto(String estilo) {
        if (estilo == null || estilo.isBlank()) {
            return "default/Fuego.webp"; // Fallback de seguridad
        }

        String base = estilo.startsWith("es-") ? estilo.substring(3) : estilo;

        String capitalizado = Character.toUpperCase(base.charAt(0)) + base.substring(1);

        return "default/" + capitalizado + ".webp";
    }

    /**
     * Comprueba la imagen, la guarda en la carpeta y devuelve el nombre generado.
     */
    public String guardarCriatura(MultipartFile archivo) {
        String extension = comprobarImagen(archivo);
        String nombre = UUID.randomUUID() + "." + extension;

        try {
            Files.createDirectories(carpetaCriaturas);
            archivo.transferTo(carpetaCriaturas.resolve(nombre));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen en el servidor.", e);
        }
        return nombre;
    }

    /** Borra el archivo de una portada que ya no se utiliza. */
    @Override
    public void borrarCriatura(String nombre) {
        if (nombre == null || nombre.isBlank())
            return;

        if (nombre.startsWith("default/") || nombre.startsWith("default\\")) {
            return;
        }

        Path archivo = carpetaCriaturas.resolve(nombre).normalize();
        if (!archivo.startsWith(carpetaCriaturas))
            return;

        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            System.err.println("No se pudo borrar la imagen " + nombre);
        }
    }

    public List<String> obtenerCriaturasDefault() {

        // Validación previa de la ruta
        if (!Files.exists(carpetaDefecto) || !Files.isDirectory(carpetaDefecto)) {
            return List.of();
        }

        try (Stream<Path> fileStream = Files.list(carpetaDefecto)) {
            return fileStream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .toLowerCase(Locale.ROOT)
                            .endsWith(".webp"))
                    .map(path -> path.getFileName()
                            .toString()

                    )
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public List<String> obtenerTipos() {
        List<String> imageNames;

        // Validación previa de la ruta
        if (!Files.exists(carpetaTipos) || !Files.isDirectory(carpetaTipos)) {
            return List.of(); // Devuelve una lista vacía si la ruta no es válida
        }

        try (Stream<Path> fileStream = Files.list(carpetaTipos)) {
            imageNames = fileStream
                    .filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> {
                        String lowerName = name.toLowerCase();
                        return lowerName.endsWith(".webp");
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
        return imageNames;
    }

    private String comprobarImagen(MultipartFile archivo) {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }
        if (archivo.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException(
                    "El archivo supera el tamaño máximo permitido (1 MB)");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.toLowerCase().startsWith("image/webp")) {
            throw new IllegalArgumentException("Solo se admiten imágenes webp");
        }
        try (InputStream entrada = archivo.getInputStream()) {
            byte[] cabecera = entrada.readNBytes(12);
            if (cabecera.length < 12
                    || cabecera[0] != 'R' || cabecera[1] != 'I'
                    || cabecera[2] != 'F' || cabecera[3] != 'F'
                    || cabecera[8] != 'W' || cabecera[9] != 'E'
                    || cabecera[10] != 'B' || cabecera[11] != 'P') {
                throw new IllegalArgumentException("El archivo no es una imagen webp válida.");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el archivo para validarlo.", e);
        }

        return "webp";
    }
}