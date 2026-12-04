package by.gabriel.gerenciadorEstoque.Configuration;

import by.gabriel.gerenciadorEstoque.Enum.Cliente.ClienteStatus;
import by.gabriel.gerenciadorEstoque.Enum.Equipamento.EquipamentoStatus;
import by.gabriel.gerenciadorEstoque.Enum.FormaPag.FormaPagStatus;
import by.gabriel.gerenciadorEstoque.Enum.Produto.ProdStatus;
import by.gabriel.gerenciadorEstoque.Enum.Servicos.ServicosStatus;
import by.gabriel.gerenciadorEstoque.Model.Cliente.Cliente;
import by.gabriel.gerenciadorEstoque.Model.Cliente.ClienteTelefone;
import by.gabriel.gerenciadorEstoque.Model.Equipamento.Equipamento;
import by.gabriel.gerenciadorEstoque.Model.FormaPag.FormaPagto;
import by.gabriel.gerenciadorEstoque.Model.Produto.Produto;
import by.gabriel.gerenciadorEstoque.Model.Servicos.Servicos;
import by.gabriel.gerenciadorEstoque.Model.Usuario.Usuario;
import by.gabriel.gerenciadorEstoque.Enum.Usuario.UserCargo;
import by.gabriel.gerenciadorEstoque.Enum.Usuario.UserStatus;
import by.gabriel.gerenciadorEstoque.Model.Usuario.UsuarioTelefone;
import by.gabriel.gerenciadorEstoque.Repository.Cliente.ClienteRepository;
import by.gabriel.gerenciadorEstoque.Repository.Cliente.ClienteTelefoneRepository;
import by.gabriel.gerenciadorEstoque.Repository.Equipamento.EquipamentoRepository;
import by.gabriel.gerenciadorEstoque.Repository.FormPagRespository.FormPagRepository;
import by.gabriel.gerenciadorEstoque.Repository.Produto.ProdutoRepository;
import by.gabriel.gerenciadorEstoque.Repository.Servicos.ServicosRepository;
import by.gabriel.gerenciadorEstoque.Repository.Usuario.UserRepository;
import by.gabriel.gerenciadorEstoque.Repository.Usuario.UsuarioTelefoneRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class UserInitializer {

    @Bean
    public CommandLineRunner initDatabase(
            UserRepository usuarioRepository,
            UsuarioTelefoneRepository usuarioTelefoneRepository,
            ClienteRepository clienteRepository,
            ClienteTelefoneRepository clienteTelefoneRepository,
            ProdutoRepository produtoRepository,
            FormPagRepository formPagRepository,
            ServicosRepository servicosRepository,
            EquipamentoRepository equipamentoRepository
    ) {
        return args -> {

            //USUARIO
            if (usuarioRepository.count() == 0) {
                System.out.println("--------------------------------------------------");
                System.out.println("⚠️ Nenhum usuário encontrado no banco de dados!");
                System.out.println("Criando usuário administrador padrão de segurança...");

                //METODO DE CADASTRO DE USUARIOS
               cadastroUsuario(usuarioRepository,usuarioTelefoneRepository);

                System.out.println("✅ Usuário padrão criado com sucesso!");
                System.out.println("🔑 Credenciais: Usuário [ Gabriel ] | Senha [ 123 ]");
                System.out.println("--------------------------------------------------");

                if (clienteRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum cliente encontrado no banco de dados!");
                    System.out.println("Criando clientes padrão de segurança...");

                    //METODO PARA CADASTRAR OS CLIENTES
                    cadastroClientes(clienteRepository,clienteTelefoneRepository);

                    System.out.println("✅ Clientes padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");

                }

                //FORMAS DE PAGAMENTO
                if (formPagRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhuma forma de pagamento encontrada no banco de dados!");
                    System.out.println("Criando formas de pagamento padrão do sistema...");

                    //METODO CRIAÇÃO FORMAS DE PAGAMENTO
                    cadastroFormaPag(formPagRepository);
                }

                //PRODUTOS
                if (produtoRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum produto encontrado no banco de dados!");
                    System.out.println("Criando produtos padrões do sistema...");

                    //METODO DE CADASTRO DE PRODUTOS
                    cadastroProduto(produtoRepository);

                    System.out.println("✅ Produtos padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                //SERVIÇOS
                if (servicosRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum serviço encontrado no banco de dados!");
                    System.out.println("Criando serviços padrões do sistema...");

                    cadastroServico(servicosRepository);

                    System.out.println("✅ Serviços padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                //EQUIPAMENTOS
                if (equipamentoRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum equipamento encontrado no banco de dados!");
                    System.out.println("Criando equipamentos padrões do sistema...");

                    cadastroEquipamento(equipamentoRepository);

                    System.out.println("✅ Equipamentos padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                System.out.println("✅ Todas as configurações padrões foram executadas!!");

            } else {
                System.out.println(">> Banco de dados já possui informações cadastradas. Inicialização padrão pulada.");
            }
        };
    }


    private void cadastroClientes(ClienteRepository clienteRepository, ClienteTelefoneRepository clienteTelefoneRepository) {

        Cliente cliente1 = new Cliente(

                "Isadora",
                "Souza Nogueira",
                "IsadoraSouzaNogueira@gmail.com",
                ClienteStatus.ATIVO
        );
        clienteRepository.save(cliente1);

        ClienteTelefone telefone1 = new ClienteTelefone(

                "62999263526",
                cliente1
        );
        clienteTelefoneRepository.save(telefone1);

        Cliente cliente2 = new Cliente(

                "Gabriel",
                "Souza Nogueira",
                "IsadoraSouzaNogueira@gmail.com",
                ClienteStatus.ATIVO
        );
        clienteRepository.save(cliente2);

        ClienteTelefone telefone2 = new ClienteTelefone(

                "62999793005",
                cliente2
        );
        clienteTelefoneRepository.save(telefone2);

        Cliente cliente3 = new Cliente(

                "Klaiver",
                "Matheus",
                "IsadoraSouzaNogueira@gmail.com",
                ClienteStatus.ATIVO
        );
        clienteRepository.save(cliente3);

        ClienteTelefone telefone3 = new ClienteTelefone(

                "6282946818",
                cliente3
        );
        clienteTelefoneRepository.save(telefone3);

        Cliente cliente4 = new Cliente(

                "Endgels",
                "Lesley",
                "",
                ClienteStatus.ATIVO
        );
        clienteRepository.save(cliente4);

        ClienteTelefone telefone4 = new ClienteTelefone(

                null,
                cliente4
        );
        clienteTelefoneRepository.save(telefone4);

    }

    private void cadastroFormaPag(FormPagRepository formPagRepository) {

        FormaPagto formaPagto1 = new FormaPagto(

                "PIX",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto1);

        FormaPagto formaPagto2 = new FormaPagto(

                "DINHEIRO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto2);

        FormaPagto formaPagto3 = new FormaPagto(

                "CARTÃO DEBITO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto3);

        FormaPagto formaPagto4 = new FormaPagto(

                "CARTÃO CREDITO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto4);

    }

    private void cadastroProduto(ProdutoRepository produtoRepository) {

        Produto produto1 = new Produto(
                "Capinha iPhone X Silicone",
                "Apple",
                "0000000000001",
                15,
                new BigDecimal("3.50"),
                new BigDecimal("15.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto1);

        Produto produto2 = new Produto(
                "Cabo USB-C Turbo 1m",
                "Knup",
                "0000000000002",
                25,
                new BigDecimal("5.00"),
                new BigDecimal("20.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto2);

        Produto produto3 = new Produto(
                "Cabo Lightning iPhone 1m",
                "H'Maston",
                "0000000000003",
                20,
                new BigDecimal("6.50"),
                new BigDecimal("25.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto3);

        Produto produto4 = new Produto(
                "Película de Vidro 3D iPhone 13",
                "Gorila Shield",
                "0000000000004",
                30,
                new BigDecimal("4.00"),
                new BigDecimal("18.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto4);

        Produto produto5 = new Produto(
                "Carregador Turbo 20W USB-C",
                "Baseus",
                "0000000000005",
                12,
                new BigDecimal("22.00"),
                new BigDecimal("55.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto5);

        Produto produto6 = new Produto(
                "Fone de Ouvido Bluetooth TWS",
                "Xiaomi",
                "0000000000006",
                10,
                new BigDecimal("45.00"),
                new BigDecimal("110.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto6);

        Produto produto7 = new Produto(
                "Power Bank 10000mAh",
                "Pineng",
                "0000000000007",
                8,
                new BigDecimal("38.00"),
                new BigDecimal("89.90"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto7);

        Produto produto8 = new Produto(
                "Suporte Veicular Magnético",
                "Kaidi",
                "0000000000008",
                18,
                new BigDecimal("9.50"),
                new BigDecimal("29.90"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto8);

        Produto produto9 = new Produto(
                "Adaptador OTG USB-C para USB",
                "Ugreen",
                "0000000000009",
                22,
                new BigDecimal("7.00"),
                new BigDecimal("22.00"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto9);

        Produto produto10 = new Produto(
                "Caixa de Som Bluetooth Portátil",
                "JBL",
                "0000000000010",
                6,
                new BigDecimal("120.00"),
                new BigDecimal("249.90"),
                ProdStatus.ATIVO
        );
        produtoRepository.save(produto10);

    }

    private void cadastroUsuario(UserRepository userRepository, UsuarioTelefoneRepository usuarioTelefoneRepository) {

        Usuario adminPadrao1 = new Usuario(
                "Gabriel",
                "123",
                "EmailTeste@email.com",
                UserCargo.DEV,
                UserStatus.ATIVO
        );

        userRepository.save(adminPadrao1);

        UsuarioTelefone usuarioTelefonePadrão1 = new UsuarioTelefone(
                null,
                adminPadrao1
        );
        usuarioTelefoneRepository.save(usuarioTelefonePadrão1);

        Usuario adminPadrao2 = new Usuario(
                "Klaiver",
                "123",
                "",
                UserCargo.DEV,
                UserStatus.ATIVO
        );

        userRepository.save(adminPadrao2);

        UsuarioTelefone usuarioTelefonePadrao2 = new UsuarioTelefone(
                null,
                adminPadrao1
        );
        usuarioTelefoneRepository.save(usuarioTelefonePadrao2);

    }

    private void cadastroServico(ServicosRepository servicosRepository) {

        Servicos servico1 = new Servicos(
                "Troca de Tela Display LCD/OLED",
                new BigDecimal("180.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico1);

        Servicos servico2 = new Servicos(
                "Substituição de Bateria",
                new BigDecimal("120.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico2);

        Servicos servico3 = new Servicos(
                "Troca de Conector de Carga",
                new BigDecimal("95.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico3);

        Servicos servico4 = new Servicos(
                "Limpeza Interna e Desoxidação",
                new BigDecimal("80.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico4);

        Servicos servico5 = new Servicos(
                "Formatação e Reinstalação de Sistema",
                new BigDecimal("90.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico5);

        Servicos servico6 = new Servicos(
                "Troca de Alto-Falante / Auricular",
                new BigDecimal("75.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico6);

        Servicos servico7 = new Servicos(
                "Substituição de Câmera Traseira",
                new BigDecimal("150.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico7);

        Servicos servico8 = new Servicos(
                "Aplicação de Película de Vidro / Hidrogel",
                new BigDecimal("15.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico8);

        Servicos servico9 = new Servicos(
                "Backup e Transferência de Dados",
                new BigDecimal("60.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico9);

        Servicos servico10 = new Servicos(
                "Diagnóstico Técnico / Orçamento Avançado",
                new BigDecimal("40.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico10);

    }

    private void cadastroEquipamento(EquipamentoRepository equipamentoRepository) {
        Equipamento equipamento1 = new Equipamento(
                "iPhone 13 Pro 128GB",
                "SN-APL-20260001",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento1);

        Equipamento equipamento2 = new Equipamento(
                "Samsung Galaxy S23 256GB",
                "SN-SAM-20260002",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento2);

        Equipamento equipamento3 = new Equipamento(
                "Xiaomi Redmi Note 12",
                "SN-XIA-20260003",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento3);

        Equipamento equipamento4 = new Equipamento(
                "Motorola Moto G84 5G",
                "SN-MOT-20260004",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento4);

        Equipamento equipamento5 = new Equipamento(
                "Notebook Dell Inspiron 15",
                "SN-DEL-20260005",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento5);

        Equipamento equipamento6 = new Equipamento(
                "Notebook Lenovo IdeaPad 3",
                "SN-LEN-20260006",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento6);

        Equipamento equipamento7 = new Equipamento(
                "iPad 9ª Geração 64GB",
                "SN-APL-20260007",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento7);

        Equipamento equipamento8 = new Equipamento(
                "Samsung Galaxy Tab S6 Lite",
                "SN-SAM-20260008",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento8);

        Equipamento equipamento9 = new Equipamento(
                "PlayStation 5 Standard",
                "SN-SNY-20260009",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento9);

        Equipamento equipamento10 = new Equipamento(
                "MacBook Air M1 256GB",
                "SN-APL-20260010",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento10);
    }
}
