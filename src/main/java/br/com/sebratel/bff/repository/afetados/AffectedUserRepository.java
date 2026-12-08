package br.com.sebratel.bff.repository.afetados;

import br.com.sebratel.bff.model.entity.AffectedUsersEntity;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;


public interface AffectedUserRepository {
    List<AffectedUsersEntity> saveAll(List<AffectedUsersEntity> affectedUsersEntity);
    Optional<AffectedUsersEntity> findByPppoe(String pppoe);
    List<AffectedUsersEntity> findByProtocol(Long protocol);
    Integer softDeleteByProtocol(Long protocol, LocalDateTime deletedAt, String deletedBy);
    List<AffectedUsersEntity> findAll();
    Integer updateUsersByProtocol(Long protocol, LocalDateTime finishDate);
    Optional<AffectedUsersEntity> findFirstByContractId(Long contractId);
    /** Contratos (dentre `contractIds`) que ja estao em outro evento aberto, alem do `protocol` informado. */
    List<Long> findContractIdsInOtherOpenEvents(Collection<Long> contractIds, Long protocol);
}
