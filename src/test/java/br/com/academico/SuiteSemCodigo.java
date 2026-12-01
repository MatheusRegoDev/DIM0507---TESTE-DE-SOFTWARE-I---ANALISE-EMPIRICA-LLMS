package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;

class SuiteSemCodigo {

    // Helper to round like the implementation (HALF_UP, one decimal)
    private static Float round(Float value) {
        return new BigDecimal(value).setScale(1, RoundingMode.HALF_UP).floatValue();
    }

    @Test
    void deveLancarNullPointerExceptionQuandoFrequenciaNula() {
        assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoAlgumaNotaNula() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80)),
                () -> assertThrows(NullPointerException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80))
        );
    }

    @Test
    void deveLancarIllegalArgumentExceptionParaFrequenciaForaDoIntervalo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101))
        );
    }

    @Test
    void deveLancarIllegalArgumentExceptionParaNotaForaDoIntervalo() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(10.1f, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, -1f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 11f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, -5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 15f, 80))
        );
    }

    @Test
    void deveLancarIllegalArgumentExceptionParaNotaNaoFinita() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> ConsolidacaoParcial.consolidarParcialmente(5f, Float.NEGATIVE_INFINITY, 5f, 80))
        );
    }

    @Test
    void mediaArredondadaParaBaixoQuandoMenorQueMeio() {
        // notas 2.34, 2.34, 2.34 -> cada nota arredonda para 2.3, média 2.3
        Float n = 2.34f;
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    void mediaArredondadaParaCimaQuandoMetadeOuMais() {
        // notas 2.35, 2.35, 2.35 -> cada nota 2.4, média 2.4
        Float n = 2.35f;
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(n, n, n, 80);
        assertEquals(SituacaoAcademica.REP, situacao);
    }

    @Test
    void mediaExataNoLimite3() {
        // notas 3.0, 3.0, 3.0 -> média 3.0
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 80);
        assertEquals(SituacaoAcademica.REC, situacao);
    }

    @Test
    void mediaExataNoLimite5ComTodasNotasMaiorOuIgual3() {
        // notas 5.0,5.0,5.0 -> APRN
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, situacao);
    }

    @Test
    void mediaExataNoLimite7() {
        // notas 7.0,7.0,7.0 -> APR
        SituacaoAcademica situacao = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, situacao);
    }

    // REMF
    @Test
    void remfQuandoFrequenciaInsuficienteEMediaMenorQue3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 70);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    // REPF
    @Test
    void repfQuandoFrequenciaInsuficienteEMediaMaiorOuIgual3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    // REP
    @Test
    void repQuandoFrequenciaSuficienteEMediaMenorQue3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 2f, 2f, 80);
        assertEquals(SituacaoAcademica.REP, s);
    }

    // APR
    @Test
    void aprQuandoFrequenciaSuficienteEMediaMaiorOuIgual7() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(8f, 9f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }

    // APRN - média entre 5 e <7 e todas notas >=3
    @Test
    void aprnQuandoMediaEntre5e7ENotasTodasMaiorIgual3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 6f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // APRN - teste de menor nota exatamente 3
    @Test
    void aprnQuandoMenorNotaExatamente3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 6f, 6f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // REC - média entre 3 e <5
    @Test
    void recQuandoMediaEntre3e5EFrequenciaSuficiente() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 4f, 4f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    // REC - média entre 5 e <7 mas alguma nota <3
    @Test
    void recQuandoMediaEntre5e7MasAlgumaNotaMenorQue3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 6f, 6f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    // Frequência exatamente 75% (suficiente)
    @Test
    void frequenciaExatamente75TrataComoSuficiente() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 75);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // Média exatamente 3 com frequência insuficiente -> REPF
    @Test
    void mediaExata3FrequenciaInsuficienteDeveSerRepf() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    // Média exatamente 3 com frequência suficiente -> REC
    @Test
    void mediaExata3FrequenciaSuficienteDeveSerRec() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    // Média exatamente 5 com todas notas >=3 -> APRN
    @Test
    void mediaExata5TodasNotasMaiorIgual3DeveSerAprn() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // Média exatamente 5 com alguma nota <3 -> REC
    @Test
    void mediaExata5AlgumaNotaMenorQue3DeveSerRec() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    // Média exatamente 7 -> APR (prioridade sobre APRN)
    @Test
    void mediaExata7DeveSerAprMesmoComNotasTodasMaiorIgual3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }
}
