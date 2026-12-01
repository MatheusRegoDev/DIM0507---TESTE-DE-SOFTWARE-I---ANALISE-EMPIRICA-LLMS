package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuiteSemAnalise {

    // Helper to compute expected rounded average like the implementation
    private static BigDecimal mediaArredondada(float n1, float n2, float n3) {
        BigDecimal p1 = new BigDecimal(Float.toString(n1)).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p2 = new BigDecimal(Float.toString(n2)).setScale(1, RoundingMode.HALF_UP);
        BigDecimal p3 = new BigDecimal(Float.toString(n3)).setScale(1, RoundingMode.HALF_UP);
        return p1.add(p2).add(p3).divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
    }

    @Test
    void deveLancarNullPointerExceptionQuandoFrequenciaNula() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        assertEquals("frequencia", ex.getMessage());
    }

    @Test
    void deveLancarNullPointerExceptionQuandoNotaNula() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
        assertEquals("nota", ex.getMessage());
    }

    @ParameterizedTest(name = "frequencia={0} fora do intervalo")
    @CsvSource({"-1", "101"})
    void deveLancarIllegalArgumentExceptionParaFrequenciaForaDoIntervalo(int freq) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, freq));
        assertEquals("Frequência deve estar entre 0 e 100", ex.getMessage());
    }

    @ParameterizedTest(name = "nota={0} fora do intervalo ou não finita")
    @CsvSource({
            "-0.1", "10.1", "NaN", "Infinity", "-Infinity"
    })
    void deveLancarIllegalArgumentExceptionParaNotaInvalida(float nota) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(nota, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", ex.getMessage());
    }

    @Test
    void remfQuandoFrequenciaAbaixo75EMediaMenorQue3() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.4f, 2.5f, 2.6f, 70);
        assertEquals(SituacaoAcademica.REMF, situacao);
    }

    @Test
    void repfQuandoFrequenciaAbaixo75EMediaEntre3E7() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(4.0f, 5.0f, 6.0f, 60);
        assertEquals(SituacaoAcademica.REPF, situacao);
    }

    @Test
    void repQuandoFrequenciaAcimaOuIgual75EMediaMenorQue3() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.9f, 2.9f, 2.9f, 80);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    void aprQuandoMediaMaiorOuIgual7EFrequentiaAcima75() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(7.2f, 8.5f, 9.0f, 90);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    void aprnQuandoMediaEntre5E7TodasNotasMinimo3() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(5.0f, 6.0f, 7.0f, 80);
        assertEquals(SituacaoAcademica.APRN, situacao);
    }

    @Test
    void recQuandoMediaEntre3E5MasAlgumaNotaAbaixo3() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(3.0f, 4.0f, 2.9f, 85);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    void recQuandoMediaEntre5E7MasAlgumaNotaAbaixo3() {
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(3.0f, 5.5f, 6.0f, 85);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    void aprQuandoMediaArredondadaAtinge7MesmoComNotasBaixasMasFrequenciaAlta() {
        // notas 6.95, 6.95, 6.95 -> cada nota arredonda para 7.0, média 7.0
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(6.95f, 6.95f, 6.95f, 80);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    @Test
    void aprnQuandoMediaArredondadaEntre5E7EMenorNotaArredondadaIgual3() {
        // notas 2.95 -> 3.0, 5.0, 7.0 -> média 5.0 e menor nota arredondada 3.0 => APRN
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(2.95f, 5.0f, 7.0f, 80);
        assertEquals(SituacaoAcademica.APRN, situacao);
    }

    @ParameterizedTest(name = "media={0} freq={1} => {2}")
    @CsvSource({
            // media < 3
            "2.0, 70, REMF",
            "2.0, 80, REP",
            // media >=3 e <5
            "3.5, 70, REPF",
            "3.5, 80, REC",
            // media >=5 e <7, todas notas >=3
            "5.5, 80, APRN",
            // media >=7
            "7.2, 70, REPF", // freq <75 overrides APR
            "7.2, 80, APR"
    })
    void tabelaDecisaoComValoresCalculados(double mediaInput, int freq, String esperado) {
        // Construir notas que resultem na média desejada após arredondamento.
        // Usaremos notas iguais para simplificar.
        float nota = (float) mediaInput;
        SituacaoAcademica resultado = ConsolidacaoParcial.consolidarParcialmente(nota, nota, nota, freq);
        assertEquals(SituacaoAcademica.valueOf(esperado), resultado);
    }
}
