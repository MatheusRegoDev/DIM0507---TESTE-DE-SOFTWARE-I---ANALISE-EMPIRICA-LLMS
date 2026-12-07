package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    private Float roundHalfUp(Float value) {
        return new BigDecimal(value).setScale(1, RoundingMode.HALF_UP).floatValue();
    }

    private SituacaoAcademica consolidar(Float n1, Float n2, Float n3, Integer freq) {
        return ConsolidacaoParcial.consolidarParcialmente(n1, n2, n3, freq);
    }

    @Test
    void nota1NulaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> consolidar(null, 5f, 5f, 80));
    }

    @Test
    void nota2NulaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> consolidar(5f, null, 5f, 80));
    }

    @Test
    void nota3NulaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> consolidar(5f, 5f, null, 80));
    }

    @Test
    void frequenciaNulaDeveLancarNPE() {
        assertThrows(NullPointerException.class,
                () -> consolidar(5f, 5f, 5f, null));
    }

    @Test
    void notaMenorQueZeroDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(-0.1f, 5f, 5f, 80));
    }

    @Test
    void notaMaiorQueDezDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(10.1f, 5f, 5f, 80));
    }

    @Test
    void notaNaNDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(Float.NaN, 5f, 5f, 80));
    }

    @Test
    void notaPosInfinityDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(Float.POSITIVE_INFINITY, 5f, 5f, 80));
    }

    @Test
    void notaNegInfinityDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(Float.NEGATIVE_INFINITY, 5f, 5f, 80));
    }

    @Test
    void frequenciaNegativaDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(5f, 5f, 5f, -1));
    }

    @Test
    void frequenciaMaiorQueCemDeveLancarIAE() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(5f, 5f, 5f, 101));
    }

    @Test
    @DisplayName("Frequência insuficiente e média >= 3 deve retornar REPF")
    void deveRetornarREPF() {
        SituacaoAcademica situacao = consolidar(3f, 3f, 3f, 74);
        assertEquals(SituacaoAcademica.REPF, situacao);
    }

    @Test
    @DisplayName("Frequência insuficiente e média < 3 deve retornar REMF")
    void deveRetornarREMF() {
        SituacaoAcademica situacao = consolidar(2.9f, 2.9f, 2.9f, 50);
        assertEquals(SituacaoAcademica.REMF, situacao);
    }

    @Test
    @DisplayName("Frequência suficiente e média < 3 deve retornar REP")
    void deveRetornarREP() {
        SituacaoAcademica situacao = consolidar(2.9f, 2.9f, 2.9f, 75);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    @DisplayName("Média >= 7 e frequência suficiente deve retornar APR")
    void deveRetornarAPR_Media7() {
        SituacaoAcademica situacao = consolidar(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    @DisplayName("Média >= 7 com nota individual <3 ainda APR")
    void deveRetornarAPR_NotaBaixaMasMediaAlta() {
        SituacaoAcademica situacao = consolidar(2.94f, 9f, 9f, 90);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    @DisplayName("Média entre 5 e 6,9 e todas notas >=3 deve retornar APRN")
    void deveRetornarAPRN_TodasNotasAcimaDe3() {
        SituacaoAcademica situacao = consolidar(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, situacao);
    }

    @Test
    @DisplayName("Média 6,9 com menor nota exatamente 3,0 deve retornar APRN")
    void deveRetornarAPRN_Media69MenorNota3() {
        SituacaoAcademica situacao = consolidar(3f, 7f, 7f, 85);
        assertEquals(SituacaoAcademica.APRN, situacao);
    }

    @Test
    @DisplayName("Média entre 5 e 6,9 e ao menos uma nota <3 deve retornar REC")
    void deveRetornarREC_NotaMenorQue3() {
        SituacaoAcademica situacao = consolidar(2.94f, 8f, 8f, 90);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    @DisplayName("Frequência suficiente e média entre 3 e 4,9 deve retornar REC")
    void deveRetornarREC_MediaEntre3e4_9() {
        SituacaoAcademica situacao = consolidar(3f, 3f, 4f, 80);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    @DisplayName("Arredondamento de notas e média usando HALF_UP")
    void deveArredondarCorretamente() {
        SituacaoAcademica situacao = consolidar(2.94f, 2.95f, 4.95f, 80);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    @DisplayName("Frequência exatamente 74 com média <3 → REMF")
    void limiteFrequencia74_REMF() {
        SituacaoAcademica situacao = consolidar(2f, 2f, 2f, 74);
        assertEquals(SituacaoAcademica.REMF, situacao);
    }

    @Test
    @DisplayName("Frequência exatamente 75 com média <3 → REP")
    void limiteFrequencia75_REP() {
        SituacaoAcademica situacao = consolidar(2f, 2f, 2f, 75);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    @DisplayName("Frequência exatamente 0 e média alta → REPF")
    void frequenciaZero_REPF() {
        SituacaoAcademica situacao = consolidar(9f, 9f, 9f, 0);
        assertEquals(SituacaoAcademica.REPF, situacao);
    }

    @Test
    @DisplayName("Frequência exatamente 100 e média alta → APR")
    void frequenciaCem_APR() {
        SituacaoAcademica situacao = consolidar(8f, 8f, 8f, 100);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    @DisplayName("Nota mínima 0,0 e frequência suficiente → REP (media <3)")
    void notaZero_REP() {
        SituacaoAcademica situacao = consolidar(0f, 0f, 0f, 80);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    @DisplayName("Nota máxima 10,0 e frequência suficiente → APR")
    void notaDez_APR() {
        SituacaoAcademica situacao = consolidar(10f, 10f, 10f, 80);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    @DisplayName("Caminho curto-circuito: frequência fora do intervalo negativo")
    void caminhoCurtoCircuitoFrequenciaNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(5f, 5f, 5f, -5));
    }

    @Test
    @DisplayName("Caminho curto-circuito: nota fora do intervalo >10")
    void caminhoCurtoCircuitoNotaMaiorQueDez() {
        assertThrows(IllegalArgumentException.class,
                () -> consolidar(11f, 5f, 5f, 80));
    }
}
