package br.com.sebratel.bff.model.entity;

import br.com.sebratel.bff.enums.ClientOrigin;
import br.com.sebratel.bff.enums.ClientType;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "assignment_clients")
@SQLRestriction("deleted_at IS NULL")
@NoArgsConstructor
@AllArgsConstructor
public class AffectedUsersEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(name = "user_pppoe")
    @Nullable
    String pppoe;
    @NotNull(message = "O ID do protocolo é obrigatório (protocol)")
    @Column(name = "protocol_id", nullable = false)
    Long protocol;
    @Column(name = "motive")
    String reason;
    @Enumerated(EnumType.ORDINAL)
    @Column(name="corporate_client")
    @NotNull(message = "O cliente deve ter um tipo")
    ClientType clientType;
    /** Origem do evento (MASSIVA por padrao; GMUD a partir da fase da GMUD). Coluna `origin` (DEFAULT 'MASSIVA'). */
    @Enumerated(EnumType.STRING)
    @Column(name = "origin", nullable = false)
    ClientOrigin origin = ClientOrigin.MASSIVA;
    @NotNull(message = "O ID do contrato é obrigatório (contractId)")
    @Column(name = "contract_id", nullable = false)
    Long contractId;
    @NotNull(message = "A estimativa de finalização é obrigatória (finishDate)")
    @Column(name = "finish_date", nullable = false)
    LocalDateTime finishDate;
    LocalDateTime created;
    @Column(name = "created_by", updatable = false, nullable = false)
    @CreatedBy
    private String createdBy;
    /** Soft delete: linha com deleted_at preenchido nao aparece em nenhuma consulta JPA (ver @SQLRestriction). */
    @Column(name = "deleted_at")
    LocalDateTime deletedAt;
    @Column(name = "deleted_by")
    String deletedBy;
}
