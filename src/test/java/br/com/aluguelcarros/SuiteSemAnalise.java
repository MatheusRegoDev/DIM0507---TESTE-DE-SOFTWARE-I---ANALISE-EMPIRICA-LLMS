package br.com.aluguelcarros;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemAnalise {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();

    @Test
    void deveLancarNullPointerExceptionQuandoCategoriaNula() {
        Executable exec = () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void deveLancarNullPointerExceptionQuandoNivelNulo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void deveLancarNullPointerExceptionQuandoSeguroNulo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoNumeroDiariasZero() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoQuilometrosNegativo() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void deveLancarIllegalArgumentExceptionQuandoHorasAtrasoNegativas() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @ParameterizedTest(name = "[{index}] {0} diárias, categoria {1}, desconto duração {2}")
    @CsvSource({
            "1, ECONOMICO, 120.00",
            "2, INTERMEDIARIO, 360.00",
            "3, ECONOMICO, 342.00",
            "6, SUV, 1596.00",
            "7, INTERMEDIARIO, 1134.00",
            "14, ECONOMICO, 1512.00",
            "15, SUV, 3570.00",
            "20, ECONOMICO, 2040.00"
    })
    void calculaValorDiariasComDescontoDuracao(int diarias, CategoriaVeiculo categoria, String esperado) {
        BigDecimal total = calculadora.calcularCustoLocacao(
                categoria,
                NivelCliente.COMUM,
                diarias,
                0,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal(esperado).setScale(2), total);
    }

    @Test
    void aplicaDescontoFidelidadePrataQuandoElegivel() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.PRATA,
                8,
                0,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("820.80"), total);
    }

    @Test
    void naoAplicaDescontoFidelidadeQuandoClienteTemAtrasoAnterior() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.PRATA,
                8,
                0,
                0,
                TipoSeguro.SEM_SEGURO,
                true);
        assertEquals(new BigDecimal("1296.00"), total);
    }

    @Test
    void aplicaDescontoFidelidadeOuroAPartirDe5Diarias() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.OURO,
                5,
                0,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("1197.00"), total);
    }

    @Test
    void semExcedenteQuandoDentroDaFranquia() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM,
                3,
                250,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("342.00"), total);
    }

    @Test
    void tarifaAte100KmExcedente() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.COMUM,
                2,
                250,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("400.00"), total);
    }

    @Test
    void tarifa101A300KmExcedente() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.COMUM,
                1,
                250,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("430.00"), total);
    }

    @Test
    void tarifaAcimaDe300KmExcedente() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM,
                3,
                800,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("1092.00"), total);
    }

    @Test
    void semSeguroNaoAdicionaValor() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.COMUM,
                1,
                0,
                0,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("180.00"), total);
    }

    @Test
    void seguroBasicoAdicionaValorPorDiaria() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM,
                2,
                0,
                0,
                TipoSeguro.BASICO,
                false);
        assertEquals(new BigDecimal("290.00"), total);
    }

    @Test
    void seguroCompletoAdicionaValorPorDiaria() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.COMUM,
                4,
                0,
                0,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(new BigDecimal("1244.00"), total);
    }

    @Test
    void atrasoAteUmaHoraIsento() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.COMUM,
                1,
                0,
                1,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("120.00"), total);
    }

    @Test
    void atrasoEntre2E3HorasCobra20PorHoraDaDiaria() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.COMUM,
                1,
                0,
                2,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("252.00"), total);
    }

    @Test
    void atrasoAcimaDe3HorasCobraUmaDiariaInteira() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.COMUM,
                1,
                0,
                5,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("560.00"), total);
    }

    @Test
    void combinacaoAtrasoComDescontoFidelidade() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.OURO,
                5,
                0,
                4,
                TipoSeguro.SEM_SEGURO,
                false);
        assertEquals(new BigDecimal("633.00"), total);
    }

    @Test
    void exemploComplexo() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.PRATA,
                10,
                1500,
                3,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(new BigDecimal("3762.00"), total);
    }
}
