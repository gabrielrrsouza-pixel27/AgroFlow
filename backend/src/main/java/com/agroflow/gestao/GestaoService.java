package com.agroflow.gestao;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GestaoService {
    private static final Set<String> MODULOS = Set.of("fazendas","talhoes","safras","insumos","despesas","colheitas","estoque");
    private final NamedParameterJdbcTemplate db;
    public GestaoService(NamedParameterJdbcTemplate db) { this.db = db; }

    private void verificarModulo(String modulo) {
        if (!MODULOS.contains(modulo)) throw ausente();
    }
    private ResponseStatusException ausente() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado.");
    }
    private void exigir(boolean condicao, String motivo) {
        if (!condicao) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, motivo);
    }
    // Todas as mutações de um produtor adquirem o mesmo bloqueio antes de ler saldos.
    private void bloquear(long dono) {
        db.queryForObject("select id from usuario where id=:dono and ativo for update", Map.of("dono",dono), Long.class);
    }
    public List<Map<String,Object>> listar(String modulo,long dono,int pagina,int tamanho,String ordem,String busca) {
        verificarModulo(modulo);
        exigir(pagina>=0 && tamanho>0 && tamanho<=200, "Paginação inválida.");
        exigir(Set.of("asc","desc").contains(ordem), "Ordenação inválida.");
        return db.queryForList("select * from "+modulo+" t where dono=:dono and cast(t as text) ilike :busca order by id "+ordem+" limit :tam offset :inicio",
            Map.of("dono",dono,"busca","%"+busca+"%","tam",tamanho,"inicio",(long)pagina*tamanho));
    }
    public Map<String,Object> obter(String modulo,long dono,long id) {
        verificarModulo(modulo);
        return db.queryForList("select * from "+modulo+" where dono=:dono and id=:id", Map.of("dono",dono,"id",id))
            .stream().findFirst().orElseThrow(this::ausente);
    }
    private BigDecimal soma(String tabela,String coluna,String pai,long dono,long vinculo,long exceto) {
        return db.queryForObject("select coalesce(sum("+coluna+"),0) from "+tabela+" where dono=:dono and "+pai+"=:pai and id<>:id",
            Map.of("dono",dono,"pai",vinculo,"id",exceto),BigDecimal.class);
    }
    private long numero(Map<String,Object> campos,String chave) { return ((Number) campos.get(chave)).longValue(); }
    private BigDecimal decimal(Map<String,Object> campos,String chave) { return new BigDecimal(campos.get(chave).toString()); }

    @Transactional
    public Map<String,Object> salvar(String modulo,long dono,Long id,Map<String,Object> entrada) {
        verificarModulo(modulo);
        bloquear(dono);
        var campos = new LinkedHashMap<String,Object>();
        entrada.forEach((nome,valor)->{
            String coluna = nome.replaceAll("([A-Z])","_$1").toLowerCase(Locale.ROOT);
            boolean data = nome.startsWith("data") || nome.equals("previsaoColheita");
            campos.put(coluna, data && valor!=null ? Date.valueOf(valor.toString()) : valor);
        });
        var anterior = id==null ? Map.<String,Object>of() : obter(modulo,dono,id);
        for (String coluna : campos.keySet()) {
            if (id!=null && coluna.endsWith("_id")) exigir(numero(campos,coluna)==numero(anterior,coluna),"O vínculo do registro é permanente.");
        }
        long exceto = id==null ? 0 : id;
        switch(modulo) {
            case "fazendas" -> exigir(decimal(campos,"area_total").compareTo(soma("talhoes","area_hectares","fazenda_id",dono,exceto,0))>=0,"Os talhões excedem a área da fazenda.");
            case "talhoes" -> {
                long fazenda = numero(campos,"fazenda_id");
                var area = decimal(campos,"area_hectares");
                var ocupada = soma("talhoes","area_hectares","fazenda_id",dono,fazenda,exceto);
                exigir(area.add(ocupada).compareTo(decimal(obter("fazendas",dono,fazenda),"area_total"))<=0,"Os talhões excedem a área da fazenda.");
                var maiorColheita = db.queryForObject("select coalesce(max(total),0) from (select sum(c.area_colhida) total from colheitas c join safras s on s.id=c.safra_id where s.talhao_id=:id and s.dono=:dono group by s.id) a",Map.of("id",exceto,"dono",dono),BigDecimal.class);
                exigir(area.compareTo(maiorColheita)>=0,"Área inferior à já colhida.");
            }
            case "safras" -> {
                obter("talhoes",dono,numero(campos,"talhao_id"));
                exigir(!"ENCERRADA".equals(anterior.get("status")),"Safra encerrada.");
                Date plantio = (Date)campos.get("data_plantio");
                Date fim = (Date)campos.get("data_colheita");
                exigir(!((Date)campos.get("previsao_colheita")).before(plantio),"Previsão anterior ao plantio.");
                exigir(Set.of("ATIVA","ENCERRADA").contains(campos.get("status")),"Status inválido.");
                exigir("ENCERRADA".equals(campos.get("status")) == (fim!=null),"Informe a data de encerramento somente para safra encerrada.");
                exigir(fim==null || !fim.before(plantio),"Encerramento anterior ao plantio.");
                var limites = db.queryForMap("select min(data_colheita) inicio,max(data_colheita) fim from colheitas where dono=:dono and safra_id=:id",Map.of("id",exceto,"dono",dono));
                exigir(limites.get("inicio")==null || !plantio.after((Date)limites.get("inicio")),"Já existe colheita anterior ao plantio informado.");
                exigir(fim==null || limites.get("fim")==null || !fim.before((Date)limites.get("fim")),"Encerramento anterior à última colheita.");
            }
            case "insumos" -> {
                obter("fazendas",dono,numero(campos,"fazenda_id"));
                if(id!=null) exigir(campos.get("unidade_medida").equals(anterior.get("unidade_medida")),"A unidade do insumo é permanente.");
            }
            case "despesas","colheitas" -> {
                long safraId = numero(campos,"safra_id");
                var safra = obter("safras",dono,safraId);
                exigir("ATIVA".equals(safra.get("status")),"Safra encerrada.");
                if(modulo.equals("colheitas")) {
                    exigir(!((Date)campos.get("data_colheita")).before((Date)safra.get("data_plantio")),"Colheita anterior ao plantio.");
                    var talhao = obter("talhoes",dono,numero(safra,"talhao_id"));
                    var colhida = soma("colheitas","area_colhida","safra_id",dono,safraId,exceto);
                    exigir(colhida.add(decimal(campos,"area_colhida")).compareTo(decimal(talhao,"area_hectares"))<=0,"Área colhida excede o talhão.");
                }
            }
            default -> throw ausente();
        }
        var colunas = List.copyOf(campos.keySet());
        campos.put("dono",dono);
        if(id==null) {
            String valores = String.join(", :",colunas);
            id = db.queryForObject("insert into "+modulo+" (dono,"+String.join(",",colunas)+") values (:dono, :"+valores+") returning id",campos,Long.class);
        } else {
            campos.put("id",id);
            String atribuicoes = String.join(",",colunas.stream().map(c->c+"=:"+c).toList());
            if(modulo.equals("fazendas")) atribuicoes+=", atualizado_em=now()";
            db.update("update "+modulo+" set "+atribuicoes+" where id=:id and dono=:dono",campos);
        }
        return obter(modulo,dono,id);
    }
    @Transactional
    public void excluir(String modulo,long dono,long id) {
        verificarModulo(modulo);
        bloquear(dono);
        var registro = obter(modulo,dono,id);
        exigir(!modulo.equals("estoque"),"O histórico de estoque é permanente.");
        if(registro.containsKey("safra_id")) exigir("ATIVA".equals(obter("safras",dono,numero(registro,"safra_id")).get("status")),"Safra encerrada.");
        db.update("delete from "+modulo+" where dono=:dono and id=:id",Map.of("id",id,"dono",dono));
    }
    @Transactional
    public Map<String,Object> movimentar(long dono,long responsavel,String tipo,Dados.Movimento movimento) {
        exigir(Set.of("entrada","saida").contains(tipo),"Movimentação inválida.");
        bloquear(dono);
        var insumo = obter("insumos",dono,movimento.insumoId());
        var saldo = decimal(insumo,"quantidade_estoque").add(tipo.equals("entrada") ? movimento.quantidade() : movimento.quantidade().negate());
        exigir(saldo.signum()>=0,"Estoque insuficiente.");
        var params = new HashMap<String,Object>(Map.of("dono",dono,"id",movimento.insumoId(),"saldo",saldo,"tipo",tipo,"q",movimento.quantidade()));
        params.put("responsavel",responsavel);
        params.put("obs",movimento.observacao());
        db.update("update insumos set quantidade_estoque=:saldo where id=:id and dono=:dono",params);
        long id = db.queryForObject("insert into estoque(dono,insumo_id,tipo,quantidade,observacao,responsavel_id) values(:dono,:id,:tipo,:q,:obs,:responsavel) returning id",params,Long.class);
        return obter("estoque",dono,id);
    }
}
