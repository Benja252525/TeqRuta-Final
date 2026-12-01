package cl.teqmed.teqruta.repository;

import cl.teqmed.teqruta.model.TrasladoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrasladoRepository extends JpaRepository<TrasladoEntity, String> {
    List<TrasladoEntity> findByIdTecnico(String idTecnico);
    List<TrasladoEntity> findByEstado(String estado);
}
