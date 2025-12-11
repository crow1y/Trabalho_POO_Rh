package cadastro;

import java.util.Scanner;
import modelo.Gerente;
import BD.FuncionarioDAO;

public class CadastroGerente {
    private Scanner scanner = new Scanner(System.in);
    
    public void cadastrarGerente(FuncionarioDAO dao) {
        System.out.println("\n--- Cadastro de Gerente ---");
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine();
        System.out.print("Idade: ");
        int idade = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Matrícula: ");
        String matricula = scanner.nextLine();
        System.out.print("Data de Admissão (DD/MM/YYYY): ");
        String dataAdmissao = scanner.nextLine();
        System.out.print("Nível do Cargo: ");
        String nivelCargo = scanner.nextLine();
        System.out.print("Salário Base: ");
        double salarioBase = scanner.nextDouble();
        System.out.print("Bônus Anual: ");
        double bonusAnual = scanner.nextDouble();
        scanner.nextLine();

        Gerente novoGerente = new Gerente(nome, cpf, matricula, dataAdmissao, nivelCargo, salarioBase, idade, bonusAnual);
        
        try {
            dao.salvar(novoGerente);
            System.out.println("Gerente cadastrado com sucesso!");
        } catch (RuntimeException e) {
            System.err.println("Falha ao cadastrar Gerente. Erro: " + e.getMessage());
        }
    }
}