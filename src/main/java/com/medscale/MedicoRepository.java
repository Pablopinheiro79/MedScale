package com.medscale;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    @Query(value = "select exists (select 1 from medicos where upper(btrim(crm)) = upper(btrim(?1)))",
            nativeQuery = true)
    boolean existsByCrm(String crm);

    @Query(value = "select exists (select 1 from medicos where upper(btrim(crm)) = upper(btrim(?1)) and id <> ?2)",
            nativeQuery = true)
    boolean existsByCrmAndIdNot(String crm, long id);
}
