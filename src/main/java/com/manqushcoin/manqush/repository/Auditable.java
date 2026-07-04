package com.manqushcoin.manqush.repository;

import java.time.temporal.TemporalAccessor;
import java.util.Optional;

import org.springframework.data.domain.Persistable;

public interface Auditable<U, ID, T extends TemporalAccessor> 
extends Persistable<ID> {

Optional<U>  getCreatedBy();      // Qui a créé
void         setCreatedBy(U createdBy);

Optional<T>  getCreatedDate();    // Quand créé
void         setCreatedDate(T creationDate);

Optional<U>  getLastModifiedBy(); // Qui a modifié
void         setLastModifiedBy(U lastModifiedBy);

Optional<T>  getLastModifiedDate(); // Quand modifié
void         setLastModifiedDate(T lastModifiedDate);
}