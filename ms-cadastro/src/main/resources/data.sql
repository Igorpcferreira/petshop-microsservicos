-- Dados iniciais para facilitar a demonstracao (rodam ao subir o ms-cadastro).
INSERT INTO tutor (nome, cpf, telefone, email) VALUES ('Igor Ferreira', '111.222.333-44', '41 99999-0001', 'igor@email.com');
INSERT INTO tutor (nome, cpf, telefone, email) VALUES ('Maria Souza', '555.666.777-88', '41 99999-0002', 'maria@email.com');

INSERT INTO pet (nome, especie, raca, idade, porte, tutor_id) VALUES ('Rex', 'Cachorro', 'Labrador', 3, 'GRANDE', 1);
INSERT INTO pet (nome, especie, raca, idade, porte, tutor_id) VALUES ('Mimi', 'Gato', 'Siames', 2, 'PEQUENO', 1);
INSERT INTO pet (nome, especie, raca, idade, porte, tutor_id) VALUES ('Thor', 'Cachorro', 'Bulldog', 5, 'MEDIO', 2);
