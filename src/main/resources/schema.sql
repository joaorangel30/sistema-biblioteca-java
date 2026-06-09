
CREATE TABLE IF NOT EXISTS livros (
                                      id          SERIAL PRIMARY KEY,
                                      titulo      VARCHAR(255) NOT NULL,
    autor       VARCHAR(255) NOT NULL,
    disponivel  BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS usuarios (
                                        id          SERIAL PRIMARY KEY,
                                        nome        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS emprestimos (
                                           id                      SERIAL PRIMARY KEY,
                                           livro_id                INT            NOT NULL,
                                           usuario_id              INT            NOT NULL,
                                           data_emprestimo         DATE           NOT NULL,
                                           data_prevista_devolucao DATE           NOT NULL,
                                           data_devolucao          DATE,
                                           multa                   DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status                  VARCHAR(20)    NOT NULL DEFAULT 'ATIVO' CHECK (status IN ('ATIVO', 'DEVOLVIDO')),
    CONSTRAINT fk_livro   FOREIGN KEY (livro_id)    REFERENCES livros(id),
    CONSTRAINT fk_usuario FOREIGN KEY (usuario_id)  REFERENCES usuarios(id)
    );

INSERT INTO livros (titulo, autor) VALUES
                                       ('Clean Code', 'Robert C. Martin'),
                                       ('The Pragmatic Programmer', 'Andrew Hunt'),
                                       ('Design Patterns', 'Gang of Four'),
                                       ('Refactoring', 'Martin Fowler'),
                                       ('Java Efetivo', 'Joshua Bloch');

INSERT INTO usuarios (nome, email) VALUES
                                       ('Ana Silva', 'ana@email.com'),
                                       ('Bruno Costa', 'bruno@email.com'),
                                       ('Carla Mendes', 'carla@email.com');