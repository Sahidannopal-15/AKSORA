package com.aksora.mapel;

import com.aksora.mapel.dto.MapelResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint publik katalog mata pelajaran (T2.2). */
@RestController
@RequestMapping("/api/mapel")
@Tag(name = "Mapel", description = "Katalog mata pelajaran publik")
public class MapelController {

    private final MapelService mapelService;

    public MapelController(MapelService mapelService) {
        this.mapelService = mapelService;
    }

    @GetMapping
    @Operation(summary = "Ambil daftar seluruh mata pelajaran",
            description = "Mengembalikan daftar mata pelajaran terurut menurut nama dan jenjang. Dapat diakses publik.")
    public List<MapelResponse> daftarMapel() {
        return mapelService.daftarSemua().stream()
                .map(MapelResponse::from)
                .toList();
    }
}
