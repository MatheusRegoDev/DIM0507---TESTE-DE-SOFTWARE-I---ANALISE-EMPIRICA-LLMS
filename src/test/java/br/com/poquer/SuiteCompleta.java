package br.com.poquer;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SuiteCompleta {

    private Mao criarMao(List<ValorCarta> valores, List<Naipe> naipes) {
        return new Mao(valores, naipes);
    }

    @Test
    @DisplayName("Lança NullPointerException quando lista de valores é nula")
    void valoresNula() {
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(null, naipes));
    }

    @Test
    @DisplayName("Lança NullPointerException quando lista de naipes é nula")
    void naipesNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        assertThrows(NullPointerException.class, () -> new Mao(valores, null));
    }

    @Test
    @DisplayName("Lança NullPointerException quando algum elemento da lista de valores é nulo")
    void elementoValorNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, null, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("Lança NullPointerException quando algum elemento da lista de naipes é nulo")
    void elementoNaipeNulo() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, null, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(NullPointerException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("Lança IllegalArgumentException quando tamanho das listas não é 5")
    void tamanhoInvalido() {
        List<ValorCarta> quatro = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO);
        List<Naipe> cinco = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(quatro, cinco));

        List<ValorCarta> cincoValores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> quatroNaipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(cincoValores, quatroNaipes));
    }

    @Test
    @DisplayName("Lança IllegalArgumentException quando há carta duplicada")
    void cartaDuplicada() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.AS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS);
        assertThrows(IllegalArgumentException.class, () -> new Mao(valores, naipes));
    }

    @Test
    @DisplayName("Construtor copia defensivamente as listas")
    void copiaDefensiva() {
        List<ValorCarta> valores = new ArrayList<>(Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES,
                ValorCarta.QUATRO, ValorCarta.CINCO));
        List<Naipe> naipes = new ArrayList<>(Arrays.asList(Naipe.COPAS, Naipe.COPAS, Naipe.COPAS, Naipe.COPAS,
                Naipe.COPAS));
        Mao mao = criarMao(valores, naipes);
        valores.set(0, ValorCarta.REI);
        naipes.set(0, Naipe.OUROS);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, mao.classificar());
    }

    @Test
    @DisplayName("Sequência real do mesmo naipe (10‑J‑Q‑K‑A)")
    void sequenciaRealMesmoNaipe() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.DEZ, ValorCarta.VALETE, ValorCarta.DAMA,
                ValorCarta.REI, ValorCarta.AS);
        List<Naipe> naipes = Arrays.asList(Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS, Naipe.ESPADAS,
                Naipe.ESPADAS);
        assertEquals(ClassificacaoMao.SEQUENCIA_REAL_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Sequência do mesmo naipe (A‑2‑3‑4‑5)")
    void sequenciaMesmoNaipeBaixa() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Quadra")
    void quadra() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.REI, ValorCarta.REI, ValorCarta.REI, ValorCarta.REI,
                ValorCarta.AS);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertEquals(ClassificacaoMao.QUADRA, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Trinca e par (full house)")
    void trincaEPar() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.NOVE, ValorCarta.NOVE, ValorCarta.NOVE,
                ValorCarta.DAMA, ValorCarta.DAMA);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        assertEquals(ClassificacaoMao.TRINCA_E_PAR, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Cinco do mesmo naipe sem sequência")
    void cincoMesmoNaipeSemSequencia() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE,
                ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS, Naipe.OUROS);
        assertEquals(ClassificacaoMao.CINCO_DO_MESMO_NAIPE, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Sequência com naipes mistos")
    void sequenciaMisturada() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.QUATRO, ValorCarta.CINCO, ValorCarta.SEIS,
                ValorCarta.SETE, ValorCarta.OITO);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertEquals(ClassificacaoMao.SEQUENCIA, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Trinca")
    void trinca() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.VALETE, ValorCarta.VALETE, ValorCarta.VALETE,
                ValorCarta.DOIS, ValorCarta.TRES);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.COPAS, Naipe.OUROS);
        assertEquals(ClassificacaoMao.TRINCA, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Dois pares")
    void doisPares() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.CINCO, ValorCarta.CINCO, ValorCarta.NOVE,
                ValorCarta.NOVE, ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertEquals(ClassificacaoMao.DOIS_PARES, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Um par")
    void umPar() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.SEIS, ValorCarta.SEIS, ValorCarta.AS, ValorCarta.DOIS,
                ValorCarta.TRES);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertEquals(ClassificacaoMao.UM_PAR, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Carta alta")
    void cartaAlta() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.SEIS, ValorCarta.NOVE,
                ValorCarta.REI);
        List<Naipe> naipes = Arrays.asList(Naipe.COPAS, Naipe.OUROS, Naipe.PAUS, Naipe.ESPADAS, Naipe.COPAS);
        assertEquals(ClassificacaoMao.CARTA_ALTA, criarMao(valores, naipes).classificar());
    }

    @Test
    @DisplayName("Classificação permanece após reordenação preservando pares")
    void reordenacaoMantemClassificacao() {
        List<ValorCarta> valores = Arrays.asList(ValorCarta.AS, ValorCarta.DOIS, ValorCarta.TRES, ValorCarta.QUATRO,
                ValorCarta.CINCO);
        List<Naipe> naipes = Arrays.asList(Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS, Naipe.PAUS);
        Mao original = criarMao(valores, naipes);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, original.classificar());

        List<Integer> indices = Arrays.asList(0, 1, 2, 3, 4);
        Collections.shuffle(indices);
        List<ValorCarta> valoresEmbaralhados = new ArrayList<>();
        List<Naipe> naipesEmbaralhados = new ArrayList<>();
        for (int i : indices) {
            valoresEmbaralhados.add(valores.get(i));
            naipesEmbaralhados.add(naipes.get(i));
        }
        Mao embaralhada = criarMao(valoresEmbaralhados, naipesEmbaralhados);
        assertEquals(ClassificacaoMao.SEQUENCIA_DO_MESMO_NAIPE, embaralhada.classificar());
    }
}
