package modelo;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pruebas.PostgresTemporal;

import static org.junit.jupiter.api.Assertions.*;

class CatalogoRepositorioIT {
    private final CatalogoRepositorio repo = new CatalogoRepositorio();

    @BeforeAll
    static void verificarEntorno() throws Exception {
        PostgresTemporal.verificar();
    }

    @Test
    void encuentraClaveParcialSinDistinguirMayusculasYRecortaEspacios() throws Exception {
        assertEquals(List.of("QA00002"), claves(repo.buscar("  a00002  ", null, null, 1, 5)));
    }

    @Test
    void buscaElNombreEnMayusculasYOmiteCoincidenciasDadasDeBaja() throws Exception {
        assertEquals(List.of("QA00001"), claves(repo.buscar("EDITOR ALFA", "", "", 1, 5)));
    }

    @Test
    void conservaAcentosYTrataLosCaracteresEspecialesComoLiterales() throws Exception {
        for (String texto : List.of("CAFÉ & DISEÑO", "%", "_", "50%_Pro")) {
            assertEquals(List.of("QA00002"), claves(repo.buscar(texto, "", "", 1, 5)), texto);
        }
        assertEquals(List.of("QA00012"), claves(repo.buscar("d'Aubry", "", "", 1, 5)));
    }

    @Test
    void combinaTextoMarcaYCategoriaYDevuelveLosConteosCorrectos() throws Exception {
        var pagina = repo.buscar("editor", " Marca QA ", "Edición", 1, 5);
        assertEquals(List.of("QA00001", "QA00010"), claves(pagina));
        assertEquals(2, pagina.total());
        assertEquals(1, pagina.paginas());
    }

    @Test
    void losFiltrosIndividualesRecuperanElSubconjuntoCorrespondiente() throws Exception {
        assertEquals(List.of("QA00001", "QA00002", "QA00004", "QA00006", "QA00008", "QA00010"),
                claves(repo.buscar("", "Marca QA", "", 1, 10)));
        assertEquals(List.of("QA00001", "QA00002", "QA00003", "QA00010"),
                claves(repo.buscar("", "", "Edición", 1, 10)));
    }

    @Test
    void informaCeroResultadosSiLaCombinacionNoExiste() throws Exception {
        var pagina = repo.buscar("editor", "Marca QC", "Edición", 9, 5);
        assertTrue(claves(pagina).isEmpty());
        assertEquals(0, pagina.total());
        assertEquals(0, pagina.paginas());
        assertEquals(1, pagina.numero());
    }

    @ParameterizedTest
    @CsvSource({"5, 5, 3", "10, 10, 2", "20, 12, 1"})
    void devuelveElMaximoDeFilasYCuentaTodoElCatalogo(int tamano, int visibles, int paginas)
            throws Exception {
        var pagina = repo.buscar(null, null, null, 1, tamano);
        assertEquals(12, pagina.total());
        assertEquals(paginas, pagina.paginas());
        assertEquals(visibles, pagina.articulos().length);
        assertEquals(rangoClaves(1, visibles), claves(pagina));
    }

    @Test
    void lasPaginasSonEstablesYSinSolapamiento() throws Exception {
        assertEquals(rangoClaves(1, 5), claves(repo.buscar("", "", "", 1, 5)));
        assertEquals(rangoClaves(6, 10), claves(repo.buscar("", "", "", 2, 5)));
        assertEquals(rangoClaves(11, 12), claves(repo.buscar("", "", "", 3, 5)));
    }

    @Test
    void encuadraSolicitudesPorDebajoYPorEncimaDeLosLimites() throws Exception {
        var primera = repo.buscar("", "", "", Long.MIN_VALUE, 5);
        var ultima = repo.buscar("", "", "", Long.MAX_VALUE, 5);
        assertEquals(1, primera.numero());
        assertEquals(3, ultima.numero());
        assertEquals(rangoClaves(11, 12), claves(ultima));
    }

    @Test
    void marcasYCategoriasSonDistintasYExcluyenLasQueSoloTienenBajas() throws Exception {
        assertEquals(List.of("Marca QA", "Marca QB", "Marca QC"), repo.obtenerMarcas());
        var categorias = repo.obtenerCategorias();
        assertEquals(3, categorias.size());
        assertTrue(categorias.containsAll(List.of("Edición", "Gestión", "Utilidad")));
        assertFalse(categorias.contains("Archivo"));
    }

    @Test
    void leeLaFechaBisiestaYLosCamposDeLaFilaSinConversionHoraria() throws Exception {
        Articulo fila = repo.buscar("QA00001", "", "", 1, 5).articulos()[0];
        assertAll(
                () -> assertEquals(LocalDate.of(2024, 2, 29), fila.getFechaSalida()),
                () -> assertEquals("Editor Alfa", fila.getNombre()),
                () -> assertEquals("Marca QA", fila.getMarca()),
                () -> assertEquals("Edición", fila.getTipo()),
                () -> assertEquals(350.5f, fila.getPrecio()),
                () -> assertEquals(8, fila.getExistencia()),
                () -> assertEquals("4 GB RAM", fila.getRequisitosHW()),
                () -> assertEquals("Linux", fila.getRequisitosSW()),
                () -> assertEquals("Dato ficticio de integración", fila.getDescripcion()),
                () -> assertEquals("QA00001", fila.getImagen()),
                () -> assertEquals(0, fila.getBajaLogica()));
    }

    private static List<String> claves(CatalogoRepositorio.Pagina pagina) {
        return Arrays.stream(pagina.articulos()).map(Articulo::getClave).toList();
    }

    private static List<String> rangoClaves(int inicio, int fin) {
        return IntStream.rangeClosed(inicio, fin).mapToObj(i -> "QA%05d".formatted(i)).toList();
    }
}
