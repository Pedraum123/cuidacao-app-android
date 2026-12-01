package br.com.cuidacao.app.data

import br.com.cuidacao.app.model.*

object CuidAcaoData {

    val fontScales = listOf(0.88f, 1.0f, 1.12f, 1.24f, 1.36f)
    val fontNames = listOf("Compacto", "Padrão", "Ampliado", "Grande", "Máximo")

    val palavrasProibidas = listOf("merda", "porra", "caralho", "boceta", "buceta", "carai", "foda", "foder", "fodido", "puta", "puto", "cuzão", "cuzinho", "cu", "arrombado", "viado", "corno", "vadia", "piranha", "vagabundo", "desgraçado", "desgraça", "miserável")

    val denunciaTypes: Map<String, List<String>> = mapOf(
        "Ambiental" to listOf("Descarte irregular de resíduos sólidos ou entulho", "Queimada urbana ou foco de incêndio em vegetação", "Lançamento de efluentes em rios, canais ou praias", "Supressão ou poda predatória de vegetação nativa"),
        "Proteção Animal" to listOf("Abandono de animal em via pública ou imóvel desocupado", "Maus-tratos físicos ou privação de água e alimento", "Animal ferido em via pública necessitando de resgate", "Confinamento inadequado ou insalubridade severa")
    )

    val defaultNotifications = listOf(
        AppNotification(501L, "medicamento", "Losartana Potássica 50 mg", "Farmácia Polo Vicente de Carvalho", "O medicamento solicitado chegou ao estoque e encontra-se disponível para retirada gratuita mediante apresentação de receita e Cartão SUS.", "Hoje, 09:40", false, AppScreen.SAUDE),
        AppNotification(502L, "medicamento", "Cloridrato de Metformina 850 mg", "Farmácia Básica Vila Maia", "Reposição confirmada na unidade. Compareça com documento oficial com foto e receita atualizada.", "Ontem, 16:15", false, AppScreen.SAUDE),
        AppNotification(503L, "fiscalizacao", "", "Fiscalização Ambiental", "Protocolo #DEN-482103 atualizado: Equipe técnica acionada para vistoria e remoção de resíduos no Paecara.", "27 Out", true, AppScreen.DENUNCIAS),
    )

    val medicamentos = listOf(
        Medicamento(1, "Losartana Potássica", "50 mg (Comprimido)", "pressao", "Receita Comum (1 via) — Validade: 180 dias para uso contínuo", "Documento oficial com foto e Cartão Nacional de Saúde (SUS)", "Farmácia Polo Vicente de Carvalho e UBS do município"),
        Medicamento(2, "Cloridrato de Metformina", "850 mg (Comprimido)", "diabetes", "Receita Comum (1 via) — Validade: 180 dias para uso contínuo", "Documento original com foto e Cartão SUS", "Farmácia Polo Vicente de Carvalho e todas as UBS"),
        Medicamento(3, "Amoxicilina", "500 mg (Cápsula)", "antibiotico", "Receita de Controle Especial em 2 vias (1 via retida) — Validade: 10 dias", "RG/CNH do paciente e do responsável, e receita em 2 vias dentro do prazo", "Farmácia Básica Vila Maia e Farmácia Polo Vicente de Carvalho"),
        Medicamento(4, "Dipirona Monoidratada", "500 mg (Comprimido ou Solução Oral)", "dor", "Receita Comum (1 via) — Validade: 30 dias", "Documento oficial com foto e Cartão SUS", "Todas as UBSs e Unidades de Pronto Atendimento"),
        Medicamento(5, "Omeprazol", "20 mg (Cápsula)", "dor", "Receita Comum (1 via) — Validade: 60 dias", "Documento oficial com foto e Cartão SUS", "Farmácia Básica Vila Maia e Farmácias das UBSs"),
        Medicamento(6, "Glibenclamida", "5 mg (Comprimido)", "diabetes", "Receita Comum (1 via) — Validade: 180 dias para uso contínuo", "Documento com foto, Cartão SUS e Receita Médica", "UBS Vila Baiana e todas as UBS do município"),
        Medicamento(7, "Cefalexina", "500 mg (Cápsula)", "antibiotico", "Receita de Controle Especial em 2 vias (1 via retida) — Validade: 10 dias", "Documento do paciente e comprador, receita em 2 vias legível", "Farmácia Polo Vicente de Carvalho e UBS Vila Maia"),
        Medicamento(8, "Hidroclorotiazida", "25 mg (Comprimido)", "pressao", "Receita Comum (1 via) — Validade: 180 dias", "Documento com foto e Cartão Nacional de Saúde (SUS)", "Farmácia Central e Farmácias das UBSs"),
    )

