package app;

import modelo.Funcionario;
import modelo.Gerente;
import modelo.Vendedor;
import java.util.List;
import java.util.Scanner;
import BD.FuncionarioDAO;
import cadastro.CadastroGerente;
import cadastro.CadastroVendedor;

public class AppRH {
    private static Scanner scanner = new Scanner(System.in);
    
    private static FuncionarioDAO funcionarioDAO = new FuncionarioDAO(); 
    private static CadastroVendedor cadastro_vendedor = new CadastroVendedor();
    private static CadastroGerente cadastro_gerente = new CadastroGerente();

    public static void main(String[] args) {
        int opcao = 0;
        do {
            System.out.println("\n--- Menu Principal RH ---");
            System.out.println("1. Cadastrar Gerente");
            System.out.println("2. Cadastrar Vendedor");
            System.out.println("3. Listar Funcionários e Salários");
            System.out.println("4. Atualizar Funcionário");
            System.out.println("5. Excluir Funcionário");
            System.out.println("6. Sair");
            System.out.print("Escolha uma opção: ");
            
            try {
                opcao = scanner.nextInt();
                scanner.nextLine();
                switch (opcao) {
                    case 1: cadastrarGerente(); break;
                    case 2: cadastrarVendedor(); break;
                    case 3: listarFuncionarios(); break;
                    case 4: atualizarFuncionario(); break;
                    case 5: excluirFuncionario(); break;
                    case 6: System.out.println("Encerrando aplicação..."); break;
                    default: System.out.println("Opção inválida.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, insira um número.");
                scanner.nextLine();
                opcao = 0;
            }
        } while (opcao != 6);
        scanner.close();
    }
    
    private static void cadastrarGerente() {
        cadastro_gerente.cadastrarGerente(funcionarioDAO); 
    }

    private static void cadastrarVendedor() {
        cadastro_vendedor.cadastrarVendedor(funcionarioDAO); 
    }

    private static void listarFuncionarios() {
        System.out.println("\n--- Relatório de Funcionários ---");
        
        List<Funcionario> listaFuncionarios = funcionarioDAO.listarTodos();

        if (listaFuncionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado ainda.");
            return;
        }

        for (Funcionario f : listaFuncionarios) {
            System.out.println("-----------------------------------");
            System.out.println("Tipo: " + f.getClass().getSimpleName());
            System.out.println("Nome: " + f.getNome());
            System.out.println("Idade: " + f.getIdade());
            System.out.println("CPF: " + f.getCpf());
            System.out.println("Matrícula: " + f.getMatricula());
            System.out.println("Admissão: " + f.getDataAdmissao());
            System.out.println("Nível do Cargo: " + f.getNivelCargo());
            System.out.printf("Salário Base: R$%.2f%n", f.getSalarioBase());
            
            if (f instanceof Gerente) {
                Gerente g = (Gerente) f; 
                System.out.printf("Bônus Anual: R$%.2f%n", g.getBonusAnual());
            } else if (f instanceof Vendedor) {
                Vendedor v = (Vendedor) f; 
                System.out.printf("Percentual Comissão: %.2f%%%n", v.getPercentualComissao() * 100);
            }

            System.out.printf("SALÁRIO TOTAL A RECEBER: R$%.2f%n", f.calcularSalarioTotal());
        }
        System.out.println("-----------------------------------");
    }

    private static void atualizarFuncionario() {
        System.out.println("\n--- Atualizar Funcionário ---");
        System.out.print("Digite a matrícula do funcionário a ser atualizado: ");
        String matricula = scanner.nextLine();

        try {
            Funcionario f = funcionarioDAO.buscarPorMatricula(matricula);

            if (f == null) {
                System.out.println("Erro: Funcionário com matrícula " + matricula + " não encontrado.");
                return;
            }

            System.out.println("\nFuncionário encontrado: " + f.getNome() + " (" + f.getClass().getSimpleName() + ")");
            System.out.println("Deixe o campo em branco para manter o valor atual.");

            System.out.print("Novo Nome (" + f.getNome() + "): ");
            String novoNome = scanner.nextLine();
            if (!novoNome.isEmpty()) {
                f.setNome(novoNome);
            }
            
            System.out.printf("Novo Salário Base (%.2f): ", f.getSalarioBase());
            String novoSalarioStr = scanner.nextLine();
            if (!novoSalarioStr.isEmpty()) {
                 try {
                    double novoSalario = Double.parseDouble(novoSalarioStr);
                    f.setSalarioBase(novoSalario);
                } catch (NumberFormatException e) {
                    System.out.println("Valor de salário inválido. Mantendo o anterior.");
                }
            }
            
            if (f instanceof Gerente) {
                Gerente g = (Gerente) f;
                System.out.printf("Novo Bônus Anual (%.2f): ", g.getBonusAnual());
                String novoBonusStr = scanner.nextLine();
                if (!novoBonusStr.isEmpty()) {
                    try {
                        double novoBonus = Double.parseDouble(novoBonusStr);
                        g.setBonusAnual(novoBonus);
                    } catch (NumberFormatException e) {
                        System.out.println("Valor de bônus inválido. Mantendo o anterior.");
                    }
                }

            } else if (f instanceof Vendedor) {
                Vendedor v = (Vendedor) f;
                System.out.printf("Novo Percentual de Comissão (%.2f): ", v.getPercentualComissao());
                String novaComissaoStr = scanner.nextLine();
                if (!novaComissaoStr.isEmpty()) {
                    try {
                        double novaComissao = Double.parseDouble(novaComissaoStr);
                        v.setPercentualComissao(novaComissao);
                    } catch (NumberFormatException e) {
                        System.out.println("Valor de comissão inválido. Mantendo o anterior.");
                    }
                }
            }

            funcionarioDAO.atualizar(f);
            System.out.println("Funcionário " + f.getMatricula() + " atualizado com sucesso!");

        } catch (RuntimeException e) {
            System.err.println("Falha na atualização. Erro: " + e.getMessage());
        }
    }

    private static void excluirFuncionario() {
        System.out.println("\n--- Excluir Funcionário ---");
        System.out.print("Digite a matrícula do funcionário a ser excluído: ");
        String matricula = scanner.nextLine();

        try {
            funcionarioDAO.excluir(matricula);
            System.out.println("Funcionário com matrícula " + matricula + " excluído com sucesso.");
        } catch (RuntimeException e) {
            System.err.println("Falha ao excluir funcionário. Erro: " + e.getMessage());
        }
    }
}