package pt.upt.studymatch.studymatchbackend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import pt.upt.studymatch.studymatchbackend.repository.CompetenciaPesoRepository;
import pt.upt.studymatch.studymatchbackend.repository.CourseUnitRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:dados-iniciais;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
class UnidadesCurricularesIniciaisTest {
    @Autowired CourseUnitRepository unidades;
    @Autowired CompetenciaPesoRepository pesos;
    @Autowired @Qualifier("inicializarUnidadesCurriculares") CommandLineRunner carregamento;

    @Test
    void instalacaoLimpaTemUnidadesEPesosECarregarDeNovoNaoDuplicaNemAltera() throws Exception {
        long totalUnidades = unidades.count();
        long totalPesos = pesos.count();
        assertEquals(11, totalUnidades);
        assertTrue(totalPesos >= totalUnidades);
        assertTrue(unidades.findAll().stream()
            .allMatch(unidade -> !pesos.findByCourseUnitId(unidade.getId()).isEmpty()));

        var existente = unidades.findByCode("EI-AED").orElseThrow();
        existente.setName("Nome alterado à mão");
        unidades.save(existente);
        pesos.deleteAll(pesos.findByCourseUnitId(existente.getId()));

        carregamento.run();

        assertEquals(totalUnidades, unidades.count());
        assertEquals("Nome alterado à mão", unidades.findByCode("EI-AED").orElseThrow().getName());
        assertTrue(pesos.findByCourseUnitId(existente.getId()).isEmpty());
    }
}
