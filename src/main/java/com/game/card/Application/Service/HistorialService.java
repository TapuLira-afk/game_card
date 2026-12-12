package com.game.card.Application.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.game.card.Application.UseCase.HistorialUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.HistorialPartida;
import com.game.card.domain.model.Partida;
import com.game.card.domain.value_object.Resultado;
import com.game.card.infraestructure.repository.HistorialRepository;
import com.game.card.infraestructure.repository.PartidaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialService implements HistorialUseCase {

    private final HistorialRepository historialRepository;
    private final PartidaRepository partidaRepository;

    @Override
    public HistorialPartida finalizar(Long idPartida) {
        Partida partida = partidaRepository.findById(idPartida)
                .orElseThrow(() -> new ResourceNotFoundException("Partida", idPartida));

        long jugadas = partida.getRondas().stream()
                .filter(r -> r.getCriaturaSeleccionadaLocal() != null
                        && r.getCriaturaSeleccionadaVisitante() != null)
                .count();
        if (jugadas < partida.getReglas().getRondas()) {
            throw new IllegalStateException("La partida aún no ha terminado.");
        }

        long local = partida.getMarcLocal();
        long visitante = partida.getMarcVisitante();

        HistorialPartida h = new HistorialPartida();
        h.setFecha(LocalDateTime.now());
        h.setAlias(partida.getAliasLocal());
        h.setAliasBot(partida.getAliasVisitante());
        h.setNombreMazoLocal(partida.getLocal().getNombre());
        h.setNombreMazoVisitante(partida.getVisitante().getNombre());
        h.setRondasTotales(partida.getReglas().getRondas());
        h.setMarcLocal(local);
        h.setMarcVisitante(visitante);
        h.setRondasEmpatadas(partida.getRondasEmpatadas());
        h.setResultado(local > visitante ? Resultado.VICTORIA_LOCAL
                : visitante > local ? Resultado.DERROTA_LOCAL : Resultado.EMPATE);

        HistorialPartida guardada = historialRepository.save(h);
        return guardada;
    }

    @Override
    public Optional<HistorialPartida> obtenerPorId(Long id) {
        return historialRepository.findById(id);
    }

    @Override
    public List<HistorialPartida> obtenerTodas(Long tipo) {
        return tipo == null
                ? historialRepository.findAllByOrderByFechaDesc()
                : historialRepository.findByRondasTotalesOrderByFechaDesc(tipo);
    }
}