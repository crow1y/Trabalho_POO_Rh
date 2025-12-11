package modelo;

public class Vendedor extends Funcionario {
    private double percentualComissao;

    public Vendedor(String nome, String cpf, String matricula, String dataAdmissao, String nivelCargo, double salarioBase, int idade, double percentualComissao) {
        super(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade);
        this.percentualComissao = percentualComissao;
    }
    
    public double getPercentualComissao() { return percentualComissao; }
    public void setPercentualComissao(double percentualComissao) { this.percentualComissao = percentualComissao; }

    @Override
    public double calcularSalarioTotal() {
        return getSalarioBase();
    }
    
    @Override
    public String toString() {
        return "Vendedor [" + super.toString() + ", percentualComissao=" + percentualComissao + "]";
    }
}