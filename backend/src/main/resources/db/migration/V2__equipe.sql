alter table usuario add column produtor_id bigint references usuario(id);
alter table usuario add constraint vinculo_operador check ((perfil='OPERADOR') = (produtor_id is not null));
alter table estoque add column responsavel_id bigint references usuario(id);
update estoque set responsavel_id=dono;
alter table estoque alter column responsavel_id set not null;
create index usuario_produtor on usuario(produtor_id);
