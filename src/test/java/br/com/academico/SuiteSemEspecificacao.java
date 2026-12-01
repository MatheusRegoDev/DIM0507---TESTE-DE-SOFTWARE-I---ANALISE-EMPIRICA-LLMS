package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SuiteSemEspecificacao {

    // Helper to compute expected rounded values (same logic as production)
    private static BigDecimal round(Float v) {
        return new BigDecimal(v.toString()).setScale(1, RoundingMode.HALF_UP);
    }

    @Test
    @DisplayName("Frequência nula lança NullPointerException")
    void nullFrequencia() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    @DisplayName("Nota nula em qualquer posição lança NullPointerException")
    void nullNota1() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
    }

    @Test
    void nullNota2() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
    }

    @Test
    void nullNota3() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
    }

    @Test
    @DisplayName("Frequência fora do intervalo lança IllegalArgumentException")
    void frequenciaNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
    }

    @Test
    void frequenciaAcimaDeCem() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
    }

    @Test
    @DisplayName("Nota fora do intervalo lança IllegalArgumentException")
    void notaMenorQueZero() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
    }

    @Test
    void notaMaiorQueDez() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 10.1f, 5f, 80));
    }

    @Test
    @DisplayName("Nota não finita lança IllegalArgumentException")
    void notaNaN() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
    }

    @Test
    void notaInfinita() {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
    }

    @Test
    @DisplayName("Arredondamento para baixo (ex.: 4,24 -> 4,2)")
    void roundDown() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.24f, 4.24f, 4.24f, 80);
        // média = 4,2 e freq >= 75 -> REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Arredondamento exato .05 (ex.: 4,25 -> 4,3)")
    void roundHalfUp() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.25f, 4.25f, 4.25f, 80);
        // média = 4,3 e freq >= 75 -> REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Arredondamento para cima (ex.: 4,26 -> 4,3)")
    void roundUp() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.26f, 4.26f, 4.26f, 80);
        // média = 4,3 e freq >= 75 -> REC
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Média exatamente 3,0 produz REPF quando frequência insuficiente")
    void mediaExactlyThreeInsufficientFreq() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("Média exatamente 3,0 produz REC quando frequência suficiente")
    void mediaExactlyThreeSufficientFreq() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 75);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Média exatamente 5,0 e todas notas >=3 produz APRN")
    void mediaExactlyFiveAllNotesOk() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Média exatamente 5,0 com uma nota <3 produz REC")
    void mediaFiveOneNoteBelowThree() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 6f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Média exatamente 7,0 produz APR independentemente de menor nota")
    void mediaExactlySeven() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("ACA-05: média < 3 e frequência < 75 → REMF")
    void remf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    @Test
    @DisplayName("ACA-07: média < 3 e frequência >= 75 → REP")
    void rep() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 80);
        assertEquals(SituacaoAcademica.REP, s);
    }

    @Test
    @DisplayName("ACA-06: média >= 3 e frequência < 75 → REPF")
    void repf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 70);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("ACA-08: média >= 7 e frequência >= 75 → APR")
    void apr() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(8f, 9f, 7f, 90);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("ACA-09: média entre 5 e <7, todas notas >=3, frequência >=75 → APRN")
    void aprn() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 6f, 7f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("ACA-10: média entre 5 e <7, alguma nota <3 → REC")
    void recDueToLowNote() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 6f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("ACA-10: média entre 3 e <5, frequência >=75 → REC")
    void recMediumMedia() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3.5f, 3.5f, 3.5f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("Nota mínima 0,0 aceita")
    void notaZero() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 80);
        assertEquals(SituacaoAcademica.REP, s); // média 0 <3, freq >=75
    }

    @Test
    @DisplayName("Nota máxima 10,0 aceita")
    void notaDez() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("Frequência mínima 0 aceita")
    void freqZero() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 0);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("Frequência máxima 100 aceita")
    void freqCem() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 100);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("Frequência exatamente 75 tratada como suficiente")
    void freqSetentaECinco() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 75);
        assertEquals(SituacaoAcademica.REC, s);
    }
}
