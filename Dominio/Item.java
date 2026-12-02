package Dominio;

public record Item(String id, String nombre, double pesoKg, double precio, int cantidad) {
    public double subtotal() { return precio * cantidad; }
    public double peso()     { return pesoKg * cantidad; }
}