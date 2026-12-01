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
    void listaValoresNulaDeveLancarNullPointerException() {
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    void listaNaipesNulaDeveLancarNullPointerException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    void elementoValorNuloDeveLancarNullPointerException() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void elementoNaipeNuloDeveLancarNullPointerException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void tamanhoInvalidoMenorQueCincoDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void tamanhoInvalidoMaiorQueCincoDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS, Naipe.OUROS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void cartasRepetidasDeveLancarIllegalArgumentException() {
        List<ValorCarta> valores = List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO);
        List<Naipe> naipes = List.of(Naipe.COPAS, Naipe.COPAS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    void sequenciaRealDoMesmoNaipe() {
        Mao mao = criarMao(
                List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS),
                List.of(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeBaixa() {
        Mao mao = criarMao(
                List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO),
                List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS));
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaDoMesmoNaipeIntermediaria() {
        Mao mao = criarMao(
                List.of(ValorCarta.SEIS, ValorCarta.SETE, ValorCarta.OITO, ValorCarta.NOVE, ValorCarta.DEZ),
                List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS));
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void quadra() {
        Mao mao = criarMao(
                List.of(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.CINCO),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void trincaEPar() {
        Mao mao = criarMao(
                List.of(ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.DAMA, ValorCarta.SEIS, ValorCarta.SEIS),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, mao.classificar());
    }

    @Test
    void cincoDoMesmoNaipeSemSequencia() {
        Mao mao = criarMao(
                List.of(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE, ValorCarta.REI),
                List.of(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS));
        assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void sequenciaComNaipesDiversos() {
        Mao mao = criarMao(
                List.of(ValorCarta.NOVE, ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.SEQUENCIA, mao.classificar());
    }

    @Test
    void trincaSemPar() {
        Mao mao = criarMao(
                List.of(ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.QUATRO, ValorCarta.SEIS, ValorCarta.NOVE),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.TRINCA, mao.classificar());
    }

    @Test
    void doisPares() {
        Mao mao = criarMao(
                List.of(ValorCarta.AS, ValorCarta.AS, ValorCarta.REI, ValorCarta.REI, ValorCarta.SEIS),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.DOIS_PARES, mao.classificar());
    }

    @Test
    void umPar() {
        Mao mao = criarMao(
                List.of(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.DAMA, ValorCarta.REI),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.UM_PAR, mao.classificar());
    }

    @Test
    void cartaAlta() {
        Mao mao = criarMao(
                List.of(ValorCarta.DOIS, ValorCarta.CINCO, ValorCarta.NOVE, ValorCarta.DAMA, ValorCarta.REI),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }

    @Test
    void prioridadeSequenciaRealSobreSequenciaDoMesmoNaipe() {
        Mao mao = criarMao(
                List.of(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA, ValorCarta.REI, ValorCarta.AS),
                List.of(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS));
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void prioridadeQuadraSobreTrincaEPar() {
        Mao mao = criarMao(
                List.of(ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.TRES, ValorCarta.SEIS),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        assertEquals(ClassificacaoMao.QUADRA, mao.classificar());
    }

    @Test
    void prioridadeTrincaEParSobreCincoDoMesmoNaipe() {
        Mao corrected = criarMao(
                List.of(ValorCarta.SETE, ValorCarta.SETE, ValorCarta.SETE, ValorCarta.DAMA, ValorCarta.DAMA),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS));
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, corrected.classificar());
    }

    @Test
    void asBaixoFormandoSequenciaDoMesmoNaipe() {
        Mao mao = criarMao(
                List.of(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO, ValorCarta.CINCO),
                List.of(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS));
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    void asIntermediarioNaoFormaSequencia() {
        Mao mao = criarMao(
                List.of(ValorCarta.NOVE, ValorCarta.REI, ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES),
                List.of(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS));
        // Should not be classified as sequence; highest applicable is UM_PAR? actually no pairs, so CARTA_ALTA
        assertEquals(ClassificacaoMao.CARTA_ALTA, mao.classificar());
    }
}
