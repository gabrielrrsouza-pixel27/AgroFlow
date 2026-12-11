#include <ctype.h>
#include <errno.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

typedef struct {
    char *nome;
    char *cidade;
    char *estado;
    double area;
} Fazenda;

static int vazio(const char *s) {
    while (isspace((unsigned char)*s)) ++s;
    return *s == '\0';
}

static const char *interpretar(char *linha, Fazenda *fazenda) {
    char *campos[4];
    char *inicio = linha;
    for (size_t i = 0; i < 4; ++i) {
        campos[i] = inicio;
        char *fim = strchr(inicio, ';');
        if ((i < 3 && !fim) || (i == 3 && fim)) return "Quantidade de campos incorreta";
        if (fim) { *fim = '\0'; inicio = fim + 1; }
        if (vazio(campos[i])) return "Campo obrigatorio vazio";
        if (strchr(campos[i], '"')) return "Aspas nao suportadas";
    }
    fazenda->nome = campos[0];
    fazenda->cidade = campos[1];
    fazenda->estado = campos[2];
    if (strlen(campos[2]) != 2 || strspn(campos[2],"ABCDEFGHIJKLMNOPQRSTUVWXYZ") != 2)
        return "UF invalida";
    char *fim;
    errno = 0;
    fazenda->area = strtod(campos[3], &fim);
    if (errno || *fim || !isfinite(fazenda->area) || fazenda->area <= 0 ||
        strspn(campos[3],"0123456789.") != strlen(campos[3])) return "Area invalida";
    return NULL;
}

int main(int argc, char **argv) {
    if (argc != 4) { fprintf(stderr, "Uso: importer entrada.csv validos.csv erros.csv\n"); return 1; }
    FILE *entrada = fopen(argv[1], "r");
    if (!entrada) { perror("entrada"); return 1; }
    char linha[4096];
    const char *cabecalho = "nome;cidade;estado;areaTotal";
    if (!fgets(linha,sizeof linha,entrada)) { fclose(entrada); return 1; }
    linha[strcspn(linha,"\r\n")] = '\0';
    if (strcmp(linha,cabecalho)) { fprintf(stderr,"Cabecalho invalido\n"); fclose(entrada); return 1; }
    FILE *validos = fopen(argv[2], "wx");
    if (!validos) { perror("validos"); fclose(entrada); return 1; }
    FILE *erros = fopen(argv[3], "wx");
    if (!erros) { perror("erros"); fclose(validos); remove(argv[2]); fclose(entrada); return 1; }
    fprintf(validos,"%s\n",cabecalho);
    fputs("linha;motivo\n",erros);
    size_t numero = 1;
    int rejeitado = 0;
    while (fgets(linha,sizeof linha,entrada)) {
        ++numero;
        const char *erro = NULL;
        if (!strchr(linha,'\n') && !feof(entrada)) {
            int c;
            while ((c=fgetc(entrada)) != EOF && c != '\n') {}
            erro = "Linha muito longa";
        }
        linha[strcspn(linha,"\r\n")] = '\0';
        char copia[sizeof linha];
        strcpy(copia,linha);
        Fazenda fazenda;
        if (!erro) erro = interpretar(copia,&fazenda);
        if (erro) { fprintf(erros,"%zu;%s\n",numero,erro); rejeitado = 1; }
        else fprintf(validos,"%s\n",linha);
    }
    int falha = ferror(entrada) || ferror(validos) || ferror(erros);
    if (fclose(validos)) falha = 1;
    if (fclose(erros)) falha = 1;
    fclose(entrada);
    return falha ? 1 : rejeitado ? 2 : 0;
}
