CREATE TABLE pedido_tb (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    sacola_id UUID NOT NULL UNIQUE,

    valor_total DECIMAL(12,2) NOT NULL
       CHECK (valor_total >= 0),

    status VARCHAR(30) NOT NULL DEFAULT 'RECEBIDO',

    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_pedido_status
       CHECK (
           status IN (
                      'RECEBIDO',
                      'EM_PREPARO',
                      'SAIU_ENTREGA',
                      'ENTREGUE',
                      'CANCELADO'
               )
           )
);


CREATE TABLE pedido_item_tb (
            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

            pedido_id BIGINT NOT NULL
                REFERENCES pedido_tb(id),

            lanche_id BIGINT NOT NULL
                REFERENCES lanche_tb(id),

            nome_lanche VARCHAR(100) NOT NULL,

            quantidade INTEGER NOT NULL
                CHECK (quantidade > 0),

            preco_unitario DECIMAL(10,2) NOT NULL,

            subtotal DECIMAL(12,2) NOT NULL
);