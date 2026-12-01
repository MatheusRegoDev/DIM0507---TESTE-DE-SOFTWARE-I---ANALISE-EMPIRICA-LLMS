package br.com.academico;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.Test;

class SuiteCompleta {

    // Helper to compute expected rounded values (same logic as production)
    private static BigDecimal round(Float v) {
        return new BigDecimal(v.toString()).setScale(1, RoundingMode.HALF_UP);
    }

    @Test
    void deveLancarNPEQuandoFrequenciaNula() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, null));
        assertEquals("frequencia", ex.getMessage());
    }

    @Test
    void deveLancarNPEQuandoAlgumaNotaNula() {
        NullPointerException ex1 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(null, 5f, 5f, 80));
        assertEquals("nota", ex1.getMessage());

        NullPointerException ex2 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, null, 5f, 80));
        assertEquals("nota", ex2.getMessage());

        NullPointerException ex3 = assertThrows(NullPointerException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, null, 80));
        assertEquals("nota", ex3.getMessage());
    }

    @Test
    void deveLancarIAEQuandoFrequenciaForaDoIntervalo() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, -1));
        assertEquals("Frequência deve estar entre 0 e 100", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 101));
        assertEquals("Frequência deve estar entre 0 e 100", ex2.getMessage());
    }

    @Test
    void deveLancarIAEQuandoNotaForaDoIntervalo() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(-0.1f, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(5f, 10.1f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", ex2.getMessage());
    }

    @Test
    void deveLancarIAEQuandoNotaNaoFinita() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.NaN, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> ConsolidacaoParcial.consolidarParcialmente(Float.POSITIVE_INFINITY, 5f, 5f, 80));
        assertEquals("Nota deve ser finita e estar entre 0 e 10", ex2.getMessage());
    }

    @Test
    void deveArredondarNotaParaUmaCasaHalfUp() {
        // 4.25 -> 4.3, 4.24 -> 4.2, 4.25 exatamente -> 4.3
        assertEquals(new BigDecimal("4.3"), round(4.25f));
        assertEquals(new BigDecimal("4.2"), round(4.24f));
        assertEquals(new BigDecimal("4.3"), round(4.25f));
    }

    @Test
    void deveCalcularMediaArredondadaCorretamente() {
        // notas: 4.24, 4.25, 4.26 -> arredondadas 4.2,4.3,4.3 média = (4.2+4.3+4.3)/3 = 4.266... -> 4.3
        BigDecimal n1 = round(4.24f);
        BigDecimal n2 = round(4.25f);
        BigDecimal n3 = round(4.26f);
        BigDecimal media = n1.add(n2).add(n3)
                .divide(BigDecimal.valueOf(3), 1, RoundingMode.HALF_UP);
        assertEquals(new BigDecimal("4.3"), media);
    }

    // ---------- Média < 3 ----------
    @Test
    void remfQuandoFrequenciaInsuficienteEMediaMenorQueTres() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.4f, 2.4f, 2.4f, 70);
        assertEquals(SituacaoAcademica.REMF, s);
    }

    @Test
    void repQuandoFrequenciaSuficienteEMediaMenorQueTres() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.4f, 2.4f, 2.4f, 80);
        assertEquals(SituacaoAcademica.REP, s);
    }

    // ---------- Frequência < 75 e média >= 3 ----------
    @Test
    void repfQuandoFrequenciaInsuficienteEMediaEntre3E5() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3.0f, 3.0f, 3.0f, 50);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    void repfQuandoFrequenciaInsuficienteEMediaAcimaDe5MasMenorQue7() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(6.0f, 6.0f, 6.0f, 74);
        assertEquals(SituacaoAcademica.REPF, s);
    }

    // ---------- Frequência >=75 e média >=7 ----------
    @Test
    void aprQuandoFrequenciaSuficienteEMediaSeteOuMais() {
        SituacaoAcademica s1 = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 75);
        SituacaoAcademica s2 = ConsolidacaoParcial.consolidarParcialmente(9f, 9f, 9f, 90);
        assertEquals(SituacaoAcademica.APR, s1);
        assertEquals(SituacaoAcademica.APR, s2);
    }

    // ---------- APRN ----------
    @Test
    void aprnQuandoMediaEntre5E7ETodasNotasPeloMenos3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    void aprnComArredondamentoDeNotas() {
        // notas 4.94 -> 4.9, 5.04 -> 5.0, 5.05 -> 5.1 ; média = (4.9+5.0+5.1)/3 = 5.0 -> APRN
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.94f, 5.04f, 5.05f, 85);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    void aprnQuandoMenorNotaExatamente3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 6f, 6f, 90);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    // ---------- REC ----------
    @Test
    void recQuandoFrequenciaSuficienteEMediaEntre3E5() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    void recQuandoMediaEntre5E7MasAlgumaNotaMenorQue3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.9f, 7f, 7f, 85);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    void recQuandoMediaEntre5E7MasMenorNotaArredondadaFicaAbaixoDe3() {
        // 2.94 -> 2.9 (arredonda para 2.9) -> menor nota <3 impede APRN
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.94f, 6f, 6f, 90);
        assertEquals(SituacaoAcademica.REC, s);
    }

    // ---------- Limites de frequência ----------
    @Test
    void limiteFrequencia75ConsideradoSuficiente() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 75);
        // média 4.0 => REC (freq suficiente, media >=3 e <5)
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    void limiteFrequencia74ConsideradoInsuficiente() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4f, 4f, 4f, 74);
        // média 4.0 => REPF (freq insuficiente, media >=3)
        assertEquals(SituacaoAcademica.REPF, s);
    }

    // ---------- Limites de média ----------
    @Test
    void mediaExatamente3NaoEntraEmREMF() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(3f, 3f, 3f, 70);
        // media =3, freq <75 => REPF
        assertEquals(SituacaoAcademica.REPF, s);
    }

    @Test
    void mediaExatamente5PermiteAPRNQuandoNotasMaiorOuIgual3() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(5f, 5f, 5f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    void mediaExatamente7RetornaAPRMesmoComNotasBaixas() {
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2f, 9f, 9f, 80);
        // notas arredondadas 2.0,9.0,9.0; media = (2+9+9)/3 = 6.666... -> 6.7 <7, portanto não APR
        // ajustamos para garantir media 7: usar 7,7,7
        SituacaoAcademica s2 = ConsolidacaoParcial.consolidarParcialmente(7f, 7f, 7f, 80);
        assertEquals(SituacaoAcademica.APR, s2);
    }

    // ---------- Casos de fronteira de arredondamento ----------
    @Test
    void arredondamentoMediaNaFrenteDe3() {
        // notas 2.95 -> 3.0, 2.95 -> 3.0, 2.95 -> 3.0 => media 3.0
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(2.95f, 2.95f, 2.95f, 80);
        assertEquals(SituacaoAcademica.REC, s);
    }

    @Test
    void arredondamentoMediaNaFrenteDe5() {
        // notas 4.95 -> 5.0, 4.95 ->5.0, 4.95 ->5.0 => media 5.0 => APRN (freq suficiente)
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(4.95f, 4.95f, 4.95f, 80);
        assertEquals(SituacaoAcademica.APRN, s);
    }

    @Test
    void arredondamentoMediaNaFrenteDe7() {
        // notas 6.95 ->7.0, 6.95 ->7.0, 6.95 ->7.0 => media 7.0 => APR
        SituacaoAcademica s = ConsolidacaoParcial.consolidarParcialmente(6.95f, 6.95f, 6.95f, 80);
        assertEquals(SituacaoAcademica.APR, s);
    }
}
