package com.game.card.infraestructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.game.card.domain.model.Mazo;

@Repository
public interface MazoRepository extends JpaRepository<Mazo, Long> {

}
