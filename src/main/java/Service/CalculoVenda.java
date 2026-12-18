package Service;

public class CalculoVenda {
    public double calcularSubtotal(double preco, int quantidade) {
        if (!Double.isFinite(preco) || preco < 0 || quantidade <= 0) {
            throw new IllegalArgumentException("Preço ou quantidade inválidos");
        }
        return Math.round(preco * quantidade * 100.0) / 100.0;
    }

    public double calcularTotal(double subtotal, double frete) {
        if (!Double.isFinite(subtotal) || !Double.isFinite(frete) || subtotal < 0 || frete < 0) {
            throw new IllegalArgumentException("Subtotal ou frete inválidos");
        }
        return Math.round((subtotal + frete) * 100.0) / 100.0;
    }
}
