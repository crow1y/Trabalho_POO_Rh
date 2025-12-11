package modelo;

public abstract class Funcionario {
    private String nome;
    private String cpf;
    private double salarioBase;
    private int id;
    private String matricula;
    private String dataAdmissao;
    private String nivelCargo;
    private int idade;

    public Funcionario(String nome, String cpf, String matricula, String dataAdmissao, String nivelCargo, double salarioBase, int idade) {
        this.nome = nome;
        this.cpf = cpf;
        this.matricula = matricula;
        this.dataAdmissao = dataAdmissao;
        this.nivelCargo = nivelCargo;
        this.salarioBase = salarioBase;
        this.idade = idade;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public double getSalarioBase() { return salarioBase; }
    public void setSalarioBase(double salarioBase) { this.salarioBase = salarioBase; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getDataAdmissao() { return dataAdmissao; }
    public void setDataAdmissao(String dataAdmissao) { this.dataAdmissao = dataAdmissao; }
    public String getNivelCargo() { return nivelCargo; }
    public void setNivelCargo(String nivelCargo) { this.nivelCargo = nivelCargo; }
    public int getIdade() { return idade; }
    public void setIdade(int idade) { this.idade = idade; }

    public abstract double calcularSalarioTotal();

    @Override
    public String toString() {
        return "Funcionario [id=" + id + ", nome=" + nome + ", idade=" + idade + ", cpf=" + cpf + ", matricula=" + matricula + ", admissao=" + dataAdmissao + ", nivel=" + nivelCargo + ", salarioBase=" + salarioBase + "]";
    }
}
