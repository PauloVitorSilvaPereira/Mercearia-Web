package Service;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class CalculoVendaTest {
    CalculoVenda calculo = new CalculoVenda();

    @Test
    public void testarSubtotal() {
        assertEquals(11.98, calculo.calcularSubtotal(5.99, 2), 0.001);
    }

    @Test
    public void testarVendaComEntrega() {
        double subtotal = calculo.calcularSubtotal(5.99, 2)
                + calculo.calcularSubtotal(6.99, 3);
        assertEquals(40.45, calculo.calcularTotal(subtotal, 7.50), 0.001);
    }

    @Test
    public void testarVendaSemEntrega() {
        assertEquals(32.95, calculo.calcularTotal(32.95, 0), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testarFreteNegativo() {
        calculo.calcularTotal(32.95, -5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testarQuantidadeInvalida() {
        calculo.calcularSubtotal(5.99, 0);
    }
}
