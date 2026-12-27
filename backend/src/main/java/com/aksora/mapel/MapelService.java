package com.aksora.mapel;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service tipis untuk katalog mata pelajaran publik. */
@Service
public class MapelService {

    private final MapelRepository mapelRepository;

    public MapelService(MapelRepository mapelRepository) {
        this.mapelRepository = mapelRepository;
    }

    @Transactional(readOnly = true)
    public List<Mapel> daftarSemua() {
        return mapelRepository.findAllByOrderByNamaAscJenjangAsc();
    }
}
