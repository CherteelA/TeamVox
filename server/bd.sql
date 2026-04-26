--
-- PostgreSQL database dump
--

\restrict ZHbWIaMzKoNacVATleSoJaqPJesJ3TgxfL6IQm6bKFl4ZICZwoPVSXxrtqgJEk4

-- Dumped from database version 14.21 (Debian 14.21-1.pgdg13+1)
-- Dumped by pg_dump version 14.21 (Debian 14.21-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: client; Type: TABLE; Schema: public; Owner: user
--

CREATE TABLE public.client (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name text NOT NULL,
    email text NOT NULL,
    password text NOT NULL,
    avatar text
);


ALTER TABLE public.client OWNER TO "user";

--
-- Name: refresh_token; Type: TABLE; Schema: public; Owner: user
--

CREATE TABLE public.refresh_token (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    token text NOT NULL,
    expiry_date timestamp without time zone NOT NULL,
    client_id uuid NOT NULL
);


ALTER TABLE public.refresh_token OWNER TO "user";

--
-- Name: server_users; Type: TABLE; Schema: public; Owner: user
--

CREATE TABLE public.server_users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    client_id uuid NOT NULL,
    server_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.server_users OWNER TO "user";

--
-- Name: talk_server; Type: TABLE; Schema: public; Owner: user
--

CREATE TABLE public.talk_server (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name text NOT NULL,
    creator_id uuid NOT NULL,
    created_at date NOT NULL,
    avatar text,
    count_users bigint DEFAULT 0
);


ALTER TABLE public.talk_server OWNER TO "user";

--
-- Name: client Client_pkey; Type: CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.client
    ADD CONSTRAINT "Client_pkey" PRIMARY KEY (id);


--
-- Name: refresh_token refresh_token_pkey; Type: CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.refresh_token
    ADD CONSTRAINT refresh_token_pkey PRIMARY KEY (id);


--
-- Name: refresh_token refresh_token_token_key; Type: CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.refresh_token
    ADD CONSTRAINT refresh_token_token_key UNIQUE (token);


--
-- Name: server_users serber_users_pkey; Type: CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.server_users
    ADD CONSTRAINT serber_users_pkey PRIMARY KEY (id);


--
-- Name: talk_server tolk_server_pkey; Type: CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.talk_server
    ADD CONSTRAINT tolk_server_pkey PRIMARY KEY (id);


--
-- Name: refresh_token refresh_token_client_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.refresh_token
    ADD CONSTRAINT refresh_token_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.client(id) ON DELETE CASCADE;


--
-- Name: server_users serber_users_client_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.server_users
    ADD CONSTRAINT serber_users_client_id_fkey FOREIGN KEY (client_id) REFERENCES public.client(id) ON DELETE CASCADE;


--
-- Name: server_users serber_users_server_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.server_users
    ADD CONSTRAINT serber_users_server_id_fkey FOREIGN KEY (server_id) REFERENCES public.talk_server(id) ON DELETE CASCADE;


--
-- Name: talk_server tolk_server_creator_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: user
--

ALTER TABLE ONLY public.talk_server
    ADD CONSTRAINT tolk_server_creator_id_fkey FOREIGN KEY (creator_id) REFERENCES public.client(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict ZHbWIaMzKoNacVATleSoJaqPJesJ3TgxfL6IQm6bKFl4ZICZwoPVSXxrtqgJEk4

