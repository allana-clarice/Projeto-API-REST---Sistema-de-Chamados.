CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO setores (nome, sigla)
VALUES
    ('Coordenacao de Tecnologia da Informacao', 'COTIC'),
    ('Manutencao e Infraestrutura', 'MANUT');

INSERT INTO categorias (nome, descricao, setor_id)
VALUES
    (
        'Equipamentos',
        'Problemas com computadores e projetores',
        (SELECT id FROM setores WHERE sigla = 'COTIC')
    ),
    (
        'Rede e Internet',
        'Problemas de conexao e acesso a internet',
        (SELECT id FROM setores WHERE sigla = 'COTIC')
    ),
    (
        'Eletrica',
        'Problemas nas instalacoes eletricas',
        (SELECT id FROM setores WHERE sigla = 'MANUT')
    ),
    (
        'Infraestrutura',
        'Problemas nas instalacoes fisicas',
        (SELECT id FROM setores WHERE sigla = 'MANUT')
    );

INSERT INTO usuarios (
    nome, email, senha, matricula, tipo, ativo, setor_id
)
VALUES
    (
        'Administrador',
        'admin@ifrn.edu.br',
        crypt('Admin@123', gen_salt('bf', 10)),
        'ADM001',
        'ADMIN',
        TRUE,
        NULL
    ),
    (
        'Solicitante Teste',
        'solicitante@ifrn.edu.br',
        crypt('Solicitante@123', gen_salt('bf', 10)),
        'ALU001',
        'SOLICITANTE',
        TRUE,
        NULL
    ),
    (
        'Tecnico COTIC',
        'tecnico.cotic@ifrn.edu.br',
        crypt('Tecnico@123', gen_salt('bf', 10)),
        'TEC001',
        'TECNICO',
        TRUE,
        (SELECT id FROM setores WHERE sigla = 'COTIC')
    ),
    (
        'Tecnico Manutencao',
        'tecnico.manut@ifrn.edu.br',
        crypt('Tecnico@123', gen_salt('bf', 10)),
        'TEC002',
        'TECNICO',
        TRUE,
        (SELECT id FROM setores WHERE sigla = 'MANUT')
    );
