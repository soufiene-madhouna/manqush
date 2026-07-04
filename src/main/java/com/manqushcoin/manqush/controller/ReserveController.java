package com.manqushcoin.manqush.controller;
import com.manqushcoin.manqush.dto.request.ReserveRequest;
import com.manqushcoin.manqush.entity.Reserve;
import com.manqushcoin.manqush.service.ReserveService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/reserves")
public class ReserveController {

    private final ReserveService reserveService;

    public ReserveController(ReserveService reserveService) {
        this.reserveService = reserveService;
    }

    @PostMapping("/create")
    public Reserve createReserve(@RequestBody ReserveRequest request) {
        return reserveService.createReserve(request);
    }

    @GetMapping
    public List<Reserve> getAllReserves() {
        return reserveService.getAllReserves();
    }

    @GetMapping("/{id}")
    public Reserve getReserveById(@PathVariable Long id) {
        return reserveService.getReserveById(id);
    }

    @PutMapping("/{id}/update-ratio")
    public Reserve updateReserveRatio(@PathVariable Long id, @RequestParam float ratio) {
        return reserveService.updateReserveRatio(id, ratio);
    }
}