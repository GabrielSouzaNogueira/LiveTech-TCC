package by.gabriel.gerenciadorEstoque.Configuration;

import by.gabriel.gerenciadorEstoque.Enum.Cliente.ClienteStatus;
import by.gabriel.gerenciadorEstoque.Enum.Equipamento.EquipamentoStatus;
import by.gabriel.gerenciadorEstoque.Enum.FormaPag.FormaPagStatus;
import by.gabriel.gerenciadorEstoque.Enum.Movimentacao.AcaoMovimentacao;
import by.gabriel.gerenciadorEstoque.Enum.Movimentacao.TipoEntidade;
import by.gabriel.gerenciadorEstoque.Enum.Produto.ProdStatus;
import by.gabriel.gerenciadorEstoque.Enum.Servicos.ServicosStatus;
import by.gabriel.gerenciadorEstoque.Model.Cliente.Cliente;
import by.gabriel.gerenciadorEstoque.Model.Cliente.ClienteTelefone;
import by.gabriel.gerenciadorEstoque.Model.Equipamento.Equipamento;
import by.gabriel.gerenciadorEstoque.Model.FormaPag.FormaPagto;
import by.gabriel.gerenciadorEstoque.Model.Movimentacao.Movimentacao;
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
import by.gabriel.gerenciadorEstoque.Repository.Movimentacao.MovimentacaoRepository;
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
            MovimentacaoRepository movimentacaoRepository,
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
                Usuario autorPadrao = cadastroUsuario(usuarioRepository, usuarioTelefoneRepository, movimentacaoRepository);

                System.out.println("✅ Usuário padrão criado com sucesso!");
                System.out.println("🔑 Credenciais: Usuário [ Gabriel ] | Senha [ 123 ]");
                System.out.println("--------------------------------------------------");

                if (clienteRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum cliente encontrado no banco de dados!");
                    System.out.println("Criando clientes padrão de segurança...");

                    //METODO PARA CADASTRAR OS CLIENTES
                    cadastroClientes(clienteRepository, clienteTelefoneRepository, movimentacaoRepository, autorPadrao);

                    System.out.println("✅ Clientes padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");

                }

                //FORMAS DE PAGAMENTO
                if (formPagRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhuma forma de pagamento encontrada no banco de dados!");
                    System.out.println("Criando formas de pagamento padrão do sistema...");

                    //METODO CRIAÇÃO FORMAS DE PAGAMENTO
                    cadastroFormaPag(formPagRepository, movimentacaoRepository, autorPadrao);
                }

                //PRODUTOS
                if (produtoRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum produto encontrado no banco de dados!");
                    System.out.println("Criando produtos padrões do sistema...");

                    //METODO DE CADASTRO DE PRODUTOS
                    cadastroProduto(produtoRepository, movimentacaoRepository, autorPadrao);

                    System.out.println("✅ Produtos padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                //SERVIÇOS
                if (servicosRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum serviço encontrado no banco de dados!");
                    System.out.println("Criando serviços padrões do sistema...");

                    cadastroServico(servicosRepository, movimentacaoRepository, autorPadrao);

                    System.out.println("✅ Serviços padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                //EQUIPAMENTOS
                if (equipamentoRepository.count() == 0) {

                    System.out.println("--------------------------------------------------");
                    System.out.println("⚠️ Nenhum equipamento encontrado no banco de dados!");
                    System.out.println("Criando equipamentos padrões do sistema...");

                    cadastroEquipamento(equipamentoRepository, movimentacaoRepository, autorPadrao);

                    System.out.println("✅ Equipamentos padrões criados com sucesso!");
                    System.out.println("--------------------------------------------------");
                }

                System.out.println("✅ Todas as configurações padrões foram executadas!!");

            } else {
                System.out.println(">> Banco de dados já possui informações cadastradas. Inicialização padrão pulada.");
            }
        };
    }


    private Usuario cadastroUsuario(
            UserRepository userRepository,
            UsuarioTelefoneRepository usuarioTelefoneRepository,
            MovimentacaoRepository movimentacaoRepository
    ) {
        Usuario adminPadrao1 = new Usuario(
                "Gabriel",
                "123",
                "EmailTeste@email.com",
                UserCargo.DEV,
                UserStatus.ATIVO
        );
        userRepository.save(adminPadrao1);

        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.USUARIO,
                adminPadrao1.getUserId(),
                null,
                adminPadrao1.getNome(),
                "NENHUM",
                adminPadrao1
        ));

        UsuarioTelefone usuarioTelefonePadrao1 = new UsuarioTelefone(
                null,
                adminPadrao1
        );
        usuarioTelefoneRepository.save(usuarioTelefonePadrao1);

        Usuario adminPadrao2 = new Usuario(
                "Klaiver",
                "123",
                "",
                UserCargo.DEV,
                UserStatus.ATIVO
        );
        userRepository.save(adminPadrao2);

        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.USUARIO,
                adminPadrao2.getUserId(),
                null,
                adminPadrao2.getNome(),
                "NENHUM",
                adminPadrao1
        ));

        UsuarioTelefone usuarioTelefonePadrao2 = new UsuarioTelefone(
                null,
                adminPadrao2
        );
        usuarioTelefoneRepository.save(usuarioTelefonePadrao2);

        return adminPadrao1;
    }

    private void cadastroClientes(
            ClienteRepository clienteRepository,
            ClienteTelefoneRepository clienteTelefoneRepository,
            MovimentacaoRepository movimentacaoRepository,
            Usuario autor
    ) {
        Cliente cliente1 = new Cliente(
                "Isadora",
                "Souza Nogueira",
                "IsadoraSouzaNogueira@gmail.com",
                ClienteStatus.ATIVO
        );
        clienteRepository.save(cliente1);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.CLIENTE,
                null,
                cliente1.getId(),
                cliente1.getNome() + " " + cliente1.getSobrenome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.CLIENTE,
                null,
                cliente2.getId(),
                cliente2.getNome() + " " + cliente2.getSobrenome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.CLIENTE,
                null,
                cliente3.getId(),
                cliente3.getNome() + " " + cliente3.getSobrenome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.CLIENTE,
                null,
                cliente4.getId(),
                cliente4.getNome() + " " + cliente4.getSobrenome(),
                "NENHUM",
                autor
        ));

        ClienteTelefone telefone4 = new ClienteTelefone(
                null,
                cliente4
        );
        clienteTelefoneRepository.save(telefone4);
    }

    private void cadastroFormaPag(
            FormPagRepository formPagRepository,
            MovimentacaoRepository movimentacaoRepository,
            Usuario autor
    ) {
        FormaPagto formaPagto1 = new FormaPagto(
                "PIX",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto1);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.FORMA_PAGAMENTO,
                null,
                formaPagto1.getId(),
                "PIX",
                "NENHUM",
                autor
        ));

        FormaPagto formaPagto2 = new FormaPagto(
                "DINHEIRO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto2);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.FORMA_PAGAMENTO,
                null,
                formaPagto2.getId(),
                "DINHEIRO",
                "NENHUM",
                autor
        ));

        FormaPagto formaPagto3 = new FormaPagto(
                "CARTÃO DEBITO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto3);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.FORMA_PAGAMENTO,
                null,
                formaPagto3.getId(),
                "CARTÃO DEBITO",
                "NENHUM",
                autor
        ));

        FormaPagto formaPagto4 = new FormaPagto(
                "CARTÃO CREDITO",
                FormaPagStatus.ATIVO
        );
        formPagRepository.save(formaPagto4);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.FORMA_PAGAMENTO,
                null,
                formaPagto4.getId(),
                "CARTÃO CREDITO",
                "NENHUM",
                autor
        ));
    }

    private void cadastroProduto(
            ProdutoRepository produtoRepository,
            MovimentacaoRepository movimentacaoRepository,
            Usuario autor
    ) {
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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto1.getProdId(),
                produto1.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto2.getProdId(),
                produto2.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto3.getProdId(),
                produto3.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto4.getProdId(),
                produto4.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto5.getProdId(),
                produto5.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto6.getProdId(),
                produto6.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto7.getProdId(),
                produto7.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto8.getProdId(),
                produto8.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto9.getProdId(),
                produto9.getNome(),
                "NENHUM",
                autor
        ));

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
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.PRODUTO,
                null,
                produto10.getProdId(),
                produto10.getNome(),
                "NENHUM",
                autor
        ));
    }

    private void cadastroServico(
            ServicosRepository servicosRepository,
            MovimentacaoRepository movimentacaoRepository,
            Usuario autor
    ) {
        Servicos servico1 = new Servicos(
                "Troca de Tela Display LCD/OLED",
                new BigDecimal("180.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico1);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico1.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico2 = new Servicos(
                "Substituição de Bateria",
                new BigDecimal("120.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico2);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico2.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico3 = new Servicos(
                "Troca de Conector de Carga",
                new BigDecimal("95.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico3);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico3.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico4 = new Servicos(
                "Limpeza Interna e Desoxidação",
                new BigDecimal("80.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico4);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico4.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico5 = new Servicos(
                "Formatação e Reinstalação de Sistema",
                new BigDecimal("90.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico5);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico5.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico6 = new Servicos(
                "Troca de Alto-Falante / Auricular",
                new BigDecimal("75.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico6);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico6.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico7 = new Servicos(
                "Substituição de Câmera Traseira",
                new BigDecimal("150.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico7);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico7.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico8 = new Servicos(
                "Aplicação de Película de Vidro / Hidrogel",
                new BigDecimal("15.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico8);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico8.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico9 = new Servicos(
                "Backup e Transferência de Dados",
                new BigDecimal("60.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico9);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico9.getDescServico(),
                "NENHUM",
                autor
        ));

        Servicos servico10 = new Servicos(
                "Diagnóstico Técnico / Orçamento Avançado",
                new BigDecimal("40.00"),
                ServicosStatus.ATIVO
        );
        servicosRepository.save(servico10);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.SERVICO,
                autor.getUserId(),
                null,
                servico10.getDescServico(),
                "NENHUM",
                autor
        ));
    }

    private void cadastroEquipamento(
            EquipamentoRepository equipamentoRepository,
            MovimentacaoRepository movimentacaoRepository,
            Usuario autor
    ) {
        Equipamento equipamento1 = new Equipamento(
                "iPhone 13 Pro 128GB",
                "SN-APL-20260001",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento1);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento1.getId(),
                equipamento1.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento2 = new Equipamento(
                "Samsung Galaxy S23 256GB",
                "SN-SAM-20260002",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento2);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento2.getId(),
                equipamento2.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento3 = new Equipamento(
                "Xiaomi Redmi Note 12",
                "SN-XIA-20260003",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento3);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento3.getId(),
                equipamento3.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento4 = new Equipamento(
                "Motorola Moto G84 5G",
                "SN-MOT-20260004",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento4);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento4.getId(),
                equipamento4.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento5 = new Equipamento(
                "Notebook Dell Inspiron 15",
                "SN-DEL-20260005",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento5);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento5.getId(),
                equipamento5.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento6 = new Equipamento(
                "Notebook Lenovo IdeaPad 3",
                "SN-LEN-20260006",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento6);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento6.getId(),
                equipamento6.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento7 = new Equipamento(
                "iPad 9ª Geração 64GB",
                "SN-APL-20260007",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento7);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento7.getId(),
                equipamento7.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento8 = new Equipamento(
                "Samsung Galaxy Tab S6 Lite",
                "SN-SAM-20260008",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento8);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento8.getId(),
                equipamento8.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento9 = new Equipamento(
                "PlayStation 5 Standard",
                "SN-SNY-20260009",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento9);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento9.getId(),
                equipamento9.getModelo(),
                "NENHUM",
                autor
        ));

        Equipamento equipamento10 = new Equipamento(
                "MacBook Air M1 256GB",
                "SN-APL-20260010",
                EquipamentoStatus.ATIVO
        );
        equipamentoRepository.save(equipamento10);
        movimentacaoRepository.save(new Movimentacao(
                AcaoMovimentacao.SISTEMA,
                TipoEntidade.EQUIPAMENTO,
                null,
                equipamento10.getId(),
                equipamento10.getModelo(),
                "NENHUM",
                autor
        ));
    }
}