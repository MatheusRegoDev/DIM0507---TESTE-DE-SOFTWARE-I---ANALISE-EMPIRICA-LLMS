package br.com.aluguelcarros;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

class SuiteCompleta {

    private final CalculadoraCustoLocacao calc = new CalculadoraCustoLocacao();

    private static BigDecimal bd(String val) {
        return new BigDecimal(val).setScale(2, RoundingMode.HALF_UP);
    }

    @Test
    void nullCategoriaThrowsNPE() {
        Executable exec = () -> calc.calcularCustoLocacao(null, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void nullNivelThrowsNPE() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, null, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void nullSeguroThrowsNPE() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, null, false);
        assertThrows(NullPointerException.class, exec);
    }

    @Test
    void numeroDiariasZeroThrowsIAE() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 0, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void quilometragemNegativaThrowsIAE() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, -1, 0, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void atrasoNegativoThrowsIAE() {
        Executable exec = () -> calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, -1, TipoSeguro.SEM_SEGURO, false);
        assertThrows(IllegalArgumentException.class, exec);
    }

    @Test
    void semDescontoAte2Diarias() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.SEM_SEGURO, false);
        // 2 * 120 = 240
        assertEquals(bd("240.00"), total);
    }

    @Test
    void desconto5PorcentoEntre3e6Diarias() {
        // 5 diárias econômicas: 5*120=600, 5% =30 desconto => 570
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("570.00"), total);
    }

    @Test
    void desconto10PorcentoEntre7e14Diarias() {
        // 10 diárias intermediárias: 10*180=1800, 10% =180 => 1620
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 10, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("1620.00"), total);
    }

    @Test
    void desconto15PorcentoAPartirDe15Diarias() {
        // 15 diárias SUV: 15*280=4200, 15% =630 => 3570
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 15, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("3570.00"), total);
    }

    @Test
    void prataElegivelDesconto5Porcento() {
        // 7 diárias econômicas: bruto 840, duracao 10%: 840-84=756
        // fidelidade 5% sobre 756 = 37.80 => 718.20
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("718.20"), total);
    }

    @Test
    void prataSemFidelidadePorAtrasoAnterior() {
        // 7 diárias econômicas, duracao 10% => 756
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.PRATA, 7, 0, 0, TipoSeguro.SEM_SEGURO, true);
        assertEquals(bd("756.00"), total);
    }

    @Test
    void ouroElegivelDesconto10Porcento() {
        // 5 diárias intermediárias: bruto 900, duracao 5% => 855, fidelidade 10% => 769.50
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 5, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("769.50"), total);
    }

    @Test
    void ouroSemFidelidadePorDiariasInsuficientes() {
        // 4 diárias intermediárias: bruto 720, duracao 5% => 684, sem fidelidade
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.OURO, 4, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("684.00"), total);
    }

    @Test
    void dentroDaFranquiaSemCusto() {
        // 3 diárias econômicas -> franquia 300 km, usar 300 km rodados
        // 3*120 = 360, desconto duração 5% (3-6 diárias) => 342.00
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 3, 300, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("342.00"), total);
    }

    @Test
    void excedente100kmTarifa0_80() {
        // 2 diárias SUV, franquia 200 km, rodar 250 km => excedente 50 km *0.80 =40
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 2, 250, 0, TipoSeguro.SEM_SEGURO, false);
        // diarias 2*280=560
        assertEquals(bd("600.00"), total);
    }

    @Test
    void excedente101kmTarifa1_00() {
        // 1 diária econômica, franquia 100 km, rodar 201 km => excedente 101 km *1.00 =101
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 201, 0, TipoSeguro.SEM_SEGURO, false);
        // diarias 120
        assertEquals(bd("221.00"), total);
    }

    @Test
    void excedente301kmTarifa1_50() {
        // 1 diária SUV, franquia 100 km, rodar 401 km => excedente 301 km *1.50 =451.5
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 1, 401, 0, TipoSeguro.SEM_SEGURO, false);
        // diarias 280
        assertEquals(bd("731.50"), total);
    }

    @Test
    void semSeguroZero() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 0, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.00"), total);
    }

    @Test
    void seguroBasicoValorCorreto() {
        // 2 diárias intermediárias + seguro 25*2=50
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 2, 0, 0, TipoSeguro.BASICO, false);
        // diarias 2*180=360
        assertEquals(bd("410.00"), total);
    }

    @Test
    void seguroCompletoValorCorreto() {
        // 3 diárias SUV: 840 com 5% desconto duração = 798 + seguro 45*3=135 => 933.00
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.SUV, NivelCliente.COMUM, 3, 0, 0, TipoSeguro.COMPLETO, false);
        assertEquals(bd("933.00"), total);
    }

    @Test
    void atraso0ou1Isento() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 1, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("120.00"), total);
    }

    @Test
    void atraso2HorasCobra20PorcentoPorHora() {
        // 1 diária econômica 120, 20% =24 per hour *2 =48
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("168.00"), total);
    }

    @Test
    void atraso3HorasCobra20PorcentoPorHora() {
        // 1 diária 120, 20%*3 =72
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 3, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("192.00"), total);
    }

    @Test
    void atraso4HorasCobraUmaDiariaInteira() {
        // 1 diária 120
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 1, 0, 4, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("240.00"), total);
    }

    @Test
    void atrasoMuitoAltoCobraUmaDiariaInteiraMesmoComDescontos() {
        // 5 diárias econômicas: bruto 600, desconto duração 5% (3-6) => 570, +120 atraso => 690.00
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.ECONOMICO, NivelCliente.COMUM, 5, 0, 10, TipoSeguro.SEM_SEGURO, false);
        assertEquals(bd("690.00"), total);
    }

    @Test
    void exemploCompleto() {
        BigDecimal total = calc.calcularCustoLocacao(
                CategoriaVeiculo.SUV,
                NivelCliente.OURO,
                7,
                900,
                3,
                TipoSeguro.COMPLETO,
                false);
        assertEquals(bd("2270.60"), total);
    }

    @Test
    void escalaSempre2Casas() {
        BigDecimal total = calc.calcularCustoLocacao(CategoriaVeiculo.INTERMEDIARIO, NivelCliente.COMUM, 1, 0, 2, TipoSeguro.BASICO, false);
        assertEquals(2, total.scale());
    }
}
