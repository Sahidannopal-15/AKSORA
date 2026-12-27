package com.aksora.mapel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aksora.common.enums.Jenjang;
import com.aksora.mapel.dto.MapelResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Test controller publik katalog mapel tanpa membuka database. */
class MapelControllerTest {

    @Test
    void daftarMapelMengembalikanSemuaMapelTerurut() {
        MapelRepository repository = mock(MapelRepository.class);
        when(repository.findAllByOrderByNamaAscJenjangAsc()).thenReturn(List.of(
                new Mapel("Fisika", Jenjang.SMA),
                new Mapel("Matematika", Jenjang.SMP)
        ));

        MapelController controller = new MapelController(new MapelService(repository));
        List<MapelResponse> hasil = controller.daftarMapel();

        assertEquals(2, hasil.size());
        assertEquals("Fisika", hasil.get(0).nama());
        assertEquals(Jenjang.SMA, hasil.get(0).jenjang());
        assertEquals("Matematika", hasil.get(1).nama());
        assertEquals(Jenjang.SMP, hasil.get(1).jenjang());
    }

    @Test
    void daftarMapelKosongMengembalikanDaftarKosong() {
        MapelRepository repository = mock(MapelRepository.class);
        when(repository.findAllByOrderByNamaAscJenjangAsc()).thenReturn(List.of());

        MapelController controller = new MapelController(new MapelService(repository));
        List<MapelResponse> hasil = controller.daftarMapel();

        assertTrue(hasil.isEmpty());
    }
}
