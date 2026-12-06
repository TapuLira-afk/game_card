package com.game.card.Application.UseCase;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface ImagenUseCase {
    public String guardarCriatura(MultipartFile archivo);

    public void borrarCriatura(String nombre);

    public List<String> obtenerCriaturasDefault();

    public List<String> obtenerTipos();

    String imagenDefecto(String estilo);
}
