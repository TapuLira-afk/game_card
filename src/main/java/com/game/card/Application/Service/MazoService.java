package com.game.card.Application.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.CriaturaUseCase;
import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.Application.UseCase.ReglasUseCase;
import com.game.card.Application.UseCase.TipoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Criatura;
import com.game.card.domain.model.Mazo;
import com.game.card.domain.model.Reglas;
import com.game.card.domain.model.Tipo;
import com.game.card.domain.value_object.costeTipo;
import com.game.card.infraestructure.repository.MazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MazoService implements MazoUseCase {

    private final MazoRepository mazoRepository;
    private final ReglasUseCase reglasService;
    private final TipoUseCase tipoService;
    private final CriaturaUseCase criaturaService;

    @Override
    public void eliminar(long id) {
        validarExiste(id);
        mazoRepository.deleteById(id);
    }

    @Override
    public Mazo actualizar(Mazo mazo) {
        if (mazo == null) {
            throw new ResourceNotFoundException("Mazo");
        }
        validarExiste(mazo.getId());
        return mazoRepository.save(mazo);
    }

    @Override
    public Optional<Mazo> obtenerPorId(long id) {
        return mazoRepository.findById(id);
    }

    @Override
    public List<Mazo> obtenerTodos() {
        return mazoRepository.findAll();
    }

    private void validarExiste(long id) {
        mazoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mazo", id));
    }

    @Override
    public void construirMazoAtk(Reglas reglas) {
        if (mazoRepository.existsByNombreAllIgnoringCase("mazo-atk")) {
            return;
        }

        Mazo mazo = new Mazo();

        mazo.setNombre("mazo-atk");
        mazo.setReglas(reglas);
        // mazo.setEquipo(generarEquipo(reglas));

        mazoRepository.save(mazo);
    }

    @Override
    public void construirMazoEqu(Reglas reglas) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'construirMazoEqu'");
    }

    @Override
    public void construirMazoDef(Reglas reglas) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'construirMazoDef'");
    }

    // private List<Criatura> generarEquipo(Reglas reglas) {
    // List<costeTipo> costeTipos = reglas.getElementosCriatura().stream()
    // .map(t -> new costeTipo(
    // t.tipo(),
    // reglas.getCosteTotal() / tipoService.contarTodos(),
    // reglas.getCartasDistintas().intValue()))
    // .toList();

    // }
}
