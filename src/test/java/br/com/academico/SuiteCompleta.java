package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteCompleta {

    private static BigDecimal round(Float v) {
        return new BigDecimal(v.toString()).setScale(1, RoundingMode.HALF_UP);
    }

    @Test
    @DisplayName("NullPointerException when frequência is null")
    void nullFrequencia() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("NullPointerException when nota1 is null")
    void nullNota1() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
    }

    @Test
    @DisplayName("NullPointerException when nota2 is null")
    void nullNota2() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
    }

    @Test
    @DisplayName("NullPointerException when nota3 is null")
    void nullNota3() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
    }

    @ParameterizedTest(name = "Frequência fora do intervalo: {0}")
    @CsvSource({ "-1", "101" })
    void frequenciaForaDoIntervalo(int freq) {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, freq));
    }

    @ParameterizedTest(name = "Nota inválida: {0}")
    @CsvSource({
            "-0.1", "10.1",
            "NaN", "Infinity", "-Infinity"
    })
    void notaInvalida(String notaStr) {
        Float nota = Float.valueOf(notaStr);
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(nota, 5f, 5f, 80));
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, nota, 5f, 80));
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, nota, 80));
    }

    @Test
    @DisplayName("REMF when frequência <75 and média <3")
    void remfCasoBasico() {
        Float n1 = 2.94f, n2 = 2.94f, n3 = 2.94f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 74);
        assertEquals(SituacaoAcademica.REMF, result);
    }

    @Test
    @DisplayName("REPF when frequência <75 and média >=3")
    void repfCasoBasico() {
        Float n = 3.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 50);
        assertEquals(SituacaoAcademica.REPF, result);
    }

    @Test
    @DisplayName("REP when frequência >=75 and média <3")
    void repCasoBasico() {
        Float n = 2.94f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 75);
        assertEquals(SituacaoAcademica.REP, result);
    }

    @Test
    @DisplayName("APR when frequência >=75 and média >=7")
    void aprCasoBasico() {
        Float n = 7.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        assertEquals(SituacaoAcademica.APR, result);
    }

    @Test
    @DisplayName("APR when média >=7 even with a note below 3")
    void aprMesmoComNotaBaixa() {
        Float n1 = 9.0f, n2 = 9.0f, n3 = 5.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 90);
        assertEquals(SituacaoAcademica.APR, result);
    }

    @Test
    @DisplayName("APRN when média in [5,6.9] and all notes >=3")
    void aprnCasoBasico() {
        Float n = 5.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        assertEquals(SituacaoAcademica.APRN, result);
    }

    @Test
    @DisplayName("APRN on boundary media 5,0 with smallest note exactly 3,0")
    void aprnMedia5MenorNota3() {
        Float n1 = 3.0f, n2 = 5.0f, n3 = 7.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 85);
        assertEquals(SituacaoAcademica.APRN, result);
    }

    @Test
    @DisplayName("REC when média in [5,6.9] but a note <3")
    void recNotaBaixaComMediaAdequada() {
        Float n1 = 2.94f, n2 = 6.0f, n3 = 6.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        assertEquals(SituacaoAcademica.REC, result);
    }

    @Test
    @DisplayName("REC when média in [3,4.9] and frequência >=75")
    void recMediaEntre3e4_9() {
        Float n1 = 3.0f, n2 = 3.0f, n3 = 4.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 90);
        assertEquals(SituacaoAcademica.REC, result);
    }

    @Test
    @DisplayName("Rounding up note 2,95 to 3,0 changes decision from REC to REPF")
    void roundingNotaAumentaMedia() {
        Float n1 = 2.95f, n2 = 3.0f, n3 = 3.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 70);
        assertEquals(SituacaoAcademica.REPF, result);
    }

    @Test
    @DisplayName("Rounding down note 2,94 to 2,9 keeps media below 3")
    void roundingNotaDesceMedia() {
        Float n = 2.94f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        assertEquals(SituacaoAcademica.REP, result);
    }

    @Test
    @DisplayName("Rounding of media at 4,95 becomes 5,0 triggering APRN/REC logic")
    void roundingMediaPara5() {
        Float n1 = 4.95f, n2 = 5.0f, n3 = 5.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        assertEquals(SituacaoAcademica.APRN, result);
    }

    @Test
    @DisplayName("Frequência zero still respects media logic")
    void frequenciaZeroMediaAlta() {
        Float n = 9.9f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 0);
        assertEquals(SituacaoAcademica.REPF, result);
    }

    @Test
    @DisplayName("Frequência 100 with media exactly 7,0 yields APR")
    void frequencia100Media7() {
        Float n = 7.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 100);
        assertEquals(SituacaoAcademica.APR, result);
    }

    @Test
    @DisplayName("Notas extremas 0,0 and 10,0 produce correct media and decision")
    void notasExtremas() {
        Float n1 = 0.0f, n2 = 10.0f, n3 = 5.0f;
        SituacaoAcademica result = ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, 80);
        assertEquals(SituacaoAcademica.REC, result);
    }
}
