package br.com.poquer;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemCodigo {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Test
    void deveLancarNullPointerExceptionQuandoValoresNulo() {
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoNaipesNulo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoAlgumValorNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarNullPointerExceptionQuandoAlgumNaipeNulo() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoTamanhoDiferenteDeCinco() {
        List<ValorCarta> quatro = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> cinco = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(quatro, cinco));

        List<ValorCarta> cincoValores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> quatroNaipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(cincoValores, quatroNaipes));
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoParCartaRepetido() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void deveCriarInstanciaQuandoEntradasValidas() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertDoesNotThrow(() -> criarMao(valores, naipes));
    }

    @Test
    void sequenciaRealDoMesmoNaipe() {
        List<ValorCarta> valores = List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeBaixa() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeIntermediaria() {
        List<ValorCarta> valores = List.of(ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO, ValorCarta.NOVE, ValorCarta.DEZ);
        List<Naipe> naipes = List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void quadra() {
        List<ValorCarta> valores = List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void trincaEPar() {
        List<ValorCarta> valores = List.of(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.SEIS, ValorCarta.SEIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
    }

    @Test
    void cincoDoMesmoNaipeSemSequencia() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaComNaipesMisturados() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void trinca() {
        List<ValorCarta> valores = List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.AS, ValorCarta.SEIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
    }

    @Test
    void doisPares() {
        List<ValorCarta> valores = List.of(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.AS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }

    @Test
    void umPar() {
        List<ValorCarta> valores = List.of(ValorCarta.SETE, ValorCarta.SETE, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
    }

    @Test
    void cartaAlta() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.CINCO, ValorCarta.SETE, ValorCarta.NOVE);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    @Test
    void ordemDosParesMantemClassificacao() {
        List<ValorCarta> valores = List.of(ValorCarta.NOVE, ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.AS, ValorCarta.NOVE);
        List<Naipe> naipes = List.of(Naipe.ESPADAS, Naipe.COPAS, Naipe.OUROS, Naipe.COPAS, Naipe.PAUS);
        Mao mao = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }
}
