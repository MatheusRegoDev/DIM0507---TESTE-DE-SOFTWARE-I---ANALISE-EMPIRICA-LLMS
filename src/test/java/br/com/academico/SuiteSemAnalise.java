package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteSemAnalise {

    private static BigDecimal mediaArredondada(Float n1, Float n2, Float n3) {
        BigDecimal p1 = new BigDecimal(n1.toString()).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p2 = new BigDecimal(n2.toString()).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p3 = new BigDecimal(n3.toString()).setScale(1, RoundingMode.HALF_UP);
        return p1.add(p2).add(p3)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
    }

    @Test
    @DisplayName("REMF: frequência < 75 e média < 3")
    void testRemf() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.4f, 2.5f, 2.6f, 70);
        assertEquals(SituacaoAcademica.REMF, situacao);
        assertTrue(mediaArredondada(2.4f, 2.5f, 2.6f).compareTo(BigDecimal.valueOf(3)) < 0);
    }

    @Test
    @DisplayName("REPF: frequência < 75 e média >= 3")
    void testRepf() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(3.0f, 3.2f, 3.4f, 60);
        assertEquals(SituacaoAcademica.REPF, situacao);
        assertTrue(mediaArredondada(3.0f, 3.2f, 3.4f).compareTo(BigDecimal.valueOf(3)) >= 0);
    }

    @Test
    @DisplayName("REP: frequência >= 75 e média < 3")
    void testRep() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.0f, 2.1f, 2.2f, 80);
        assertEquals(SituacaoAcademica.REP, situacao);
        assertTrue(mediaArredondada(2.0f, 2.1f, 2.2f).compareTo(BigDecimal.valueOf(3)) < 0);
    }

    @Test
    @DisplayName("APR: frequência >= 75 e média >= 7")
    void testApr() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(7.5f, 8.0f, 9.2f, 90);
        assertEquals(SituacaoAcademica.APR, situacao);
        assertTrue(mediaArredondada(7.5f, 8.0f, 9.2f).compareTo(BigDecimal.valueOf(7)) >= 0);
    }

    @Test
    @DisplayName("APRN: frequência >= 75, média entre 5 e <7, todas notas >= 3")
    void testAprn() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(5.0f, 5.5f, 6.0f, 85);
        assertEquals(SituacaoAcademica.APRN, situacao);
        BigDecimal media = mediaArredondada(5.0f, 5.5f, 6.0f);
        assertTrue(media.compareTo(BigDecimal.valueOf(5)) >= 0 && media.compareTo(BigDecimal.valueOf(7)) < 0);
        assertTrue(new BigDecimal("5.0").compareTo(BigDecimal.valueOf(3)) >= 0);
    }

    @Test
    @DisplayName("REC: frequência >= 75, média >=3, mas não atende APR nem APRN")
    void testRec() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(4.0f, 4.5f, 5.0f, 80);
        assertEquals(SituacaoAcademica.REC, situacao);
        BigDecimal media = mediaArredondada(4.0f, 4.5f, 5.0f);
        assertTrue(media.compareTo(BigDecimal.valueOf(3)) >= 0);
        assertFalse(media.compareTo(BigDecimal.valueOf(7)) >= 0);
        assertTrue(media.compareTo(BigDecimal.valueOf(5)) < 0 || new BigDecimal("4.0").compareTo(BigDecimal.valueOf(3)) < 0);
    }

    @Test
    @DisplayName("Frequência nula lança NullPointerException")
    void testFrequenciaNula() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("Nota nula lança NullPointerException")
    void testNotaNula() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
    }

    @ParameterizedTest(name = "Frequência fora do intervalo [{0}] lança IllegalArgumentException")
    @CsvSource({"-1", "101"})
    void testFrequenciaForaDoIntervalo(int freq) {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, freq));
    }

    @ParameterizedTest(name = "Nota fora do intervalo [{0}] lança IllegalArgumentException")
    @CsvSource({"-0.1", "10.1", "NaN", "Infinity", "-Infinity"})
    void testNotaForaDoIntervalo(String valor) {
        Float nota = Float.valueOf(valor);
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(nota, 5f, 5f, 80));
    }

    @Test
    @DisplayName("Arredondamento correto das notas")
    void testArredondamentoNotas() {
        Float n1 = 7.25f;
        Float n2 = 7.24f;
        Float n3 = 7.25f;
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        assertEquals(SituacaoAcademica.APR, situacao);
    }
}
