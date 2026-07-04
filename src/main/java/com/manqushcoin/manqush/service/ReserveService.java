package com.manqushcoin.manqush.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.manqushcoin.manqush.dto.request.ReserveRequest;
import com.manqushcoin.manqush.entity.Reserve;
import com.manqushcoin.manqush.mapper.ReserveMapper;
import com.manqushcoin.manqush.repository.ReserveRepository;
@Service
public class ReserveService {
	private final ReserveRepository reserveRepository;
    private final ReserveMapper reserveMapper;
    // ✅ Injection par constructeur (meilleure pratique)
    public ReserveService(ReserveRepository reserveRepository, ReserveMapper reserveMapper) {
        this.reserveRepository = reserveRepository;
        this.reserveMapper = reserveMapper;
    }
    public Reserve createReserve(ReserveRequest request) {
        Reserve reserve = reserveMapper.toEntity(request); // Convertit DTO -> Entity
        return reserveRepository.save(reserve);
    }

    // Récupérer toutes les réserves
    public List<Reserve> getAllReserves() {
        return reserveRepository.findAll();
    }

    // Récupérer une réserve par ID
    public Reserve getReserveById(Long id) {
        return reserveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réserve introuvable avec l'ID : " + id));
    }

    // Mettre à jour le reserveRatio
    public Reserve updateReserveRatio(Long id, float ratio) {
        Reserve reserve = getReserveById(id);
        reserve.setReserveRatio(ratio);
        reserve.setLastUpdated(new java.util.Date());
        return reserveRepository.save(reserve);
    }

    // Mettre à jour le montant de la réserve
    public Reserve updateAmount(Long id, double amount) {
        Reserve reserve = getReserveById(id);
        reserve.setAmount(amount);
        reserve.setLastUpdated(new java.util.Date());
        return reserveRepository.save(reserve);
    }

    /**
     * Supprime une réserve (si plus utilisée).
     */
    public void deleteReserve(Long reserveId) {
        if (!this.reserveRepository.existsById(reserveId)) {
            throw new RuntimeException("Impossible de supprimer : réserve introuvable !");
        }
        this.reserveRepository.deleteById(reserveId);
    }
}
