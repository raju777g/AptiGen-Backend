ALTER TABLE coin_transactions
    ADD COLUMN reason VARCHAR(500) NULL,
    ADD COLUMN balance_after INT NULL,
    ADD COLUMN actor_user_id BIGINT NULL;

CREATE TABLE gift_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(80) NOT NULL UNIQUE,
    coin_amount INT NOT NULL,
    expires_at TIMESTAMP NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gift_code_creator FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE gift_redemptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    gift_code_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    coin_amount INT NOT NULL,
    redeemed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gift_redemption_code FOREIGN KEY (gift_code_id) REFERENCES gift_codes(id),
    CONSTRAINT fk_gift_redemption_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uk_gift_user UNIQUE (gift_code_id, user_id)
);
