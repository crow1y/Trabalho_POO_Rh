package modelo;

public class Gerente extends Funcionario {
    private double bonusAnual;

    public Gerente(String nome, String cpf, String matricula, String dataAdmissao, String nivelCargo, double salarioBase, int idade, double bonusAnual) {

        super(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade);
        this.bonusAnual = bonusAnual;
    }

    public double getBonusAnual() { return bonusAnual; }
    public void setBonusAnual(double bonusAnual) { this.bonusAnual = bonusAnual; }

    @Override
    public double calcularSalarioTotal() {
        return getSalarioBase() + bonusAnual;
    }
    
    @Override
    public String toString() {
        return "Gerente [" + super.toString() + ", bonusAnual=" + bonusAnual + "]";
    }
}
