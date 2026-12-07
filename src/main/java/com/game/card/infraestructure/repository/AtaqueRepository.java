package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.game.card.domain.model.Ataque;
import java.util.List;

@Repository
public interface AtaqueRepository extends JpaRepository<Ataque, Long> {
    List<Ataque> findByCosteEstaminaBetween(int numBAJO, int numAlto);
}
