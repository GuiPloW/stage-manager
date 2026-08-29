CREATE TABLE aluno (
                       id BIGSERIAL PRIMARY KEY,
                       nome VARCHAR(120) NOT NULL,
                       cpf VARCHAR(14) NOT NULL UNIQUE,
                       email VARCHAR(120) NOT NULL UNIQUE,
                       telefone VARCHAR(20),
                       curso VARCHAR(120) NOT NULL,
                       semestre INTEGER NOT NULL CHECK (semestre > 0)
);

CREATE TABLE empresa (
                         id BIGSERIAL PRIMARY KEY,
                         razao_social VARCHAR(150) NOT NULL,
                         cnpj VARCHAR(18) NOT NULL UNIQUE,
                         email VARCHAR(120),
                         telefone VARCHAR(20),
                         endereco VARCHAR(200)
);

CREATE TABLE vaga (
                      id BIGSERIAL PRIMARY KEY,
                      titulo VARCHAR(120) NOT NULL,
                      descricao TEXT,
                      bolsa NUMERIC(10,2) CHECK (bolsa >= 0),
                      carga_horaria INTEGER NOT NULL CHECK (carga_horaria > 0),
                      empresa_id BIGINT NOT NULL,

                      CONSTRAINT fk_vaga_empresa
                          FOREIGN KEY (empresa_id)
                              REFERENCES empresa(id)
                              ON DELETE RESTRICT
);

CREATE TABLE estagio (
                         id BIGSERIAL PRIMARY KEY,
                         aluno_id BIGINT NOT NULL,
                         vaga_id BIGINT NOT NULL,
                         data_inicio DATE NOT NULL,
                         data_fim DATE,
                         status VARCHAR(20) NOT NULL,

                         CONSTRAINT fk_estagio_aluno
                             FOREIGN KEY (aluno_id)
                                 REFERENCES aluno(id)
                                 ON DELETE RESTRICT,

                         CONSTRAINT fk_estagio_vaga
                             FOREIGN KEY (vaga_id)
                                 REFERENCES vaga(id)
                                 ON DELETE RESTRICT,

                         CONSTRAINT chk_estagio_datas
                             CHECK (data_fim IS NULL OR data_fim >= data_inicio),

                         CONSTRAINT chk_estagio_status
                             CHECK (status IN ('ATIVO', 'FINALIZADO', 'CANCELADO'))
);

CREATE TABLE avaliacao (
                           id BIGSERIAL PRIMARY KEY,
                           estagio_id BIGINT NOT NULL,
                           nota NUMERIC(4,2) NOT NULL CHECK (nota >= 0 AND nota <= 10),
                           observacao TEXT,
                           data_avaliacao DATE NOT NULL,

                           CONSTRAINT fk_avaliacao_estagio
                               FOREIGN KEY (estagio_id)
                                   REFERENCES estagio(id)
                                   ON DELETE CASCADE
);