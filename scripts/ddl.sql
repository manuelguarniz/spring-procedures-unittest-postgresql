CREATE TABLE public.client (
	id serial4 NOT NULL,
	"name" varchar(200) NOT NULL,
	identifier varchar(50) NOT NULL,
	email varchar(500) NULL,
	created_at timestamp DEFAULT CURRENT_TIMESTAMP NULL,
	CONSTRAINT client_pkey PRIMARY KEY (id)
);

CREATE TABLE public.account (
	id serial4 NOT NULL,
	id_client int4 NOT NULL,
	account_number varchar(100) NOT NULL,
	current_amount numeric(10, 3) NULL,
	created_at timestamp DEFAULT CURRENT_TIMESTAMP NULL,
	CONSTRAINT account_pkey PRIMARY KEY (id),
	CONSTRAINT fk_client_accout FOREIGN KEY (id_client) REFERENCES public.client(id)
);