    val farmaciasPopulares = listOf(
        FarmaciaPopular(201, "Drogaria São Paulo — Unidade Credenciada", "Av. Puglisi, 430 — Pitangueiras", "Pitangueiras", "Guarujá", "SP", "11410-001", "(13) 3386-2100", "Todos os dias, 07h às 23h", -23.9932, -46.2568, "Elenco oficial gratuito (Hipertensão, Diabetes, Asma, Osteoporose) e subsidiado"),
        FarmaciaPopular(202, "Droga Raia — Aqui Tem Farmácia Popular", "Av. Dom Pedro I, 1210 — Enseada", "Enseada", "Guarujá", "SP", "11440-001", "(13) 3355-4410", "Seg a Dom, 07h às 22h", -23.9828, -46.2294, "Dispensação gratuita mediante CPF, documento com foto e receita médica"),
        FarmaciaPopular(203, "Farma Conde — Unidade Vicente de Carvalho", "Av. Thiago Ferreira, 685 — Vicente de Carvalho", "Vicente de Carvalho", "Guarujá", "SP", "11450-001", "(13) 3342-1980", "Seg a Sáb, 08h às 21h", -23.9401, -46.2882, "Atendimento completo do Programa Farmácia Popular e Dignidade Menstrual"),
        FarmaciaPopular(204, "Drogasil — Unidade Farmácia Popular Vila Maia", "Av. Adhemar de Barros, 1540 — Vila Maia", "Vila Maia", "Guarujá", "SP", "11430-003", "(13) 3387-5090", "Atendimento 24h", -23.9895, -46.2635, "Medicamentos gratuitos para hipertensão, diabetes e descontos de até 90%"),
        FarmaciaPopular(205, "Drogaria Pague Menos — Unidade Paecara", "Av. Santos Dumont, 920 — Paecara", "Paecara", "Guarujá", "SP", "11460-002", "(13) 3352-8800", "Seg a Sáb, 07h às 22h", -23.9378, -46.284, "Credenciada para dispensação gratuita com receita do SUS ou particular"),
        FarmaciaPopular(206, "Drogaria Bifarma — Unidade Regional Gonzaga", "Av. Ana Costa, 482 — Gonzaga", "Gonzaga", "Santos", "SP", "11060-002", "(13) 3284-1122", "Seg a Dom, 07h às 23h", -23.9665, -46.3328, "Cobertura regional na Baixada Santista pelo Programa Farmácia Popular"),
    )

    val news = listOf(
        NewsArticle(1, "Campanha de Vacinação", "Mutirão de atualização vacinal nas UBS do município", "27 Out 2026", "Horários ampliados para imunização contra gripe e vacinas de rotina em todas as unidades.", "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?auto=format&fit=crop&w=420&q=80", "A Secretaria de Saúde ampliou o atendimento das salas de vacina em todas as UBS do município. O comparecimento pode ser feito com caderneta de vacinação e Cartão SUS para atualização das doses contra a gripe, hepatite e reforço contra a dengue."),
        NewsArticle(2, "Prevenção de Endemias", "Combate integrado a focos do mosquito Aedes aegypti", "25 Out 2026", "Vistoria nos bairros e orientação sobre descarte seguro de recipientes.", "https://images.unsplash.com/photo-1576091160550-2173dba999ef?auto=format&fit=crop&w=420&q=80", "Ações conjuntas entre agentes ambientais e de saúde percorrem os bairros para eliminação de criadouros. A população pode acionar as ONGs parceiras e os pontos de coleta municipais para descarte adequado de materiais recicláveis."),
        NewsArticle(3, "Proteção Animal", "Feira de adoção responsável e agendamento de castração", "23 Out 2026", "ONGs parceiras e rede municipal oferecem atendimento e orientações de guarda responsável.", "https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?auto=format&fit=crop&w=420&q=80", "Animais acolhidos e reabilitados por ONGs de proteção animal estarão disponíveis para adoção consciente neste sábado, com cadastro para mutirão gratuito de castração e microchipagem."),
    )

    val defaultCommunityPosts = listOf(
        CommunityPost(102L, "Rede Proteção Animal Litoral", "rede@animal.org", "Proteção Animal", "Mutirão de castração gratuita com inscrições abertas para tutores cadastrados. Confira a documentação necessária e apoie a divulgação no bairro.", "https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=600&q=80", 68, listOf("morador@cuidacao.org.br"), listOf(CommunityFeedback(9001L, "Mariana Santos", "mariana@teste.com", 5, "Realizei o procedimento na semana passada, equipe veterinária extremamente atenciosa e organizada.", "Há 2h", 4, false))),
        CommunityPost(101L, "Associação de Moradores Vila Maia", "vila@maia.org", "Preservação Ambiental", "Neste sábado às 08h realizaremos o plantio coletivo de 40 mudas nativas da Mata Atlântica e limpeza da praça central.", "", 42, listOf(), listOf(CommunityFeedback(9002L, "Carlos Eduardo", "carlos@teste.com", 5, "Excelente iniciativa para o bairro. Levarei sacos de coleta seletiva e luvas extras.", "Há 5h", 2, false))),
    )

