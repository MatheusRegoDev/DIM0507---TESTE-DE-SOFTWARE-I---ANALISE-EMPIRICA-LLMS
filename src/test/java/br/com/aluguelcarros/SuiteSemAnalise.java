package br.com.aluguelcarros;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SuiteSemAnalise {

    private final CalculadoraCustoLocacao calculadora = new CalculadoraCustoLocacao();


    @Test
    void categoriaNulaLancaNullPointerException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        NullPointerException ex = assertThrows(NullPointerException.class, exec);
        assertEquals("Argumentos não podem ser nulos", ex.getMessage());
    }

    @Test
    void nivelClienteNuloLancaNullPointerException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        NullPointerException ex = assertThrows(NullPointerException.class, exec);
        assertEquals("Argumentos não podem ser nulos", ex.getMessage());
    }

    @Test
    void tipoSeguroNuloLancaNullPointerException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false);
        NullPointerException ex = assertThrows(NullPointerException.class, exec);
        assertEquals("Argumentos não podem ser nulos", ex.getMessage());
    }


    @Test
    void numeroDiariasZeroLancaIllegalArgumentException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertEquals("Número de diárias deve ser maior que zero", ex.getMessage());
    }

    @Test
    void quilometragemNegativaLancaIllegalArgumentException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -10, 0, TipoSeguro.SEM_SEGURO, false);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertEquals("Quilometragem rodada não pode ser negativa", ex.getMessage());
    }

    @Test
    void horasAtrasoNegativasLancaIllegalArgumentException() {
        Executable exec = () -> calculadora.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -5, TipoSeguro.SEM_SEGURO, false);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, exec);
        assertEquals("Horas de atraso não podem ser negativas", ex.getMessage());
    }


    static Stream<Arguments> provideScenarios() {
        return Stream.of(
                // sem descontos, sem quilometragem excedente, sem seguro, sem atraso
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 100, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("120.00")),
                // desconto de duração 5% (3 diárias), sem fidelidade, sem km excedente
                Arguments.of(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 3, 300, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("513.00")), // 180*3=540; 5% =27; 540-27=513
                // desconto de duração 10% (8 diárias) + fidelidade prata 5%
                Arguments.of(CategoriaVeiculo.SUV, NivelCliente.PRATA, 8, 800, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("1915.20")), // cálculo explained below
                // desconto de duração 15% (15 diárias) + fidelidade ouro 10%
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.OURO, 15, 1500, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("1377.00")), // 1800 - 15% = 1530; fidelidade ouro 10% = 153 => 1377
                // quilometragem excedente até 100 km (tarifa 0.80)
                Arguments.of(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 250, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("400.00")), // 180*2=360; sem desconto; franquia=200; excedente=50*0.80=40; total=400
                // quilometragem excedente 150 km (tarifa 1.00)
                Arguments.of(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 400, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("560.00")), // excedente=200*1.00=200; total=560
                // quilometragem excedente >300 km (tarifa 1.50)
                Arguments.of(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 800, 0, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("1260.00")), // excedente=600*1.50=900; base 360 + 900 = 1260
                // seguro básico
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 100, 0, TipoSeguro.BASICO, false,
                        new BigDecimal("145.00")), // 120 + 25
                // seguro completo
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 100, 0, TipoSeguro.COMPLETO, false,
                        new BigDecimal("165.00")), // 120 + 45
                // atraso 2 horas (20% da diária por hora)
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 100, 2, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("168.00")), // 120 + 120*0.20*2 = 120+48=168
                // atraso 4 horas (uma diária inteira)
                Arguments.of(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 100, 4, TipoSeguro.SEM_SEGURO, false,
                        new BigDecimal("240.00")) // 120 + 120 =240
        );
    }

    @ParameterizedTest(name = "{index} => categoria={0}, nivel={1}, diarias={2}, km={3}, atraso={4}, seguro={5}, esperado={6}")
    @MethodSource("provideScenarios")
    void calculaCustoCorretamente(CategoriaVeiculo categoria, NivelCliente nivel, int diarias,
                                  int km, int atraso, TipoSeguro seguro, boolean atrasoAnterior,
                                  BigDecimal esperado) {
        BigDecimal resultado = calculadora.calcularCustoLocacao(categoria, nivel, diarias, km, atraso, seguro, atrasoAnterior);
        assertEquals(0, esperado.compareTo(resultado), () -> "Esperado: " + esperado + " mas foi: " + resultado);
    }


    @Test
    void clientePrataComAtrasoAnteriorNaoRecebeDescontoFidelidade() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.ECONOMICO,
                NivelCliente.PRATA,
                8,
                800,
                0,
                TipoSeguro.SEM_SEGURO,
                true);
        // cálculo sem desconto fidelidade
        // valorDiaria=120, bruto=960, descontoDuracao 10% =>96, resto=864
        // sem desconto fidelidade =>864
        // km franquia=800, excedente=0
        // total=864
        assertEquals(new BigDecimal("864.00"), total);
    }

    @Test
    void clienteOuroComAtrasoAnteriorNaoRecebeDescontoFidelidade() {
        BigDecimal total = calculadora.calcularCustoLocacao(
                CategoriaVeiculo.INTERMEDIARIO,
                NivelCliente.OURO,
                5,
                600,
                0,
                TipoSeguro.SEM_SEGURO,
                true);
        // valorDiaria=180, bruto=900, descontoDuracao 5% =>45, resto=855
        // sem desconto fidelidade
        // km franquia=500, excedente=100*0.80=80
        // total=935
        assertEquals(new BigDecimal("935.00"), total);
    }
}
