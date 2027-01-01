

CREATE TABLE users(
                      "name" VARCHAR(100) NOT NULL PRIMARY KEY,
                      "firstName" VARCHAR(32) NOT NULL,
                      "lastName" VARCHAR(32) NOT NULL,
                      "email" VARCHAR(100),
                      "address" VARCHAR(100)
);




CREATE TABLE cards(
                      "cardNum" BIGINT NOT NULL PRIMARY KEY,
                      "ownerName" varchar(100) REFERENCES users(name),
                      "cvv" INTEGER NOT NULL CHECK ((cvv > 99) AND (cvv < 1000)),
                      "expireDate" DATE NOT NULL DEFAULT (CURRENT_DATE + INTERVAL'10 years'),
                      "creditLimit" DOUBLE PRECISION NOT NULL,
                      "APR" DOUBLE PRECISION NOT NULL,
                      "statementDate" INTEGER,
                      "gracePeriod" INTEGER NOT NULL DEFAULT 30,
                      "status" TEXT NOT NULL,
                      "balance" DOUBLE precision NULL DEFAULT 0
);


CREATE TABLE transactions(
                             "id" INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             "status" BOOLEAN,
                             "cardNum" BIGINT NOT NULL REFERENCES cards("cardNum"),
                             "time" TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             "type" TEXT NOT NULL ,
                             "amount" DOUBLE PRECISION NOT NULL
)
