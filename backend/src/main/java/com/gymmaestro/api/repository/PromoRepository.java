package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Promo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PromoRepository extends JpaRepository<Promo, Integer>, JpaSpecificationExecutor<Promo> {
}
