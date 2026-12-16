-- ===================================================================
-- CARGA INICIAL DE DEMONSTRAÇÃO (EXECUTADA APENAS SE O BANCO ESTIVER VAZIO)
-- ===================================================================

-- 1. Cargos
INSERT INTO cargo (nome, departamento) VALUES
('Operador de Máquinas', 'Produção'),
('Eletricista de Manutenção', 'Manutenção / Elétrica'),
('Soldador Industrial', 'Metalurgia'),
('Técnico em Manutenção', 'Manutenção'),
('Almoxarife', 'Logística'),
('Auxiliar de Produção', 'Produção'),
('Pedreiro / Servente', 'Obras Civis'),
('Pintor Industrial', 'Acabamento');

-- 2. Colaboradores (relacionados via cargo_id)
INSERT INTO colaborador (nome, matricula, cargo_id) VALUES
('João Silva', 'MAT-1001', (SELECT id FROM cargo WHERE nome = 'Operador de Máquinas')),
('Maria Souza', 'MAT-1002', (SELECT id FROM cargo WHERE nome = 'Eletricista de Manutenção')),
('Carlos Lima', 'MAT-1003', (SELECT id FROM cargo WHERE nome = 'Soldador Industrial')),
('Ana Paula Ferreira', 'MAT-1004', (SELECT id FROM cargo WHERE nome = 'Técnico em Manutenção')),
('Lucas Santos', 'MAT-1005', (SELECT id FROM cargo WHERE nome = 'Almoxarife'));

-- 3. Equipamentos de Proteção Individual (EPIs)
INSERT INTO equipamento (nome, categoria, norma, descricao, validade_padrao_meses) VALUES
('Capacete de Segurança', 'Cabeça e Olhos', 'NR-6', 'Proteção contra impactos de objetos, batidas e choques elétricos em áreas operacionais.', 12),
('Óculos de Proteção', 'Cabeça e Olhos', 'NR-6', 'Lentes de policarbonato resistentes a impactos de partículas volantes e respingos químicos.', 6),
('Protetor Facial Transparente', 'Cabeça e Olhos', 'NR-6', 'Viseira para proteção total da face contra projeção de partículas incandescentes.', 12),
('Máscara de Solda', 'Cabeça e Olhos', 'NR-6', 'Protege a face e olhos contra radiação infravermelha, UV e faíscas incandescentes.', 12),
('Protetor Auricular Plug', 'Proteção Auditiva', 'NR-6', 'Plug de silicone pré-moldado com cordão para atenuação de ruídos contínuos.', 3),
('Abafador de Ruídos Tipo Concha', 'Proteção Auditiva', 'NR-6', 'Protetor acolchoado para ambientes de ruído severo e salas de máquinas.', 12),
('Respirador PFF2 / N95', 'Proteção Respiratória', 'NR-6', 'Filtro mecânico para poeiras, névoas, fumos metálicos e agentes biológicos.', 1),
('Máscara Semifacial com Filtro Químico', 'Proteção Respiratória', 'NR-6', 'Máscara com cartuchos intercambiáveis para vapores orgânicos e gases ácidos.', 6),
('Luva de Proteção', 'Mãos e Braços', 'NR-6', 'Luvas para manuseio geral de ferramentas e materiais em logística.', 6),
('Luva de Vaqueta', 'Mãos e Braços', 'NR-6', 'Couro integral com alta resistência contra atrito, perfurações leves e abrasão.', 6),
('Luva Isolante', 'Mãos e Braços', 'NR-10', 'Borracha natural dielétrica para trabalhos sob tensão elétrica.', 6),
('Luva Nitrílica', 'Mãos e Braços', 'NR-6', 'Barreira impermeável contra solventes, óleos, graxas e produtos químicos.', 3),
('Luva Anticorte', 'Mãos e Braços', 'NR-6', 'Tricotada em fios de aço e Kevlar com resistência máxima contra cortes por lâminas.', 6),
('Botina de Segurança', 'Membros Inferiores', 'NR-6', 'Calçado de couro fechado com elástico lateral e solado antiderrapante.', 12),
('Botina de Segurança com Bico de Aço', 'Membros Inferiores', 'NR-6', 'Biqueira de aço carbono contra impactos de até 200 Joules e compressão de 15 kN.', 12),
('Calçado Ocupacional Bidensidade', 'Membros Inferiores', 'NR-6', 'Solado de poliuretano com absorção de impacto no calcanhar.', 12),
('Perneira de Segurança', 'Membros Inferiores', 'NR-6', 'Proteção para canela e pernas contra estilhaços e respingos de solda.', 12),
('Cinto de Segurança tipo Paraquedista', 'Corpo Inteiro', 'NR-35', 'Cinturão com múltiplos pontos de ancoragem e talabarte contra quedas.', 24),
('Colete Refletivo', 'Corpo Inteiro', 'NR-6', 'Tecido fluorescente com faixas retrorrefletivas para alta visibilidade.', 12),
('Avental de Raspa', 'Corpo Inteiro', 'NR-6', 'Proteção do tronco contra agentes abrasivos e fagulhas de corte e solda.', 12);

-- 4. Fichas de EPI iniciais (datas em formato ISO SQL DATE; status é calculado dinamicamente)
INSERT INTO ficha_epi (colaborador_id, equipamento_id, data_entrega, validade) VALUES
((SELECT id FROM colaborador WHERE matricula = 'MAT-1001'), (SELECT id FROM equipamento WHERE nome = 'Capacete de Segurança'), DATE '2026-03-01', DATE '2027-03-01'),
((SELECT id FROM colaborador WHERE matricula = 'MAT-1002'), (SELECT id FROM equipamento WHERE nome = 'Luva Isolante'), DATE '2026-03-10', DATE '2026-09-10'),
((SELECT id FROM colaborador WHERE matricula = 'MAT-1003'), (SELECT id FROM equipamento WHERE nome = 'Máscara de Solda'), DATE '2026-02-15', DATE '2027-02-15'),
((SELECT id FROM colaborador WHERE matricula = 'MAT-1004'), (SELECT id FROM equipamento WHERE nome = 'Botina de Segurança com Bico de Aço'), DATE '2025-11-05', DATE '2026-11-05');

-- 5. Usuário administrador padrão (login: admin@cesmac.com / senha: admin123)
-- O hash abaixo é BCrypt de "admin123" (gerado com BCryptPasswordEncoder do Spring Security).
INSERT INTO usuario (nome, email, senha_hash) VALUES
('Administrador', 'admin@cesmac.com', '$2a$12$IhCRLwMI74XkPpErw6kfUeG2DqklU82thGqEM3Qn36pACG8EBKesW');
