package com.manqushcoin.manqush.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manqushcoin.manqush.entity.Reserve;

import java.util.Optional;

@Repository
public interface ReserveRepository extends JpaRepository<Reserve, Long> {
    Optional<Reserve> findByAssetType(String assetType);
}