    val defaultDenuncias = listOf(
        DenunciaItem(1L, "DEN-482103", "Ambiental", "Descarte irregular de resíduos sólidos ou entulho", "R. Brg. Eduardo Gomes, próx. nº 480 — Paecara", "Acúmulo de resíduos de construção civil obstruindo a drenagem pluvial e o passeio público.", "", -23.9438, -46.2865, "Equipe técnica acionada", "sistema"),
        DenunciaItem(2L, "DEN-319502", "Proteção Animal", "Abandono de animal em via pública ou imóvel desocupado", "Praça central — Vila Maia", "Animal de porte médio sem tutor identificado necessitando de acolhimento e triagem veterinária.", "", -23.9895, -46.261, "Em análise técnica", "sistema"),
    )

    val ongsLocations = listOf(
        OngLocation(1, "Instituto Vida & Saúde Comunitária do Litoral", "saude", "ONG — Saúde Pública", 0xFF159947L, -23.9918, -46.2575, "Orientação farmacêutica, prevenção de hipertensão e diabetes, apoio a pacientes acamados e encaminhamento ao SUS.", "R. Washington, 310 — Centro / Pitangueiras, Guarujá - SP", "(13) 3384-6210 • contato@vidasaucelitoral.org.br", "Seg a Sex, 08h às 17h"),
        OngLocation(2, "Rede Solidária de Saúde e Acolhimento Vicente de Carvalho", "saude", "ONG — Saúde Pública", 0xFF159947L, -23.9425, -46.286, "Apoio nutricional, banco de cadeiras de rodas, aferição de pressão arterial e educação em saúde comunitária.", "Av. Thiago Ferreira, 412 — Vicente de Carvalho, Guarujá - SP", "(13) 3352-1940 • atendimento@redesolidariavc.org.br", "Seg a Sáb, 08h30 às 17h30"),
        OngLocation(3, "Associação Guardiões da Restinga e Manguezais (AGRM)", "ambiental", "ONG — Preservação Ambiental", 0xFF0D9488L, -23.981, -46.232, "Recuperação de áreas degradadas de Mata Atlântica, mutirões de limpeza costeira, coleta seletiva e educação ambiental.", "Av. Dom Pedro I, 1890 — Enseada, Guarujá - SP", "(13) 3355-7830 • ambiental@guardioesrestinga.org.br", "Ter a Dom, 08h às 16h"),
        OngLocation(4, "Instituto EcoMar de Conservação Costeira", "ambiental", "ONG — Meio Ambiente", 0xFF0D9488L, -24.0012, -46.2695, "Monitoramento de qualidade das águas, reabilitação de fauna marinha e oficinas de reciclagem comunitária.", "Av. General Monteiro de Barros, 640 — Astúrias, Guarujá - SP", "(13) 3387-3390 • contato@institutoecohar.org.br", "Seg a Sex, 09h às 18h"),
        OngLocation(5, "ONG Amparo Animal Guarujá — Resgate e Adoção", "animal", "ONG — Proteção Animal", 0xFFD97706L, -23.9865, -46.251, "Resgate de animais vítimas de maus-tratos, mutirões de castração gratuita, atendimento veterinário solidário e adoção responsável.", "Av. Adhemar de Barros, 890 — Santo Antônio, Guarujá - SP", "(13) 99714-8820 • resgate@amparoanimalguaruja.org.br", "Seg a Sáb, 09h às 17h"),
        OngLocation(6, "Projeto Patas do Litoral — Bem-Estar e Castração", "animal", "ONG — Proteção Animal", 0xFFD97706L, -23.9388, -46.2815, "Controle populacional ético de cães e gatos, lar temporário, campanhas de vacinação e orientação contra abandono.", "R. Brg. Eduardo Gomes, 320 — Paecara, Guarujá - SP", "(13) 99608-4510 • contato@patasdolitoral.org.br", "Seg a Sex, 08h às 17h"),
        OngLocation(7, "Drogaria São Paulo — Credenciada Farmácia Popular", "popular", "Rede Credenciada — Farmácia Popular", 0xFF16A34AL, -23.9932, -46.2568, "Dispensação gratuita de medicamentos para hipertensão, diabetes, asma e osteoporose pelo Programa Farmácia Popular.", "Av. Puglisi, 430 — Pitangueiras, Guarujá - SP", "(13) 3386-2100 • Disque Saúde 136", "Todos os dias, 07h às 23h"),
        OngLocation(8, "Farma Conde — Credenciada Farmácia Popular", "popular", "Rede Credenciada — Farmácia Popular", 0xFF16A34AL, -23.9401, -46.2882, "Atendimento credenciado ao Ministério da Saúde para retirada gratuita com CPF e receita médica.", "Av. Thiago Ferreira, 685 — Vicente de Carvalho, Guarujá - SP", "(13) 3342-1980 • Disque Saúde 136", "Seg a Sáb, 08h às 21h"),
    )
}