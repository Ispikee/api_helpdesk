package br.com.senai.helpdesk.repository;

import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
 * ============================================================================
 *  TecnicoRepository   (na base: ItemRepository)
 * ============================================================================
 *  Só query methods (o Spring monta o SQL pelo nome do método):
 *    findByArea...      -> WHERE area = ?
 *    ...OrderByIdAsc    -> ORDER BY id
 *    existsByEmail...   -> SELECT COUNT(*) > 0 ...
 *    ...IgnoreCase      -> compara sem diferenciar maiúsculas
 *    ...AndIdNot        -> AND id <> ?  (usado no PUT)
 * ============================================================================
 */
public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {

    List<Tecnico> findAllByOrderByIdAsc();

    List<Tecnico> findByAreaOrderByIdAsc(Area area);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
