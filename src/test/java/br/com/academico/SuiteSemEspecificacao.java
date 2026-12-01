package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteSemEspecificacao {

    @Test
    @DisplayName("frequencia nula lança NullPointerException")
    void nullFrequencia() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @ParameterizedTest(name = "frequencia {0} lança IllegalArgumentException")
    @CsvSource({ "-1", "101" })
    void frequenciaForaDoIntervalo(int freq) {
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, freq));
    }

    @Test
    void notaNulaPrimeira() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
    }

    @Test
    void notaNulaSegunda() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
    }

    @Test
    void notaNulaTerceira() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
    }

    @ParameterizedTest(name = "nota {0} lança IllegalArgumentException")
    @CsvSource({ "NaN", "Infinity", "-Infinity", "-0.1", "10.1" })
    void notaInvalida(String valor) {
        Float nota = Float.valueOf(valor);
        assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(nota, 5f, 5f, 80));
    }

    @Test
    void notaLimiteInferior() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(0f, 0f, 0f, 80);
        assertEquals(SituacaoAcademica.REP, s);
    }

    @Test
    void notaLimiteSuperior() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("ACA-03: frequência <75 e média <3 => REMF")
    void aca03Remf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 2.94f, 2.94f, 74);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    @Test
    @DisplayName("ACA-05: frequência >=75 e média <3 => REP")
    void aca05Rep() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 2.94f, 2.94f, 75);
        assertEquals(SituacaoAcademica.REP, s);
    }

    @Test
    @DisplayName("ACA-04: frequência <75 e média >=3 => REPF")
    void aca04Repf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 74);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    @DisplayName("ACA-09: frequência >=75 e média entre 3,0 e 4,9 => REC")
    void aca09RecMediaBaixa() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("ACA-06: frequência >=75 e média >=7 => APR")
    void aca06Apr() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("ACA-06: média >=7 mesmo com nota <3")
    void aca06AprMesmoNotaBaixa() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.95f, 9f, 9f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    @Test
    @DisplayName("ACA-07: frequência >=75, média 5-6,9 e todas notas >=3 => APRN")
    void aca07Aprn() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("ACA-07: fronteira menor nota 3,0 permite APRN")
    void aca07AprnFronteiraMenorNota() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 5f, 7f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    @DisplayName("ACA-08: frequência >=75, média 5-6,9 e ao menos uma nota <3 => REC")
    void aca08RecPorNotaBaixa() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("ACA-10: arredondamento HALF_UP nas notas")
    void aca10ArredondamentoNotas() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 2.95f, 3.04f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    @DisplayName("ACA-10: arredondamento HALF_UP na média")
    void aca10ArredondamentoMedia() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 2.94f, 2.95f, 74);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    @Test
    void limiteFrequenciaZero() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 0);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    void limiteFrequenciaSetentaQuatro() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 74);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    void limiteFrequenciaSetentaCinco() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 75);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    void limiteFrequenciaCem() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(10f, 10f, 10f, 100);
        assertEquals(SituacaoAcademica.APR, s);
    }
}
