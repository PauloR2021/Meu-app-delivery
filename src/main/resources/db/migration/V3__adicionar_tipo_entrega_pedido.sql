ALTER TABLE pedido_tb
    ADD COLUMN tipo_entrega VARCHAR(15)
        NOT NULL DEFAULT 'RETIRADA',

    ADD COLUMN subtotal DECIMAL(12,2),

    ADD COLUMN taxa_entrega DECIMAL(12,2)
        NOT NULL DEFAULT 0.00,

    ADD COLUMN endereco_entrega TEXT;

UPDATE pedido_tb
SET subtotal = valor_total
WHERE subtotal IS NULL;

ALTER TABLE pedido_tb
    ALTER COLUMN subtotal SET NOT NULL;

ALTER TABLE pedido_tb
    ADD CONSTRAINT ck_pedido_tipo_entrega
        CHECK (tipo_entrega IN ('RETIRADA', 'ENTREGA')),

    ADD CONSTRAINT ck_pedido_taxa_entrega
        CHECK (taxa_entrega >= 0),

    ADD CONSTRAINT ck_pedido_valor_total
        CHECK (valor_total = subtotal + taxa_entrega);