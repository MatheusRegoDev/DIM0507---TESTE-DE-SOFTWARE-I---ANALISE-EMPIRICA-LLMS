package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemEspecificacao {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    /* ---------- Validações de argumentos nulos ---------- */
    @Test
    @DisplayName("NullPointerException quando categoria é nula")
    void nullCategoria() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("NullPointerException quando nivelCliente é nulo")
    void nullNivelCliente() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @Test
    @DisplayName("NullPointerException quando tipoSeguro é nulo")
    void nullTipoSeguro() {
        assertThrows(NullPointerException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false));
    }

    /* ---------- Validações numéricas ---------- */
    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    @DisplayName("IllegalArgumentException quando número de diárias <= 0")
    void numeroDiariasInvalido(int diarias) {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, diarias, 0, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -100})
    @DisplayName("IllegalArgumentException quando quilometragem negativa")
    void quilometragemNegativa(int km) {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, km, 0, TipoSeguro.SEM_SEGURO, false));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -5})
    @DisplayName("IllegalArgumentException quando horas de atraso negativas")
    void atrasoNegativo(int horas) {
        assertThrows(IllegalArgumentException.class,
                () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, horas, TipoSeguro.SEM_SEGURO, false));
    }

    /* ---------- Desconto por duração ---------- */
    @Test
    @DisplayName("Desconto 0% para 2 diárias")
    void descontoDuracao2Diarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    @Test
    @DisplayName("Desconto 5% para 3 diárias")
    void descontoDuracao3Diarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("513.00"), total);
    }

    @Test
    @DisplayName("Desconto 10% para 7 diárias")
    void descontoDuracao7Diarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1764.00"), total);
    }

    @Test
    @DisplayName("Desconto 15% para 15 diárias")
    void descontoDuracao15Diarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("1530.00"), total);
    }

    /* ---------- Desconto de fidelidade ---------- */
    @Test
    @DisplayName("Fidelidade PRATA 5% quando >=7 diárias e sem atraso anterior")
    void fidelidadePrataElegivel() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("718.20"), total);
    }

    @Test
    @DisplayName("Fidelidade PRATA não aplicada quando diárias <7")
    void fidelidadePrataInvalidaDiarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 6, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("684.00"), total);
    }

    @Test
    @DisplayName("Fidelidade PRATA não aplicada quando há atraso anterior")
    void fidelidadePrataAtrasoAnterior() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(new BigDecimal("756.00"), total);
    }

    @Test
    @DisplayName("Fidelidade OURO 10% quando >=5 diárias e sem atraso anterior")
    void fidelidadeOuroElegivel() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("769.50"), total);
    }

    @Test
    @DisplayName("Fidelidade OURO não aplicada quando diárias <5")
    void fidelidadeOuroInvalidaDiarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("684.00"), total);
    }

    @Test
    @DisplayName("Fidelidade OURO não aplicada quando há atraso anterior")
    void fidelidadeOuroAtrasoAnterior() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(new BigDecimal("855.00"), total);
    }

    /* ---------- Tarifa de quilometragem ---------- */
    @Test
    @DisplayName("Sem custo de km dentro da franquia")
    void kmDentroFranquia() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 300, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("342.00"), total);
    }

    @Test
    @DisplayName("Tarifa 0,80 para 1 km excedente")
    void kmExcedente80() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 201, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.80"), total);
    }

    @Test
    @DisplayName("Tarifa 1,00 para 150 km excedente")
    void kmExcedente100() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 350, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("510.00"), total);
    }

    @Test
    @DisplayName("Tarifa 1,50 para 400 km excedente")
    void kmExcedente150() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 500, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("880.00"), total);
    }

    /* ---------- Seguro ---------- */
    @ParameterizedTest
    @EnumSource(TipoSeguro.class)
    @DisplayName("Cálculo correto do custo de seguro")
    void custoSeguro(TipoSeguro seguro) {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0, seguro, false);
        BigDecimal base = new BigDecimal("240.00");
        BigDecimal seguroValor;
        switch (seguro) {
            case SEM_SEGURO:
                seguroValor = BigDecimal.ZERO;
                break;
            case BASICO:
                seguroValor = new BigDecimal("50.00");
                break;
            default:
                seguroValor = new BigDecimal("90.00");
                break;
        }
        assertEquals(base.add(seguroValor).setScale(2, RoundingMode.HALF_UP), total);
    }

    /* ---------- Atraso ---------- */
    @Test
    @DisplayName("Sem custo de atraso para 0 hora")
    void atrasoZeroHoras() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("Sem custo de atraso para 1 hora")
    void atrasoUmaHora() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    @DisplayName("Custo atraso 20% da diária por hora para 2 horas")
    void atrasoDuasHoras() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("168.00"), total);
    }

    @Test
    @DisplayName("Custo atraso 20% da diária por hora para 3 horas")
    void atrasoTresHoras() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("192.00"), total);
    }

    @Test
    @DisplayName("Custo atraso diária completa para 4 horas")
    void atrasoQuatroHoras() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    @Test
    @DisplayName("Custo atraso diária completa para 10 horas")
    void atrasoDezHoras() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 10, TipoSeguro.SEM_SEGURO, false);
        assertEquals(new BigDecimal("240.00"), total);
    }

    /* ---------- Escala e arredondamento ---------- */
    @Test
    @DisplayName("Resultado tem escala 2 e arredondamento HALF_UP")
    void escalaEArredondamento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 101, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(2, total.scale());
        assertEquals(new BigDecimal("120.80"), total);
    }

    /* ---------- Combinação complexa (todos os componentes) ---------- */
    @Test
    @DisplayName("Cálculo completo com todos os fatores")
    void calculoCompleto() {
        BigDecimal total = calc.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.OURO,
                8,
                950,
                3,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(new BigDecimal("2492.40"), total);
    }
}
