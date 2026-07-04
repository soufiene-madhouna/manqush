package com.manqushcoin.manqush.entity;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.manqushcoin.manqush.repository.AbstractAuditingEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditLog extends AbstractAuditingEntity{
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	@Enumerated(EnumType.STRING)
	private TypeAction action;
	private String details;
	@Temporal(TemporalType.TIMESTAMP)
	private Date timestamp;
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;
	private String complianceStatus;
 
	// ✅ Champs d'audit
    @CreatedBy
    private String createdBy;

    @CreatedDate
    private Instant createdDate;

    @LastModifiedBy
    private String lastModifiedBy;

    @LastModifiedDate
    private Instant lastModifiedDate;
	 @Override
	    public Optional<String> getCreatedBy() {
	        return Optional.ofNullable(createdBy); // ofNullable évite NullPointerException
	    }

	    @Override
	    public void setCreatedBy(String createdBy) {
	        this.createdBy = createdBy; // Spring injecte automatiquement via @CreatedBy
	    }

	    @Override
	    public Optional<Instant> getCreatedDate() {
	        return Optional.ofNullable(createdDate); // Spring injecte via @CreatedDate
	    }

	    @Override
	    public void setCreatedDate(Instant creationDate) {
	        this.createdDate = creationDate;
	    }

	    @Override
	    public Optional<String> getLastModifiedBy() {
	        return Optional.ofNullable(lastModifiedBy);
	    }

	    @Override
	    public void setLastModifiedBy(String lastModifiedBy) {
	        this.lastModifiedBy = lastModifiedBy;
	    }

	    @Override
	    public Optional<Instant> getLastModifiedDate() {
	        return Optional.ofNullable(lastModifiedDate);
	    }

	    @Override
	    public void setLastModifiedDate(Instant lastModifiedDate) {
	        this.lastModifiedDate = lastModifiedDate;
	    }

	    @Override
	    public Long getId() {
	        return id;
	    }

	    @Override
	    public boolean isNew() {
	        return id == null; // null = nouvel enregistrement, sinon existant
	    }
}
