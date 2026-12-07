package com.game.card.Application.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.game.card.Application.UseCase.MazoUseCase;
import com.game.card.domain.exception.ResourceNotFoundException;
import com.game.card.domain.model.Mazo;
import com.game.card.infraestructure.repository.MazoRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class MazoService implements MazoUseCase {

    private final MazoRepository mazoRepository;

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
    public Mazo construirMazoAtk() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'construirMazoAtk'");
    }

    @Override
    public Mazo construirMazoEqu() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'construirMazoEqu'");
    }

    @Override
    public Mazo construirMazoDef() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'construirMazoDef'");
    }
}
